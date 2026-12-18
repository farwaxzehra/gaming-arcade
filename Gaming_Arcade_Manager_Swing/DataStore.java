import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Shared data file for the console menu (Main) and the Swing interface (ArcadeUI).
 * Both programs read and write the SAME file (arcade_data.txt, in the folder you run them from),
 * so a change made in one place is also there in the other.
 *
 * Your own classes (Playerlinkedlist, CircularQueue, MatchStack, team, teammanager...) are not changed:
 * this class only saves what they hold and puts it back when the program starts.
 */
public class DataStore {

    public static final String FILE_NAME = "arcade_data.txt";

    /** Everything that was loaded from the file. */
    public static class Data {
        public Playerlinkedlist players = new Playerlinkedlist();
        public CircularQueue queue = new CircularQueue(10);
        public MatchStack history = new MatchStack(100);
        public MatchManager matches = new MatchManager(players, history);
        public teammanager teams = new teammanager();
        public Map<Integer, String> gender = new HashMap<>();   // only used by the UI for avatars
    }

    private static long stamp = -1;   // file version we last read or wrote

    private static File file() { return new File(System.getProperty("arcade.data", FILE_NAME)); }

    private static long fileStamp() {
        File f = file();
        return f.exists() ? f.lastModified() * 31 + f.length() : -1;
    }

    /** True when some other program (or the other window) changed the file after we last read/wrote it. */
    public static boolean changedOutside() { return fileStamp() != stamp; }

