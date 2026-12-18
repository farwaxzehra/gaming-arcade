import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;

/**
 * Gaming Arcade Manager - Swing interface.
 * Uses the project's own data structures:
 *   Playerlinkedlist (linked list), CircularQueue (FIFO), MatchStack (LIFO),
 *   Leaderboard (bubble sort), team / teammanager (arrays).
 * Your original classes are NOT modified; UIAccess.java reads their data.
 * Run:  javac *.java   then   java ArcadeUI
 */
public class ArcadeUI extends JPanel {

    // ---------- theme ----------
    static final Color BG = new Color(0x0A0A14), PANEL = new Color(0x12121F), CARD = new Color(0x181830),
            LINE = new Color(0x2E2E5C), PURPLE = new Color(0x7C3AED), PURPLE2 = new Color(0xA855F7),
            ORANGE = new Color(0xFF6A3D), BLUE = new Color(0x3B9CFF), GOLD = new Color(0xFBBF24),
            GREEN = new Color(0x22C55E), RED = new Color(0xEF4444), TEXT = new Color(0xF1F1FB),
            MUTED = new Color(0x8B8BAD);
    static final Color[][] PAL = {{PURPLE, BLUE}, {ORANGE, GOLD}, {new Color(0x06B6D4), new Color(0x6366F1)},
            {new Color(0xEC4899), PURPLE2}, {GREEN, new Color(0x06B6D4)}, {new Color(0xF43F5E), GOLD}};

    // ---------- project data structures (same set-up as Main.java) ----------
    Playerlinkedlist players = new Playerlinkedlist();
    CircularQueue queue = new CircularQueue(10);
    MatchStack history = new MatchStack(100);
    MatchManager matches = new MatchManager(players, history);
    Leaderboard board = new Leaderboard();
    teammanager teams = new teammanager();

    // ---------- ui state ----------
    final CardLayout cards = new CardLayout();
    final JPanel content = clear(cards);
    final String[] VIEWS = {"ARENA", "PLAYERS", "QUEUE", "TEAMS", "HISTORY", "LEADERBOARD"};
    final String[] SUBS = {"Pick a side", "Linked List", "Circular Queue", "Teams", "Match Stack", "Bubble Sort"};
    final NavBtn[] nav = new NavBtn[6];
    final JLabel[] chips = new JLabel[4];
    final JLabel statusLbl = label("Welcome to Gaming Arcade Manager", Font.PLAIN, 13, MUTED);
    Color statusColor = MUTED;
    int winnerSide = 0;
    String query = "";

    Fighter f1, f2;
    JSpinner points;
    JPanel playersGrid, teamsGrid, historyList, boardRows;
    JTextField search;
    QueueView queueView;
    Podium podium;

    // ======================================================================
    //  helpers
    // ======================================================================
    static Font f(int style, int size) { return new Font("SansSerif", style, size); }

    static JPanel clear(LayoutManager lm) { JPanel p = new JPanel(lm); p.setOpaque(false); return p; }

    static JLabel label(String t, int style, int size, Color c) {
        JLabel l = new JLabel(t); l.setFont(f(style, size)); l.setForeground(c); return l;
    }

    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static void center(Graphics2D g, String s, int cx, int y) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    static String tier(int s) { return s >= 80 ? "ELITE" : s >= 60 ? "PRO" : "ROOKIE"; }

    static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    /** Gender of each player id ("boy" / "girl"). Kept in the UI because the Player class has no gender field. */
    static final java.util.Map<Integer, String> GENDER = new java.util.HashMap<>();
    static final Color[] SKIN = {new Color(0xF1C27D), new Color(0xE0AC69), new Color(0xC68642), new Color(0x8D5524), new Color(0xFFDBAC)};
    static final Color[] HAIR = {new Color(0x2B1B0E), new Color(0x4A2C17), new Color(0x111111), new Color(0x7B3F00), new Color(0x1F1F2E)};

