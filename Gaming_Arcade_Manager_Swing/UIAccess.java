import java.lang.reflect.Field;

/**
 * Read-only access helper for ArcadeUI.
 * It reads the private data of the existing classes (CircularQueue, MatchStack,
 * team, teammanager) WITHOUT changing those classes.
 */
public class UIAccess {

    private static Object get(Object o, String field) {
        try {
            Field f = o.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.get(o);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read field " + field, e);
        }
    }

    // ---- CircularQueue ----
    public static int queueCapacity(CircularQueue q) { return (Integer) get(q, "capacity"); }

    public static Player[] queueItems(CircularQueue q) {      // front -> rear
        Player[] arr = (Player[]) get(q, "queue");
        int front = (Integer) get(q, "front"), size = q.getSize(), cap = queueCapacity(q);
        Player[] out = new Player[size];
        for (int i = 0; i < size; i++) out[i] = arr[(front + i) % cap];
        return out;
    }

    // ---- MatchStack ----
    public static int matchCount(MatchStack s) { return (Integer) get(s, "top") + 1; }

    public static Match[] matches(MatchStack s) {              // newest first
        Match[] arr = (Match[]) get(s, "stack");
        int top = (Integer) get(s, "top");
        Match[] out = new Match[top + 1];
        for (int i = top, k = 0; i >= 0; i--, k++) out[k] = arr[i];
        return out;
    }

    // ---- teammanager / team ----
    public static int teamCount(teammanager m) { return (Integer) get(m, "teamCount"); }

    public static team[] teams(teammanager m) {
        team[] arr = (team[]) get(m, "teams");
        int n = teamCount(m);
        team[] out = new team[n];
        for (int i = 0; i < n; i++) out[i] = arr[i];
        return out;
    }

    public static Player[] members(team t) {
        Player[] arr = (Player[]) get(t, "players");
        int n = (Integer) get(t, "playerCount");
        Player[] out = new Player[n];
        for (int i = 0; i < n; i++) out[i] = arr[i];
        return out;
    }
}