    // ------------------------------------------------------------------ load
    /** Reads the file. Returns null when there is no file yet (or it cannot be read). */
    public static synchronized Data load() {
        File f = file();
        if (!f.exists()) return null;
        try {
            List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
            Data d = new Data();
            int nextMatch = 1, maxMatch = 0;
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|", -1);
                switch (p[0]) {
                    case "P": {
                        Player pl = new Player(Integer.parseInt(p[1]), p[2], Integer.parseInt(p[3]));
                        quiet(() -> d.players.addPlayer(pl));
                        if (p.length > 4 && !p[4].isEmpty()) d.gender.put(pl.getPlayerID(), p[4]);
                        break;
                    }
                    case "Q":
                        for (String id : ids(p, 1)) {
                            Player pl = d.players.searchPlayer(Integer.parseInt(id));
                            if (pl != null) quiet(() -> d.queue.enqueue(pl));
                        }
                        break;
                    case "T": {
                        int tid = Integer.parseInt(p[1]);
                        quiet(() -> d.teams.createTeam(tid, p[2]));
                        for (String id : ids(p, 3)) {
                            Player pl = d.players.searchPlayer(Integer.parseInt(id));
                            if (pl != null) quiet(() -> d.teams.assignPlayer(tid, pl));
                        }
                        break;
                    }
                    case "M": {   // M|id|p1id|p1name|p2id|p2name|old1|old2|new1|new2|winner
                        int mid = Integer.parseInt(p[1]);
                        int o1 = Integer.parseInt(p[6]), o2 = Integer.parseInt(p[7]), n1 = Integer.parseInt(p[8]), n2 = Integer.parseInt(p[9]);
                        Player a = d.players.searchPlayer(Integer.parseInt(p[2]));
                        Player b = d.players.searchPlayer(Integer.parseInt(p[4]));
                        if (a == null) a = new Player(Integer.parseInt(p[2]), p[3], n1);   // player was deleted later
                        if (b == null) b = new Player(Integer.parseInt(p[4]), p[5], n2);
                        Match m = new Match(mid, a, b, 0);
                        set(m, "oldScore1", o1); set(m, "oldScore2", o2); set(m, "newScore1", n1); set(m, "newScore2", n2); set(m, "winner", p[10]);
                        quiet(() -> d.history.push(m));
                        maxMatch = Math.max(maxMatch, mid);
                        break;
                    }
                    case "N": nextMatch = Integer.parseInt(p[1]); break;
                    default: break;
                }
            }
            set(d.matches, "nextMatchID", Math.max(nextMatch, maxMatch + 1));
            stamp = fileStamp();
            return d;
        } catch (Exception e) {
            System.err.println("Could not read " + FILE_NAME + ": " + e);
            return null;
        }
    }

    // ------------------------------------------------------------------ save
    /** Writes everything to the file. Pass gender = null to keep the genders already stored in the file. */
    public static synchronized void save(Playerlinkedlist players, CircularQueue queue, MatchStack history,
                                         MatchManager matches, teammanager teams, Map<Integer, String> gender) {
        try {
            Map<Integer, String> g = gender != null ? gender : readGenders();
            List<String> out = new ArrayList<>();
            out.add("# Gaming Arcade Manager data file - shared by Main (console) and ArcadeUI (Swing).");
            out.add("# P|id|name|score|gender   Q|queue ids (front first)   T|id|name|member ids   M|match   N|next match id");
            for (Player p : players.getPlayersArray())
                out.add("P|" + p.getPlayerID() + "|" + clean(p.getName()) + "|" + p.getScore() + "|" + (g.containsKey(p.getPlayerID()) ? g.get(p.getPlayerID()) : ""));
            StringBuilder q = new StringBuilder();
            for (Player p : UIAccess.queueItems(queue)) q.append(q.length() > 0 ? "," : "").append(p.getPlayerID());
            out.add("Q|" + q);
            for (team t : UIAccess.teams(teams)) {
                StringBuilder m = new StringBuilder();
                for (Player p : UIAccess.members(t)) m.append(m.length() > 0 ? "," : "").append(p.getPlayerID());
                out.add("T|" + t.getTeamID() + "|" + clean(t.getTeamName()) + "|" + m);
            }
            Match[] ms = UIAccess.matches(history);            // newest first -> write oldest first
            for (int i = ms.length - 1; i >= 0; i--) {
                Match m = ms[i];
                out.add("M|" + m.getMatchID() + "|" + m.getPlayer1().getPlayerID() + "|" + clean(m.getPlayer1().getName()) + "|"
                        + m.getPlayer2().getPlayerID() + "|" + clean(m.getPlayer2().getName()) + "|"
                        + m.getOldScore1() + "|" + m.getOldScore2() + "|" + m.getNewScore1() + "|" + m.getNewScore2() + "|" + clean(m.getWinner()));
            }
            out.add("N|" + get(matches, "nextMatchID"));

            Path target = file().toPath(), tmp = Paths.get(target + ".tmp");
            Files.write(tmp, out, StandardCharsets.UTF_8);
            try { Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (Exception e) { Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING); }
            stamp = fileStamp();
        } catch (Exception e) {
            System.err.println("Could not save " + FILE_NAME + ": " + e);
        }
    }

    // ------------------------------------------------------------------ helpers
    private static Map<Integer, String> readGenders() {
        Map<Integer, String> m = new HashMap<>();
        File f = file();
        if (!f.exists()) return m;
        try {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                String[] p = line.split("\\|", -1);
                if (p.length > 4 && p[0].equals("P") && !p[4].isEmpty()) m.put(Integer.parseInt(p[1]), p[4]);
            }
        } catch (Exception ignored) { }
        return m;
    }

    private static List<String> ids(String[] p, int idx) {
        List<String> l = new ArrayList<>();
        if (p.length > idx && !p[idx].trim().isEmpty()) for (String s : p[idx].split(",")) if (!s.trim().isEmpty()) l.add(s.trim());
        return l;
    }

    private static String clean(String s) { return s == null ? "" : s.replace('|', '/').replace('\n', ' ').replace('\r', ' '); }

    private static void set(Object o, String field, Object value) throws Exception {
        Field f = o.getClass().getDeclaredField(field); f.setAccessible(true); f.set(o, value);
    }

    private static Object get(Object o, String field) throws Exception {
        Field f = o.getClass().getDeclaredField(field); f.setAccessible(true); return f.get(o);
    }

    /** Your classes print messages to the console; hide those while loading. */
    private static void quiet(Runnable r) {
        PrintStream old = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try { r.run(); } finally { System.setOut(old); }
    }
}