    // ---------- optional avatar images (folder "avatars" next to the program) ----------
    //  avatars/101.png        -> used for the player with ID 101
    //  avatars/boy1.png ...   -> pool used for boys without their own image
    //  avatars/girl1.png ...  -> pool used for girls without their own image
    static final java.util.Map<Integer, BufferedImage> ID_IMGS = new java.util.HashMap<>();
    static final java.util.List<BufferedImage> BOY_IMGS = new java.util.ArrayList<>(), GIRL_IMGS = new java.util.ArrayList<>();
    static {
        File[] fs = new File("avatars").listFiles();
        if (fs != null) {
            java.util.Arrays.sort(fs);
            for (File fl : fs) {
                String n = fl.getName().toLowerCase();
                if (!(n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg"))) continue;
                try {
                    BufferedImage im = ImageIO.read(fl); if (im == null) continue;
                    String base = n.substring(0, n.lastIndexOf('.'));
                    if (base.matches("\\d+")) ID_IMGS.put(Integer.parseInt(base), im);
                    else if (base.startsWith("boy")) BOY_IMGS.add(im);
                    else if (base.startsWith("girl")) GIRL_IMGS.add(im);
                } catch (Exception ignored) { }
            }
        }
    }

    static final java.util.Map<Integer, BufferedImage> ASSIGNED = new java.util.HashMap<>();

    /** Own picture by ID first; otherwise the least-used picture of the player's gender, so players get different pictures. */
    static BufferedImage imageFor(Player p) {
        int id = p.getPlayerID();
        BufferedImage im = ID_IMGS.get(id);
        if (im == null) im = ASSIGNED.get(id);
        if (im != null) return im;
        java.util.List<BufferedImage> pool = "girl".equals(GENDER.get(id)) ? GIRL_IMGS : BOY_IMGS;
        if (pool.isEmpty()) return null;
        BufferedImage best = null; int bestUse = Integer.MAX_VALUE;
        for (BufferedImage c : pool) {
            int use = 0; for (BufferedImage u : ASSIGNED.values()) if (u == c) use++;
            if (use < bestUse) { bestUse = use; best = c; }
        }
        ASSIGNED.put(id, best);
        return best;
    }

    static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    // ---------- unique cartoon faces: every trait is picked from the player ID ----------
    static final Color[] SKIN6 = {new Color(0xFAD9BE), new Color(0xF1C27D), new Color(0xE0AC69), new Color(0xC68642), new Color(0x8D5524), new Color(0x5C3A21)};
    static final Color[] HAIR7 = {new Color(0x111111), new Color(0x2B1B0E), new Color(0x4A2C17), new Color(0x7B3F00), new Color(0xA0522D), new Color(0xD4A017), new Color(0x8A6A3B)};
    static final Color[] IRIS = {new Color(0x2B1B12), new Color(0x3B2A1A), new Color(0x1F3A5F), new Color(0x3E5C3A), new Color(0x5A3E8A)};
    static final Color[] CLOTH = {new Color(0xD8B898), new Color(0x2563EB), new Color(0xDC2626), new Color(0x16A34A), new Color(0x7C3AED),
            new Color(0xF59E0B), new Color(0x0EA5E9), new Color(0xEC4899), new Color(0x1F2937), new Color(0x94A3B8)};
    static final Color[] SCARF = {new Color(0x111111), new Color(0x1F2937), new Color(0x7C3AED), new Color(0xBE185D), new Color(0x0F766E)};

    /** Deterministic "random" number 0..n-1 for a player id and a trait number (splitmix64). */
    static int hv(int id, int salt, int n) {
        long x = id * 0x9E3779B97F4A7C15L + salt * 0xBF58476D1CE4E5B9L;
        x ^= x >>> 30; x *= 0xBF58476D1CE4E5B9L; x ^= x >>> 27; x *= 0x94D049BB133111EBL; x ^= x >>> 31;
        return (int) ((x >>> 1) % n);
    }

    /** Draws one cartoon person in a 100 x 100 box. Hair style, face shape, eyes, mouth, glasses, clothes... all depend on the ID. */
    static void drawFace(Graphics2D g, int pid, boolean girl) {
        int id = Math.abs(pid);
        Color skin = SKIN6[hv(id, 1, 6)], hair = HAIR7[hv(id, 2, 7)], iris = IRIS[hv(id, 18, 5)];
        int ci = hv(id, 15, 10);
        Color cloth = CLOTH[ci], cloth2 = CLOTH[(ci + 3 + hv(id, 19, 4)) % 10], scarf = SCARF[hv(id, 20, 5)];
        int style = id % (girl ? 6 : 5), body = hv(id, 16, 3);
        double fw = 48 + hv(id, 4, 9), fh = 52 + hv(id, 5, 6), L = 50 - fw / 2, R = 50 + fw / 2, T = 17;
        double gap = 11 + hv(id, 7, 4), ew = 10.5 + hv(id, 6, 4), eyeY = T + 25 + (fh - 54) * 0.4;
        BasicStroke thin = new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

        // ---- hair / scarf behind the head ----
        g.setColor(hair);
        if (girl && (style == 0 || style == 4)) g.fill(new RoundRectangle2D.Double(L - 6, 12, fw + 12, 84, 30, 30));
        else if (girl && style == 3) g.fill(new RoundRectangle2D.Double(L - 5, 14, fw + 10, 58, 26, 26));
        else if (girl && style == 2) {
            Path2D t = new Path2D.Double(); t.moveTo(R - 4, 24); t.curveTo(R + 22, 26, R + 24, 62, R + 8, 88); t.curveTo(R + 8, 70, R + 6, 50, R - 8, 44); t.closePath();
            g.fill(t); g.setColor(new Color(0xFF5FA2)); g.fill(new Ellipse2D.Double(R - 4, 24, 8, 8));
        } else if (girl) { g.setColor(scarf); g.fill(new Ellipse2D.Double(L - 9, T - 8, fw + 18, fh + 22)); }

        // ---- clothes ----
        g.setColor(cloth); g.fill(new Ellipse2D.Double(6, 68, 88, 70));
        g.setStroke(thin);
        if (body == 0) {            // jacket with white front and zipper
            g.setColor(mix(cloth, Color.BLACK, .12)); g.fill(new Ellipse2D.Double(29, 62, 42, 20));
            g.setColor(new Color(0xF4F4F8)); g.fill(new RoundRectangle2D.Double(27, 76, 46, 40, 10, 10));
            g.setColor(cloth2); g.fill(new Rectangle2D.Double(44, 70, 12, 60));
            g.setColor(new Color(0x2A2A2A)); g.draw(new Line2D.Double(44, 72, 43, 100)); g.draw(new Line2D.Double(56, 72, 57, 100));
        } else if (body == 1) {     // hoodie with strings
            g.setColor(mix(cloth, Color.BLACK, .15)); g.fill(new Ellipse2D.Double(28, 62, 44, 22));
            g.setColor(Color.WHITE); g.draw(new Line2D.Double(44, 76, 43, 92)); g.draw(new Line2D.Double(56, 76, 57, 92));
        } else {                    // t-shirt with round collar
            g.setColor(mix(cloth, Color.BLACK, .22)); g.setStroke(new BasicStroke(2.2f)); g.draw(new Arc2D.Double(38, 66, 24, 18, 180, 180, Arc2D.OPEN));
        }
        if (girl && style == 5) {   // scarf falling over the shoulders
            g.setColor(scarf); Path2D dr = new Path2D.Double(); dr.moveTo(26, 60); dr.curveTo(20, 80, 14, 95, 8, 104); dr.lineTo(92, 104);
            dr.curveTo(86, 95, 80, 80, 74, 60); dr.curveTo(66, 72, 34, 72, 26, 60); dr.closePath(); g.fill(dr);
        }

        // ---- neck, ears, head ----
        g.setColor(mix(skin, Color.BLACK, .12)); g.fill(new RoundRectangle2D.Double(42, T + fh - 12, 16, 20, 6, 6));
        g.setColor(mix(skin, Color.BLACK, .06));
        g.fill(new Ellipse2D.Double(L - 3, eyeY - 1, 8, 13)); g.fill(new Ellipse2D.Double(R - 5, eyeY - 1, 8, 13));
        if (girl && hv(id, 17, 2) == 0) { g.setColor(new Color(0xFBBF24)); g.fill(new Ellipse2D.Double(L - 2, eyeY + 12, 3.5, 3.5)); g.fill(new Ellipse2D.Double(R - 1.5, eyeY + 12, 3.5, 3.5)); }
        g.setPaint(new RadialGradientPaint(new Point2D.Float(46, 36), 44, new float[]{0f, 1f}, new Color[]{mix(skin, Color.WHITE, .28), mix(skin, Color.BLACK, .10)}));
        g.fill(new Ellipse2D.Double(L, T, fw, fh));

        // ---- hair in front (stretched to the head width) ----
        AffineTransform at = g.getTransform();
        g.translate(50, 0); g.scale(fw / 52.0, 1); g.translate(-50, 0);
        g.setColor(hair);
        Path2D h = new Path2D.Double();
        if (!girl && style == 0) {          // spiky
            h.moveTo(23, 46); h.curveTo(19, 28, 28, 14, 38, 11); h.lineTo(36, 2); h.lineTo(46, 9); h.lineTo(52, 0); h.lineTo(58, 9);
            h.lineTo(68, 4); h.lineTo(66, 14); h.curveTo(77, 18, 81, 32, 77, 46); h.curveTo(75, 38, 70, 32, 63, 29);
            h.curveTo(52, 24, 40, 28, 31, 34); h.curveTo(27, 38, 25, 42, 23, 46); h.closePath(); g.fill(h);
        } else if (!girl && style == 1) {   // side parting
            h.moveTo(23, 46); h.curveTo(20, 26, 32, 12, 50, 11); h.curveTo(70, 11, 81, 26, 77, 46); h.curveTo(75, 38, 72, 31, 64, 28);
            h.curveTo(54, 22, 40, 24, 30, 32); h.curveTo(27, 36, 25, 40, 23, 46); h.closePath(); g.fill(h);
            g.setColor(mix(hair, Color.WHITE, .25)); g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Double(36, 14, 30, 28));
        } else if (!girl && style == 2) {   // curly
            h.moveTo(24, 44); h.curveTo(22, 26, 34, 15, 50, 15); h.curveTo(66, 15, 78, 26, 76, 44); h.curveTo(72, 34, 62, 30, 50, 30); h.curveTo(38, 30, 28, 34, 24, 44); h.closePath(); g.fill(h);
            for (int i = 0; i < 6; i++) g.fill(new Ellipse2D.Double(24 + i * 8.6 - 5, 10 + Math.abs(i - 2.5) * 2.6, 11, 11));
        } else if (!girl && style == 3) {   // buzz cut
            g.setColor(mix(hair, skin, .35));
            h.moveTo(24, 44); h.curveTo(22, 26, 34, 17, 50, 16); h.curveTo(66, 17, 78, 26, 76, 44); h.curveTo(74, 34, 66, 29, 50, 29); h.curveTo(34, 29, 26, 34, 24, 44); h.closePath(); g.fill(h);
        } else if (!girl) {                 // medium hair with fringe
            h.moveTo(22, 54); h.curveTo(15, 28, 30, 9, 50, 9); h.curveTo(70, 9, 85, 28, 78, 54); h.curveTo(78, 42, 72, 34, 66, 33);
            h.curveTo(58, 40, 42, 40, 34, 31); h.curveTo(28, 38, 24, 46, 22, 54); h.closePath(); g.fill(h);
        } else if (style == 0) {            // long, centre parting
            h.moveTo(23, 52); h.curveTo(18, 28, 30, 13, 50, 12); h.curveTo(70, 13, 82, 28, 77, 52); h.curveTo(75, 40, 64, 29, 50, 27);
            h.curveTo(36, 29, 25, 40, 23, 52); h.closePath(); g.fill(h);
        } else if (style == 1) {            // bun
            g.fill(new Ellipse2D.Double(40, -2, 20, 17));
            h.moveTo(23, 48); h.curveTo(19, 28, 30, 13, 50, 12); h.curveTo(70, 13, 81, 28, 77, 48); h.curveTo(74, 38, 66, 31, 56, 28); h.curveTo(42, 34, 30, 38, 23, 48); h.closePath(); g.fill(h);
        } else if (style == 2) {            // ponytail (tail is behind), swept fringe
            h.moveTo(23, 50); h.curveTo(18, 28, 30, 12, 50, 11); h.curveTo(70, 12, 82, 28, 77, 48); h.curveTo(72, 36, 62, 30, 56, 29); h.curveTo(46, 38, 32, 38, 23, 50); h.closePath(); g.fill(h);
        } else if (style == 3) {            // bob with straight bangs
            h.moveTo(22, 50); h.curveTo(18, 26, 32, 12, 50, 11); h.curveTo(68, 12, 82, 26, 78, 50); h.lineTo(76, 34); h.lineTo(24, 34); h.closePath(); g.fill(h);
        } else if (style == 4) {            // long wavy + bow
            h.moveTo(23, 50); h.curveTo(18, 30, 28, 14, 50, 12); h.curveTo(72, 13, 82, 30, 77, 50); h.curveTo(75, 40, 70, 33, 62, 30);
            h.curveTo(54, 36, 40, 36, 31, 34); h.curveTo(28, 40, 26, 45, 23, 50); h.closePath(); g.fill(h);
            g.setColor(new Color(0xFF5FA2)); g.fill(new Polygon(new int[]{66, 58, 58}, new int[]{15, 9, 21}, 3)); g.fill(new Polygon(new int[]{66, 74, 74}, new int[]{15, 9, 21}, 3));
        } else {                            // hijab: band across the forehead
            g.setColor(scarf);
            h.moveTo(22, 44); h.curveTo(22, 26, 36, 14, 50, 14); h.curveTo(64, 14, 78, 26, 78, 44); h.curveTo(72, 34, 62, 30, 50, 30); h.curveTo(38, 30, 28, 34, 22, 44); h.closePath(); g.fill(h);
        }
        g.setTransform(at);

        // ---- eyebrows ----
        double bw = girl ? 1.5 + hv(id, 8, 3) * 0.4 : 2.2 + hv(id, 8, 3) * 0.6, tilt = (hv(id, 9, 3) - 1) * 1.3, by = eyeY - 5.5;
        double e1 = 50 - gap, e2 = 50 + gap;
        g.setColor(hair); g.setStroke(new BasicStroke((float) bw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(e1 - ew / 2 - 1, by + 0.8, e1 + ew / 2, by - 0.8 + tilt)); g.draw(new Line2D.Double(e2 + ew / 2 + 1, by + 0.8, e2 - ew / 2, by - 0.8 + tilt));

        // ---- eyes ----
        for (double cx : new double[]{e1, e2}) {
            g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(cx - ew / 2, eyeY, ew, ew * 0.82));
            g.setColor(iris); g.fill(new Ellipse2D.Double(cx - ew * 0.27, eyeY + ew * 0.05, ew * 0.54, ew * 0.7));
            g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(cx - ew * 0.15, eyeY + ew * 0.16, 2.2, 2.2));
            g.setColor(new Color(0x1B1B1B)); g.setStroke(new BasicStroke(1.5f)); g.draw(new Arc2D.Double(cx - ew / 2, eyeY - 0.4, ew, ew * 0.82, 20, 140, Arc2D.OPEN));
        }
        if (girl) { g.setStroke(thin); g.draw(new Line2D.Double(e1 - ew / 2, eyeY + 2, e1 - ew / 2 - 2.5, eyeY)); g.draw(new Line2D.Double(e2 + ew / 2, eyeY + 2, e2 + ew / 2 + 2.5, eyeY)); }

        // ---- glasses ----
        if (hv(id, 12, 10) < 3) {
            g.setColor(hv(id, 13, 2) == 0 ? new Color(0x374151) : new Color(0xB45309)); g.setStroke(new BasicStroke(1.5f));
            for (double cx : new double[]{e1, e2}) {
                if (hv(id, 21, 2) == 0) g.draw(new Ellipse2D.Double(cx - ew / 2 - 2, eyeY - 2, ew + 4, ew * 0.82 + 4));
                else g.draw(new RoundRectangle2D.Double(cx - ew / 2 - 2, eyeY - 2, ew + 4, ew * 0.82 + 4, 4, 4));
            }
            g.draw(new Line2D.Double(e1 + ew / 2 + 2, eyeY + 3, e2 - ew / 2 - 2, eyeY + 3));
        }

        // ---- nose, freckles, mouth ----
        double nw = 5 + hv(id, 10, 4);
        g.setColor(alpha(mix(skin, Color.BLACK, .35), 130)); g.setStroke(thin);
        g.draw(new Arc2D.Double(50 - nw / 2, eyeY + 9, nw, 5, 200, 140, Arc2D.OPEN));
        if (hv(id, 14, 5) == 0) { g.setColor(alpha(mix(skin, new Color(0x7B3F00), .5), 150)); for (int i = 0; i < 3; i++) { g.fill(new Ellipse2D.Double(e1 - 4 + i * 3, eyeY + 12 + (i % 2) * 2, 1.6, 1.6)); g.fill(new Ellipse2D.Double(e2 - 4 + i * 3, eyeY + 12 + (i % 2) * 2, 1.6, 1.6)); } }
        double my = T + fh - 9; int mt = hv(id, 11, 3);
        if (girl) { g.setColor(alpha(new Color(0xFF6B9D), 70)); g.fill(new Ellipse2D.Double(e1 - 7, eyeY + 12, 9, 6)); g.fill(new Ellipse2D.Double(e2 - 2, eyeY + 12, 9, 6)); }
        if (mt == 1) {
            g.setColor(Color.WHITE); g.fill(new Arc2D.Double(43, my - 3, 14, 9, 180, 180, Arc2D.CHORD));
            g.setColor(girl ? new Color(0xE23E6B) : new Color(0x8A4636)); g.setStroke(thin); g.draw(new Arc2D.Double(43, my - 3, 14, 9, 180, 180, Arc2D.CHORD));
        } else if (girl) { g.setColor(new Color(0xE23E6B)); g.fill(new Arc2D.Double(43, my - 2, 14, 8, 180, 180, Arc2D.CHORD)); }
        else { g.setColor(new Color(0x8A4636)); g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(mt == 0 ? new QuadCurve2D.Double(42, my, 50, my + 3.5, 58, my - 1.5) : new QuadCurve2D.Double(43, my, 50, my + 3, 57, my)); }
    }

    /** Avatar: your own image if one exists, otherwise a shaded cartoon boy / girl drawn with Java2D. */
    static void avatar(Graphics2D g, Player p, int x, int y, int d) {
        int pid = p.getPlayerID(), id = Math.abs(pid);
        boolean girl = "girl".equals(GENDER.get(pid));
        Color[] c = PAL[id % PAL.length];
        Shape oldClip = g.getClip(); AffineTransform oldT = g.getTransform();
        g.setPaint(new GradientPaint(x, y, c[0], x + d, y + d, c[1]));
        g.fillOval(x, y, d, d);
        g.clip(new Ellipse2D.Double(x, y, d, d));
        BufferedImage im = imageFor(p);
        if (im != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double sc = Math.max(d / (double) im.getWidth(), d / (double) im.getHeight());
            int w = (int) Math.ceil(im.getWidth() * sc), h = (int) Math.ceil(im.getHeight() * sc);
            g.drawImage(im, x + (d - w) / 2, y + (h > w ? 0 : (d - h) / 2), w, h, null);
        } else {
            g.translate(x, y); g.scale(d / 100.0, d / 100.0);
            drawFace(g, pid, girl);
            g.setTransform(oldT);
        }
        g.setClip(oldClip);
        g.setColor(alpha(Color.WHITE, 90)); g.setStroke(new BasicStroke(2f)); g.drawOval(x, y, d, d);
    }

    /** Runs code from the project classes (which print to the console) and returns their message for the status bar. */
    static String say(Runnable r) {
        PrintStream old = System.out;
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        System.setOut(new PrintStream(b, true));
        try { r.run(); } finally { System.setOut(old); }
        String[] lines = b.toString().trim().split("\\R");
        for (String l : lines) { String t = l.trim(); if (t.endsWith("!") || t.endsWith(".")) return t; }
        return lines[0].trim();
    }

    void status(String m) {
        String l = m.toLowerCase();
        boolean bad = l.matches(".*(not |cannot|can't|full|empty|invalid|already|exists|must|too large|negative|no match|need |select|enter|click).*")
                && !l.contains("successfully");
        statusColor = bad ? RED : GREEN;
        statusLbl.setText(m);
        statusLbl.setForeground(statusColor);
        repaint();
    }

    static Integer num(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; } }

    static JTextField fld(String t) {
        JTextField x = new JTextField(t, 16);
        x.setBackground(CARD); x.setForeground(TEXT); x.setCaretColor(TEXT); x.setFont(f(Font.PLAIN, 14));
        x.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(6, 8, 6, 8)));
        return x;
    }

    static void styleCombo(JComboBox<?> b) {
        b.setBackground(CARD); b.setForeground(TEXT); b.setFont(f(Font.BOLD, 13));
        b.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean fo) {
                super.getListCellRendererComponent(l, v, i, s, fo);
                if (v instanceof Player) { Player p = (Player) v; setText(p.getName() + "  (ID " + p.getPlayerID() + ")"); }
                else if (v instanceof team) { team t = (team) v; setText(t.getTeamName() + "  (ID " + t.getTeamID() + ")"); }
                setBackground(s ? PURPLE : CARD); setForeground(TEXT); setBorder(new EmptyBorder(5, 8, 5, 8));
                return this;
            }
        });
    }

    boolean form(String title, String[] names, JComponent[] fields) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.setBackground(PANEL);
        for (int i = 0; i < names.length; i++) { p.add(label(names[i], Font.PLAIN, 12, MUTED)); p.add(fields[i]); }
        return JOptionPane.showConfirmDialog(this, p, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                == JOptionPane.OK_OPTION;
    }

    JComboBox<Player> playerBox() {
        JComboBox<Player> b = new JComboBox<>(players.getPlayersArray()); styleCombo(b); return b;
    }

    // ======================================================================
    //  custom components
    // ======================================================================
    static class Round extends JPanel {
        Color fill, line; int arc = 20;
        Round(Color fill, Color line) { this.fill = fill; this.line = line; setOpaque(false); }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            g.setColor(fill); g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (line != null) { g.setColor(line); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); }
            g.dispose();
        }
    }

    static class Btn extends JButton {
        Color c; boolean outline;
        Btn(String t, Color c, boolean outline, boolean small) {
            super(t); this.c = c; this.outline = outline;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
            setForeground(Color.WHITE); setFont(f(Font.BOLD, small ? 11 : 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(small ? new Insets(5, 8, 5, 8) : new Insets(9, 18, 9, 18));
        }
        Btn(String t, Color c) { this(t, c, false, false); }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            boolean h = getModel().isRollover();
            g.setColor(outline ? alpha(c, h ? 70 : 28) : (h ? c.brighter() : c));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            if (outline) { g.setColor(c); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14); }
            g.dispose(); super.paintComponent(g0);
        }
    }

    class NavBtn extends JButton {
        final String top, sub; boolean sel;
        NavBtn(String top, String sub) {
            this.top = top; this.sub = sub;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(190, 54));
        }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            if (sel) {
                g.setPaint(new GradientPaint(0, 0, PURPLE, getWidth(), 0, alpha(PURPLE, 40)));
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g.setColor(ORANGE); g.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (getModel().isRollover()) {
                g.setColor(alpha(Color.WHITE, 14)); g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g.setColor(sel ? Color.WHITE : TEXT); g.setFont(f(Font.BOLD, 14)); g.drawString(top, 18, 24);
            g.setColor(sel ? new Color(0xDDD6FE) : MUTED); g.setFont(f(Font.PLAIN, 11)); g.drawString(sub, 18, 40);
            g.dispose();
        }
    }

    /** One of the two big "pick a side" cards in the arena. */
    class Fighter extends JPanel {
        final int side; final Color accent; final JComboBox<Player> box = new JComboBox<>();
        Fighter(int side, Color accent) {
            this.side = side; this.accent = accent;
            setOpaque(false); setLayout(new BorderLayout()); setPreferredSize(new Dimension(300, 370));
            styleCombo(box);
            JPanel s = clear(new BorderLayout()); s.setBorder(new EmptyBorder(0, 24, 20, 24)); s.add(box);
            add(s, BorderLayout.SOUTH);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            box.addActionListener(e -> repaint());
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (sel() == null) return;
                    winnerSide = (winnerSide == Fighter.this.side) ? 0 : Fighter.this.side;
                    f1.repaint(); f2.repaint();
                }
            });
        }
        Player sel() { return (Player) box.getSelectedItem(); }
        void select(int id) {
            for (int i = 0; i < box.getItemCount(); i++) if (box.getItemAt(i).getPlayerID() == id) { box.setSelectedIndex(i); return; }
        }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            int w = getWidth(), h = getHeight(); boolean win = winnerSide == side;
            g.setPaint(new GradientPaint(0, 0, alpha(accent, 95), 0, h, new Color(14, 14, 28)));
            g.fillRoundRect(0, 0, w - 1, h - 1, 28, 28);
            g.setColor(win ? GOLD : accent); g.setStroke(new BasicStroke(win ? 4f : 2f));
            g.drawRoundRect(2, 2, w - 5, h - 5, 28, 28);
            Player p = sel();
            if (p == null) { g.setColor(MUTED); g.setFont(f(Font.BOLD, 16)); center(g, "NO PLAYER", w / 2, h / 2); }
            else {
                avatar(g, p, w / 2 - 55, 28, 110);
                g.setColor(TEXT); g.setFont(f(Font.BOLD, 24)); center(g, p.getName(), w / 2, 170);
                g.setColor(MUTED); g.setFont(f(Font.PLAIN, 12)); center(g, "ID " + p.getPlayerID() + "  |  " + tier(p.getScore()), w / 2, 192);
                g.setColor(win ? GOLD : accent.brighter()); g.setFont(f(Font.BOLD, 40)); center(g, "" + p.getScore(), w / 2, 242);
                g.setColor(MUTED); g.setFont(f(Font.PLAIN, 11)); center(g, "SCORE", w / 2, 260);
                if (win) {
                    g.setColor(GOLD); g.fillOval(w - 50, 16, 34, 34);
                    g.setColor(Color.BLACK); g.setFont(f(Font.BOLD, 18)); center(g, "\u2605", w - 33, 40);
                }
            }
            g.setColor(win ? GOLD : MUTED); g.setFont(f(Font.BOLD, 12));
            center(g, win ? "\u2605 WINNER SELECTED" : "CLICK CARD TO PICK WINNER", w / 2, h - 66);
            g.dispose();
        }
    }

    /** Circular-queue slots, drawn front to rear. */
    class QueueView extends JPanel {
        QueueView() { setOpaque(false); }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            Player[] q = UIAccess.queueItems(queue); int cap = UIAccess.queueCapacity(queue), cols = 5, rows = 2, pad = 12;
            int sw = (getWidth() - pad * (cols + 1)) / cols, sh = Math.min(190, (getHeight() - pad * (rows + 1)) / rows);
            for (int i = 0; i < cap; i++) {
                int x = pad + (i % cols) * (sw + pad), y = pad + (i / cols) * (sh + pad);
                boolean on = i < q.length;
                g.setColor(on ? CARD : alpha(CARD, 90)); g.fillRoundRect(x, y, sw, sh, 20, 20);
                g.setColor(on ? PURPLE2 : LINE);
                g.setStroke(on ? new BasicStroke(2f) : new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6, 6}, 0));
                g.drawRoundRect(x, y, sw, sh, 20, 20);
                g.setColor(MUTED); g.setFont(f(Font.BOLD, 12)); g.drawString("#" + (i + 1), x + 12, y + 22);
                if (on) {
                    Player p = q[i];
                    avatar(g, p, x + sw / 2 - 30, y + 34, 60);
                    g.setColor(TEXT); g.setFont(f(Font.BOLD, 14)); center(g, p.getName(), x + sw / 2, y + 120);
                    g.setColor(MUTED); g.setFont(f(Font.PLAIN, 11)); center(g, "ID " + p.getPlayerID() + "  |  " + p.getScore() + " pts", x + sw / 2, y + 138);
                    if (i == 0) { g.setColor(ORANGE); g.setFont(f(Font.BOLD, 11)); center(g, "FRONT \u2022 NEXT UP", x + sw / 2, y + sh - 14); }
                    else if (i == q.length - 1) { g.setColor(BLUE); g.setFont(f(Font.BOLD, 11)); center(g, "REAR", x + sw / 2, y + sh - 14); }
                } else { g.setColor(LINE); g.setFont(f(Font.BOLD, 13)); center(g, "EMPTY SLOT", x + sw / 2, y + sh / 2 + 4); }
            }
            g.dispose();
        }
    }

    /** Top-3 podium. */
    class Podium extends JPanel {
        Player[] top = new Player[0];
        Podium() { setOpaque(false); setPreferredSize(new Dimension(100, 300)); }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            int w = getWidth(), base = getHeight() - 10, cw = Math.min(190, w / 4), gap = 16;
            int[] order = {1, 0, 2}, hs = {120, 170, 90}; Color[] cols = {new Color(0xC0C7D6), GOLD, new Color(0xCD7F32)};
            int startX = w / 2 - (cw * 3 + gap * 2) / 2;
            for (int k = 0; k < 3; k++) {
                int idx = order[k]; int x = startX + k * (cw + gap), h = hs[k], y = base - h;
                g.setPaint(new GradientPaint(0, y, alpha(cols[k], 150), 0, base, alpha(cols[k], 20)));
                g.fillRoundRect(x, y, cw, h, 18, 18);
                g.setColor(cols[k]); g.setStroke(new BasicStroke(2f)); g.drawRoundRect(x, y, cw, h, 18, 18);
                g.setFont(f(Font.BOLD, 34)); center(g, "" + (idx + 1), x + cw / 2, base - h / 2 + 8);
                if (idx < top.length) {
                    Player p = top[idx];
                    avatar(g, p, x + cw / 2 - 28, y - 84, 56);
                    g.setColor(TEXT); g.setFont(f(Font.BOLD, 14)); center(g, p.getName(), x + cw / 2, y - 8);
                    g.setColor(cols[k]); g.setFont(f(Font.BOLD, 13)); center(g, p.getScore() + " pts", x + cw / 2, base - 14);
                    if (idx == 0) { g.setColor(GOLD); g.setFont(f(Font.BOLD, 22)); center(g, "\u2605", x + cw / 2, y - 92); }
                }
            }
            g.dispose();
        }
    }

    class RankRow extends JPanel {
        final int rank, max; final Player p;
        RankRow(int rank, Player p, int max) { this.rank = rank; this.p = p; this.max = Math.max(1, max); setOpaque(false); setPreferredSize(new Dimension(100, 56)); }
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g); int w = getWidth(), h = getHeight();
            g.setColor(CARD); g.fillRoundRect(0, 2, w - 1, h - 6, 16, 16);
            g.setColor(MUTED); g.setFont(f(Font.BOLD, 16)); g.drawString("" + rank, 18, h / 2 + 6);
            avatar(g, p, 52, 8, 38);
            g.setColor(TEXT); g.setFont(f(Font.BOLD, 14)); g.drawString(p.getName(), 102, h / 2 - 2);
            g.setColor(MUTED); g.setFont(f(Font.PLAIN, 11)); g.drawString("ID " + p.getPlayerID() + "  |  " + tier(p.getScore()), 102, h / 2 + 14);
            int bx = 280, bw = Math.max(40, w - bx - 100);
            g.setColor(alpha(Color.WHITE, 18)); g.fillRoundRect(bx, h / 2 - 5, bw, 10, 10, 10);
            g.setPaint(new GradientPaint(bx, 0, PURPLE, bx + bw, 0, ORANGE));
            g.fillRoundRect(bx, h / 2 - 5, (int) (bw * (p.getScore() / (double) max)), 10, 10, 10);
            g.setColor(PURPLE2); g.setFont(f(Font.BOLD, 16)); g.drawString("" + p.getScore(), w - 70, h / 2 + 6);
            g.dispose();
        }
    }

    // ======================================================================
    //  frame layout
    // ======================================================================
    public ArcadeUI() {
        setLayout(new BorderLayout(0, 0));
        // sample players, same as Main.java
        say(() -> {
            // Five boys and five girls are loaded as the default demo roster.
            players.addPlayer(new Player(101, "Ali", 50));
            players.addPlayer(new Player(102, "Ahmed", 70));
            players.addPlayer(new Player(103, "Sara", 90));
            players.addPlayer(new Player(104, "Ayesha", 80));
            players.addPlayer(new Player(105, "Abdullah", 60));
            players.addPlayer(new Player(106, "Bilal", 65));
            players.addPlayer(new Player(107, "Usman", 75));
            players.addPlayer(new Player(108, "Maira", 85));
            players.addPlayer(new Player(109, "Hira", 55));
            players.addPlayer(new Player(110, "Zoya", 95));
        });

        GENDER.put(101, "boy"); GENDER.put(102, "boy"); GENDER.put(105, "boy");
        GENDER.put(106, "boy"); GENDER.put(107, "boy");
        GENDER.put(103, "girl"); GENDER.put(104, "girl"); GENDER.put(108, "girl");
        GENDER.put(109, "girl"); GENDER.put(110, "girl");

        DataStore.Data saved = DataStore.load();      // shared data file (also used by Main)
        if (saved != null) adopt(saved);

        add(buildHeader(), BorderLayout.NORTH);
        JPanel west = clear(new BorderLayout()); west.setBorder(new EmptyBorder(8, 14, 14, 8));
        west.add(buildNav(), BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        content.setBorder(new EmptyBorder(8, 8, 8, 18));
        content.add(buildArena(), VIEWS[0]); content.add(buildPlayers(), VIEWS[1]); content.add(buildQueue(), VIEWS[2]);
        content.add(buildTeams(), VIEWS[3]); content.add(buildHistory(), VIEWS[4]); content.add(buildBoard(), VIEWS[5]);
        add(content, BorderLayout.CENTER);

        JPanel bar = clear(new FlowLayout(FlowLayout.LEFT, 22, 8)); bar.add(statusLbl);
        add(bar, BorderLayout.SOUTH);
        showView(0);
        ready = true;
        refreshAll();     // also creates arcade_data.txt the first time
        // If the console menu (Main) changes the data file, reload it here automatically.
        new javax.swing.Timer(1000, e -> {
            if (DataStore.changedOutside()) {
                DataStore.Data d = DataStore.load();
                if (d != null) { adopt(d); winnerSide = 0; refreshAll(); status("Data reloaded from arcade_data.txt (changed outside the UI)."); }
            }
        }).start();
    }

    boolean ready = false;

    /** Replace all data with what was loaded from the shared file. */
    void adopt(DataStore.Data d) {
        players = d.players; queue = d.queue; history = d.history; matches = d.matches; teams = d.teams;
        GENDER.putAll(d.gender);
    }

    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(BG); g.fillRect(0, 0, getWidth(), getHeight());
        g.setPaint(new RadialGradientPaint(new Point2D.Float(180, 0), 520, new float[]{0, 1}, new Color[]{new Color(255, 106, 61, 60), new Color(0, 0, 0, 0)}));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setPaint(new RadialGradientPaint(new Point2D.Float(getWidth() - 100, getHeight()), 620, new float[]{0, 1}, new Color[]{new Color(124, 58, 237, 80), new Color(0, 0, 0, 0)}));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(statusColor); g.fillOval(10, getHeight() - 24, 9, 9);
        g.dispose();
    }

    JComponent buildHeader() {
        JPanel h = clear(new BorderLayout()); h.setBorder(new EmptyBorder(16, 22, 6, 22));
        JPanel left = clear(new GridLayout(2, 1));
        JLabel t = new JLabel("<html><span style='color:#F1F1FB'>ARCADE</span><span style='color:#FF6A3D'>X</span></html>");
        t.setFont(f(Font.BOLD, 30));
        left.add(t); left.add(label("GAMING ARCADE MANAGER  \u2022  TOURNAMENT CONTROL ROOM", Font.PLAIN, 11, MUTED));
        h.add(left, BorderLayout.WEST);
        JPanel right = clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        String[] names = {"PLAYERS", "IN QUEUE", "MATCHES", "TEAMS"}; Color[] cs = {PURPLE2, GREEN, ORANGE, BLUE};
        for (int i = 0; i < 4; i++) {
            Round r = new Round(PANEL, LINE); r.setLayout(new GridLayout(2, 1)); r.setBorder(new EmptyBorder(6, 16, 6, 16));
            chips[i] = label("0", Font.BOLD, 20, cs[i]); chips[i].setHorizontalAlignment(SwingConstants.CENTER);
            JLabel n = label(names[i], Font.PLAIN, 10, MUTED); n.setHorizontalAlignment(SwingConstants.CENTER);
            r.add(chips[i]); r.add(n); right.add(r);
        }
        h.add(right, BorderLayout.EAST);
        return h;
    }

    JComponent buildNav() {
        JPanel p = clear(new GridLayout(0, 1, 0, 6));
        for (int i = 0; i < 6; i++) {
            final int k = i; nav[i] = new NavBtn(VIEWS[i], SUBS[i]); nav[i].addActionListener(e -> showView(k)); p.add(nav[i]);
        }
        return p;
    }

    void showView(int i) {
        cards.show(content, VIEWS[i]);
        for (int k = 0; k < nav.length; k++) { nav[k].sel = (k == i); nav[k].repaint(); }
    }

    JPanel title(String big, String small, JComponent right) {
        JPanel p = clear(new BorderLayout()); p.setBorder(new EmptyBorder(4, 6, 10, 6));
        JPanel l = clear(new GridLayout(2, 1));
        l.add(label(big, Font.BOLD, 24, TEXT)); l.add(label(small, Font.PLAIN, 12, MUTED));
        p.add(l, BorderLayout.WEST); if (right != null) p.add(right, BorderLayout.EAST);
        return p;
    }

    JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c); s.setOpaque(false); s.getViewport().setOpaque(false);
        s.setBorder(null); s.getVerticalScrollBar().setUnitIncrement(18); return s;
    }

    // ======================================================================
    //  views
    // ======================================================================
    JComponent buildArena() {
        JPanel p = clear(new BorderLayout(0, 12));
        JPanel head = clear(new GridLayout(2, 1)); head.setBorder(new EmptyBorder(2, 0, 4, 0));
        JLabel big = label("PICK A SIDE. OWN THE MOMENT.", Font.BOLD, 34, TEXT); big.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sm = label("Choose two players, click the winner's card and confirm the result.", Font.PLAIN, 13, MUTED); sm.setHorizontalAlignment(SwingConstants.CENTER);
        head.add(big); head.add(sm); p.add(head, BorderLayout.NORTH);

        f1 = new Fighter(1, ORANGE); f2 = new Fighter(2, BLUE);
        JPanel vs = clear(new GridBagLayout()); vs.setPreferredSize(new Dimension(90, 100));
        JLabel v = label("VS", Font.BOLD, 34, GOLD); vs.add(v);
        JPanel wrap = clear(new GridLayout(1, 3, 14, 0)); wrap.setBorder(new EmptyBorder(0, 10, 0, 10));
        wrap.add(f1); wrap.add(vs); wrap.add(f2);
        p.add(wrap, BorderLayout.CENTER);

        Round bar = new Round(PANEL, LINE); bar.setLayout(new FlowLayout(FlowLayout.CENTER, 16, 14));
        points = new JSpinner(new SpinnerNumberModel(10, 1, 1000000, 5)); points.setFont(f(Font.BOLD, 14));
        JTextField tf = ((JSpinner.DefaultEditor) points.getEditor()).getTextField(); tf.setBackground(CARD); tf.setForeground(TEXT);
        points.setPreferredSize(new Dimension(90, 34));
        Btn fill = new Btn("Fill from queue", PURPLE2, true, false), confirm = new Btn("CONFIRM RESULT", ORANGE), undo = new Btn("Undo last match", RED, true, false);
        confirm.setFont(f(Font.BOLD, 15)); confirm.setMargin(new Insets(11, 30, 11, 30));
        bar.add(label("WINNING POINTS", Font.BOLD, 11, MUTED)); bar.add(points); bar.add(fill); bar.add(confirm); bar.add(undo);
        p.add(bar, BorderLayout.SOUTH);

        fill.addActionListener(e -> {
            if (queue.getSize() < 2) { status("Need at least 2 players in the waiting queue."); return; }
            Player[] o = new Player[2];
            say(() -> { o[0] = queue.dequeue(); o[1] = queue.dequeue(); });
            winnerSide = 0; refreshAll(); f1.select(o[0].getPlayerID()); f2.select(o[1].getPlayerID());
            status(o[0].getName() + " and " + o[1].getName() + " called from the waiting queue.");
        });
        confirm.addActionListener(e -> confirmMatch());
        undo.addActionListener(e -> undoMatch());
        return p;
    }

    void confirmMatch() {
        Player a = f1.sel(), b = f2.sel();
        if (a == null || b == null) { status("Select two players first."); return; }
        if (winnerSide == 0) { status("Click a fighter card to choose the winner."); return; }
        int win = winnerSide == 1 ? a.getPlayerID() : b.getPlayerID(), pts = (Integer) points.getValue();
        String m = say(() -> matches.completeMatch(a.getPlayerID(), b.getPlayerID(), win, pts));
        winnerSide = 0; refreshAll(); status(m);
    }

    void undoMatch() {
        if (history.isEmpty()) { status("No match available to undo!"); return; }
        status(say(() -> matches.undoLastMatch()).replace("!", "") + " - scores restored.");
        refreshAll();
    }

    JComponent buildPlayers() {
        JPanel p = clear(new BorderLayout());
        JPanel tools = clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search = fld(""); search.setPreferredSize(new Dimension(190, 34));
        Btn go = new Btn("Search", PURPLE, true, false), all = new Btn("Show all", MUTED, true, false), add = new Btn("+ Add Player", ORANGE);
        tools.add(search); tools.add(go); tools.add(all); tools.add(add);
        p.add(title("PLAYERS", "Registered players stored in a singly linked list", tools), BorderLayout.NORTH);
        playersGrid = clear(new GridLayout(0, 3, 14, 14));
        JPanel wrap = clear(new BorderLayout()); wrap.setBorder(new EmptyBorder(0, 6, 10, 6)); wrap.add(playersGrid, BorderLayout.NORTH);
        p.add(scroll(wrap), BorderLayout.CENTER);
        go.addActionListener(e -> {
            query = search.getText().trim(); refreshPlayers();
            if (!query.isEmpty() && foundPlayer() == null) status("Player not found!"); else if (!query.isEmpty()) status("Player found.");
        });
        search.addActionListener(e -> go.doClick());
        all.addActionListener(e -> { query = ""; search.setText(""); refreshPlayers(); status("Showing all players."); });
        add.addActionListener(e -> addPlayerDialog());
        return p;
    }

    Player foundPlayer() {
        if (query.isEmpty()) return null;
        Integer id = num(query);
        return id != null ? players.searchPlayer(id) : players.searchPlayer(query);
    }

    void addPlayerDialog() {
        JTextField id = fld(""), name = fld(""), score = fld("0");
        JComboBox<String> gender = new JComboBox<>(new String[]{"Boy", "Girl"}); styleCombo(gender);
        if (!form("Add New Player", new String[]{"Player ID", "Player name", "Gender (avatar)", "Starting score"}, new JComponent[]{id, name, gender, score})) return;
        Integer i = num(id.getText()), s = num(score.getText());
        if (i == null) { status("Please enter a valid whole number for the ID."); return; }
        if (players.searchPlayer(i) != null) { status("Player ID already exists!"); return; }
        if (name.getText().trim().isEmpty()) { status("The name field cannot be empty."); return; }
        if (s == null || s < 0) { status("Score must be a whole number and cannot be negative."); return; }
        String msg = say(() -> players.addPlayer(new Player(i, name.getText().trim(), s)));
        if (players.searchPlayer(i) != null) GENDER.put(i, "Girl".equals(gender.getSelectedItem()) ? "girl" : "boy");
        status(msg); refreshAll();
    }

    void scoreDialog(Player p) {
        JTextField s = fld("" + p.getScore());
        if (!form("Update score - " + p.getName(), new String[]{"New score"}, new JComponent[]{s})) return;
        Integer v = num(s.getText());
        if (v == null) { status("Please enter a valid whole number."); return; }
        status(say(() -> players.updatePlayerScore(p.getPlayerID(), v))); refreshAll();
    }

    void deletePlayer(Player p) {
        int r = JOptionPane.showConfirmDialog(this, "Delete " + p.getName() + " (ID " + p.getPlayerID() + ")?", "Delete player", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        boolean[] ok = new boolean[1];
        String m = say(() -> { ok[0] = players.deletePlayer(p.getPlayerID()); if (ok[0]) queue.removePlayer(p.getPlayerID()); });
        status(ok[0] ? "Player deleted and removed from the waiting queue, if present." : m); refreshAll();
    }

    void enqueue(Player p) { status(say(() -> queue.enqueue(p))); refreshAll(); }

    class PlayerCard extends Round {
        final Player p; final boolean champ;
        PlayerCard(Player p, boolean champ) {
            super(new Color(0x12234A), new Color(0x1F3A78)); this.p = p; this.champ = champ;
            if (champ) { fill = new Color(0x2B1B5E); line = PURPLE; }
            setLayout(new BorderLayout()); setPreferredSize(new Dimension(250, 215));
            JPanel b = clear(new GridLayout(1, 3, 6, 0)); b.setBorder(new EmptyBorder(0, 14, 14, 14));
            Btn q = new Btn("Queue", GREEN, true, true), s = new Btn("Score", BLUE, true, true), d = new Btn("Delete", RED, true, true);
            q.addActionListener(e -> enqueue(p)); s.addActionListener(e -> scoreDialog(p)); d.addActionListener(e -> deletePlayer(p));
            b.add(q); b.add(s); b.add(d); add(b, BorderLayout.SOUTH);
        }
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create(); aa(g); int w = getWidth();
            avatar(g, p, w / 2 - 31, 16, 62);
            if (champ) { g.setColor(GOLD); g.fillOval(w / 2 + 18, 12, 24, 24); g.setColor(Color.BLACK); g.setFont(f(Font.BOLD, 14)); center(g, "\u2605", w / 2 + 30, 30); }
            g.setColor(TEXT); g.setFont(f(Font.BOLD, 16)); center(g, p.getName(), w / 2, 106);
            g.setColor(BLUE); g.setFont(f(Font.BOLD, 13)); center(g, p.getScore() + " PTS  |  ID " + p.getPlayerID(), w / 2, 126);
            boolean inQ = UIAccess.queueItems(queue).length > 0 && queue.containsPlayer(p.getPlayerID());
            String b = inQ ? "IN QUEUE" : tier(p.getScore()); Color bc = inQ ? GREEN : new Color(0xA7B6D8);
            g.setFont(f(Font.BOLD, 11)); int bw = g.getFontMetrics().stringWidth(b) + 24;
            g.setColor(bc); g.drawRoundRect(w / 2 - bw / 2, 140, bw, 22, 10, 10); center(g, b, w / 2, 155);
            g.dispose();
        }
    }

    JComponent buildQueue() {
        JPanel p = clear(new BorderLayout());
        JPanel tools = clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Btn join = new Btn("+ Join Queue", ORANGE), serve = new Btn("Serve Next (Dequeue)", GREEN, true, false), peek = new Btn("Peek", BLUE, true, false);
        tools.add(peek); tools.add(serve); tools.add(join);
        p.add(title("WAITING QUEUE", "Circular queue, first in first out (capacity 10)", tools), BorderLayout.NORTH);
        queueView = new QueueView(); p.add(queueView, BorderLayout.CENTER);
        join.addActionListener(e -> {
            JComboBox<Player> b = playerBox();
            if (b.getItemCount() == 0) { status("No players registered!"); return; }
            if (form("Add player to waiting queue", new String[]{"Player"}, new JComponent[]{b})) enqueue((Player) b.getSelectedItem());
        });
        serve.addActionListener(e -> { status(say(() -> queue.dequeue())); refreshAll(); });
        peek.addActionListener(e -> {
            Player[] r = new Player[1]; String m = say(() -> r[0] = queue.peek());
            status(r[0] != null ? "Next player: " + r[0].getName() + " (ID: " + r[0].getPlayerID() + ")" : m);
        });
        return p;
    }

    JComponent buildTeams() {
        JPanel p = clear(new BorderLayout());
        JPanel tools = clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Btn create = new Btn("+ Create Team", ORANGE), assign = new Btn("Assign Player", PURPLE2, true, false);
        tools.add(assign); tools.add(create);
        p.add(title("TEAMS", "Teams hold their members in a manually managed array", tools), BorderLayout.NORTH);
        teamsGrid = clear(new GridLayout(0, 3, 14, 14));
        JPanel wrap = clear(new BorderLayout()); wrap.setBorder(new EmptyBorder(0, 6, 10, 6)); wrap.add(teamsGrid, BorderLayout.NORTH);
        p.add(scroll(wrap), BorderLayout.CENTER);
        create.addActionListener(e -> {
            JTextField id = fld(""), name = fld("");
            if (!form("Create Team", new String[]{"Team ID", "Team name"}, new JComponent[]{id, name})) return;
            Integer i = num(id.getText());
            if (i == null) { status("Please enter a valid whole number for the team ID."); return; }
            status(say(() -> teams.createTeam(i, name.getText()))); refreshAll();
        });
        assign.addActionListener(e -> {
            team[] ts = UIAccess.teams(teams);
            if (ts.length == 0) { status("No teams available! Create a team first."); return; }
            JComboBox<team> tb = new JComboBox<>(ts); styleCombo(tb); JComboBox<Player> pb = playerBox();
            if (!form("Assign player to team", new String[]{"Team", "Player"}, new JComponent[]{tb, pb})) return;
            team t = (team) tb.getSelectedItem(); Player pl = (Player) pb.getSelectedItem();
            status(say(() -> teams.assignPlayer(t.getTeamID(), pl))); refreshAll();
        });
        return p;
    }

    JComponent buildHistory() {
        JPanel p = clear(new BorderLayout());
        Btn undo = new Btn("Undo last match", RED);
        p.add(title("MATCH HISTORY", "Match stack, last in first out (newest on top)", undo), BorderLayout.NORTH);
        historyList = clear(new GridLayout(0, 1, 0, 10));
        JPanel wrap = clear(new BorderLayout()); wrap.setBorder(new EmptyBorder(0, 6, 10, 6)); wrap.add(historyList, BorderLayout.NORTH);
        p.add(scroll(wrap), BorderLayout.CENTER);
        undo.addActionListener(e -> undoMatch());
        return p;
    }

    JComponent buildBoard() {
        JPanel p = clear(new BorderLayout());
        p.add(title("LEADERBOARD", "Players ranked by score using Bubble Sort", null), BorderLayout.NORTH);
        podium = new Podium();
        JPanel mid = clear(new BorderLayout(0, 8)); mid.add(podium, BorderLayout.NORTH);
        boardRows = clear(new GridLayout(0, 1, 0, 4));
        JPanel wrap = clear(new BorderLayout()); wrap.setBorder(new EmptyBorder(0, 6, 8, 6)); wrap.add(boardRows, BorderLayout.NORTH);
        mid.add(scroll(wrap), BorderLayout.CENTER);
        p.add(mid, BorderLayout.CENTER);
        return p;
    }

    // ======================================================================
    //  refresh
    // ======================================================================
    Player[] sorted() { Player[] a = players.getPlayersArray(); say(() -> board.bubbleSort(a)); return a; }

    void refreshAll() {
        chips[0].setText("" + players.getSize()); chips[1].setText(queue.getSize() + "/" + UIAccess.queueCapacity(queue));
        chips[2].setText("" + UIAccess.matchCount(history)); chips[3].setText("" + UIAccess.teamCount(teams));
        int a = f1.sel() == null ? -1 : f1.sel().getPlayerID(), b = f2.sel() == null ? -1 : f2.sel().getPlayerID();
        Player[] all = players.getPlayersArray();
        for (Player pl : all) imageFor(pl);   // give every player a picture in list order
        f1.box.setModel(new DefaultComboBoxModel<>(all)); f2.box.setModel(new DefaultComboBoxModel<>(all));
        if (all.length > 0) { f1.box.setSelectedIndex(0); f2.box.setSelectedIndex(Math.min(1, all.length - 1)); }
        f1.select(a); f2.select(b);
        refreshPlayers(); refreshTeams(); refreshHistory(); refreshBoard();
        queueView.repaint(); f1.repaint(); f2.repaint(); repaint();
        if (ready) DataStore.save(players, queue, history, matches, teams, GENDER);   // every change is written to the data file
    }

    void refreshPlayers() {
        playersGrid.removeAll();
        Player champ = players.getSize() > 0 ? sorted()[0] : null;
        Player[] list = players.getPlayersArray();
        if (!query.isEmpty()) { Player f = foundPlayer(); list = f == null ? new Player[0] : new Player[]{f}; }
        for (Player p : list) playersGrid.add(new PlayerCard(p, p == champ));
        if (list.length == 0) playersGrid.add(label(query.isEmpty() ? "No players registered!" : "Player not found!", Font.BOLD, 15, MUTED));
        playersGrid.revalidate(); playersGrid.repaint();
    }

    void refreshTeams() {
        teamsGrid.removeAll();
        for (team t : UIAccess.teams(teams)) {
            Round r = new Round(CARD, LINE); r.setLayout(new BorderLayout(0, 8)); r.setBorder(new EmptyBorder(14, 16, 14, 16));
            JPanel h = clear(new BorderLayout());
            h.add(label(t.getTeamName(), Font.BOLD, 17, TEXT), BorderLayout.WEST);
            h.add(label(UIAccess.members(t).length + " members", Font.BOLD, 11, PURPLE2), BorderLayout.EAST);
            r.add(h, BorderLayout.NORTH);
            JPanel m = clear(new GridLayout(0, 1, 0, 6));
            for (Player p : UIAccess.members(t)) m.add(label("\u25CF  " + p.getName() + "   (ID " + p.getPlayerID() + ", " + p.getScore() + " pts)", Font.PLAIN, 13, TEXT));
            if (UIAccess.members(t).length == 0) m.add(label("No players assigned!", Font.PLAIN, 13, MUTED));
            r.add(m, BorderLayout.CENTER);
            r.add(label("Team ID " + t.getTeamID(), Font.PLAIN, 11, MUTED), BorderLayout.SOUTH);
            teamsGrid.add(r);
        }
        if (UIAccess.teamCount(teams) == 0) teamsGrid.add(label("No teams available! Create one.", Font.BOLD, 15, MUTED));
        teamsGrid.revalidate(); teamsGrid.repaint();
    }

    void refreshHistory() {
        historyList.removeAll(); Match[] ms = UIAccess.matches(history);
        for (int i = 0; i < ms.length; i++) {
            Match m = ms[i];
            Round r = new Round(CARD, i == 0 ? PURPLE2 : LINE); r.setLayout(new BorderLayout(14, 0)); r.setBorder(new EmptyBorder(12, 18, 12, 18));
            r.add(label("#" + m.getMatchID(), Font.BOLD, 26, i == 0 ? ORANGE : MUTED), BorderLayout.WEST);
            JPanel c = clear(new GridLayout(2, 1));
            c.add(label(m.getPlayer1().getName() + "  vs  " + m.getPlayer2().getName() + (i == 0 ? "     TOP OF STACK" : ""), Font.BOLD, 15, TEXT));
            c.add(label("Before " + m.getOldScore1() + " - " + m.getOldScore2() + "   >   After " + m.getNewScore1() + " - " + m.getNewScore2(), Font.PLAIN, 12, MUTED));
            r.add(c, BorderLayout.CENTER);
            int gain = (m.getNewScore1() - m.getOldScore1()) + (m.getNewScore2() - m.getOldScore2());
            r.add(label("\u2605 " + m.getWinner() + "  +" + gain, Font.BOLD, 15, GOLD), BorderLayout.EAST);
            historyList.add(r);
        }
        if (ms.length == 0) historyList.add(label("No match history available!", Font.BOLD, 15, MUTED));
        historyList.revalidate(); historyList.repaint();
    }

    void refreshBoard() {
        Player[] s = sorted();
        podium.top = s; podium.repaint(); boardRows.removeAll();
        int max = s.length > 0 ? s[0].getScore() : 1;
        for (int i = 3; i < s.length; i++) boardRows.add(new RankRow(i + 1, s[i], max));
        boardRows.revalidate(); boardRows.repaint();
    }

    // ======================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
            UIManager.put("OptionPane.background", PANEL); UIManager.put("Panel.background", PANEL);
            UIManager.put("OptionPane.messageForeground", TEXT); UIManager.put("Label.foreground", TEXT);
            UIManager.put("ComboBox.selectionBackground", PURPLE); UIManager.put("ComboBox.selectionForeground", TEXT);
            JFrame fr = new JFrame("Gaming Arcade Manager");
            fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fr.setContentPane(new ArcadeUI());
            fr.setSize(1240, 790); fr.setMinimumSize(new Dimension(1100, 700));
            fr.setLocationRelativeTo(null); fr.setVisible(true);
        });
    }
}
