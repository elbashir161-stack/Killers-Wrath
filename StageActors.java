import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * The people in the classroom scenes: the teacher, Priya, Jade and the other students.
 * Students sit at their desks; the sitting pose is the top part of the standing sprite, so the
 * desk hides the rest. Gestures are drawn as simple arm and head movements.
 */
public class StageActors {
    public static final String TEACHER = "mr_davies", PRIYA = "priya", JADE = "jade";
    private static final int SEAT_H = 21;             // rows of the sprite visible when seated
    private static final int SKIN = 0xFFC4916A;

    // named students: maya, priya, tom, jamie (jade has his own seat)
    private static final String[] NAMED = {"maya", "priya", "tom", "jamie"};
    private static final int[][] NAMED_SEAT = {{10, 11}, {14, 8}, {22, 11}, {18, 14}};
    private static final int[] NAMED_LOOK = {6, 7, 1, 3};
    private static final int JADE_X = 22, JADE_Y = 14;
    private static final int TEACHER_LOOK = 2;

    // unnamed students fill the other desks
    private final int[] genX = new int[10], genY = new int[10], genLook = new int[10];

    public StageActors() {
        int n = 0;
        for (int r = 0; r < School.DESK_Y.length; r++) {
            for (int c = 0; c < School.DESK_X.length; c++) {
                int x = School.DESK_X[c], y = School.DESK_Y[r];
                if (isNamedSeat(x, y)) continue;
                if (n < genX.length) {
                    genX[n] = x;
                    genY[n] = y;
                    genLook[n] = NpcSprites.BASE_LOOKS + (n * 5 + 3) % NpcArt.COUNT;
                    n++;
                }
            }
        }
    }

    private static boolean isNamedSeat(int x, int y) {
        if (x == JADE_X && y == JADE_Y) return true;
        for (int i = 0; i < NAMED_SEAT.length; i++)
            if (NAMED_SEAT[i][0] == x && NAMED_SEAT[i][1] == y) return true;
        return false;
    }

    private static int lookOf(String key) {
        if (key.equals(TEACHER)) return TEACHER_LOOK;
        if (key.equals(JADE)) return -1;
        for (int i = 0; i < NAMED.length; i++) if (NAMED[i].equals(key)) return NAMED_LOOK[i];
        return -1;
    }

    /** Feet position in world pixels for a named person, or null if they are not in this room. */
    public int[] pos(String key, StoryRunner r) {
        if (key.equals(TEACHER)) {
            boolean seated = r.seated(TEACHER, false);
            return tile(School.TEACHER_X, seated ? School.TEACHER_Y - 1 : School.TEACHER_Y);
        }
        if (key.equals(JADE)) return tile(JADE_X, JADE_Y - 1);
        if (key.equals(PRIYA) && r.entered.contains(PRIYA)) return tile(School.DOOR_X, School.DOOR_Y - 2);
        for (int i = 0; i < NAMED.length; i++) {
            if (NAMED[i].equals(key)) return tile(NAMED_SEAT[i][0], NAMED_SEAT[i][1] - 1);
        }
        return null;
    }

    private static int[] tile(int tx, int ty) {
        return new int[] {tx * World.TS + 8, ty * World.TS + 12};
    }

    public void draw(Graphics g, int camX, int camY, StoryRunner r) {
        // teacher
        drawPerson(g, TEACHER, TEACHER_LOOK, pos(TEACHER, r), Sprites.DOWN, r.seated(TEACHER, false), r, camX, camY);
        // Priya: standing by the door once she enters, otherwise at her desk
        if (r.visible(PRIYA)) {
            boolean atDoor = r.entered.contains(PRIYA);
            drawPerson(g, PRIYA, NAMED_LOOK[1], pos(PRIYA, r), atDoor ? Sprites.DOWN : Sprites.UP,
                    !atDoor && r.seated(PRIYA, true), r, camX, camY);
        }
        // the other named students
        int[] who = {0, 2, 3};
        for (int i = 0; i < who.length; i++) {
            String key = NAMED[who[i]];
            if (!r.visible(key)) continue;
            drawPerson(g, key, NAMED_LOOK[who[i]], pos(key, r), Sprites.UP, r.seated(key, true), r, camX, camY);
        }
        // Jade, who is always seated unless told to stand
        drawPerson(g, JADE, -1, pos(JADE, r), Sprites.UP, r.seated(JADE, true), r, camX, camY);
        // unnamed students, hidden once everyone has left
        if (!r.leftAll) {
            for (int i = 0; i < genX.length; i++) {
                int[] p = tile(genX[i], genY[i] - 1);
                drawSprite(g, genLook[i], Sprites.UP, p, true, "", camX, camY);
            }
        }
    }

    private void drawPerson(Graphics g, String key, int look, int[] p, int dir, boolean seated,
                            StoryRunner r, int camX, int camY) {
        if (p == null || !r.visible(key)) return;
        String gesture = r.gestureOf(key);
        if (look < 0) {
            // Jade uses the player's own sprite
            drawPlayerSprite(g, p, dir, seated, gesture, camX, camY);
            return;
        }
        drawSprite(g, look, dir, p, seated, gesture, camX, camY);
    }

    private void drawSprite(Graphics g, int look, int dir, int[] p, boolean seated, String gesture,
                            int camX, int camY) {
        Image im = NpcSprites.looks[look][dir][0];
        int x = p[0] - NpcSprites.W / 2 - camX;
        int y = p[1] - (NpcSprites.H - 2) - camY;
        if ("nod".equals(gesture)) y -= 1;
        if (seated) g.drawRegion(im, 0, 0, NpcSprites.W, SEAT_H, 0, x, y, Graphics.TOP | Graphics.LEFT);
        else g.drawImage(im, x, y, Graphics.TOP | Graphics.LEFT);
        overlay(g, x, y, seated, gesture);
    }

    private void drawPlayerSprite(Graphics g, int[] p, int dir, boolean seated, String gesture,
                                  int camX, int camY) {
        Image im = Sprites.killer[dir][0];
        int x = p[0] - Sprites.W / 2 - camX;
        int y = p[1] - (Sprites.H - 2) - camY;
        if ("nod".equals(gesture)) y -= 1;
        if (seated) g.drawRegion(im, 0, 0, Sprites.W, SEAT_H, 0, x, y, Graphics.TOP | Graphics.LEFT);
        else g.drawImage(im, x, y, Graphics.TOP | Graphics.LEFT);
        overlay(g, x, y, seated, gesture);
    }

    /** A raised hand or a pointing arm, drawn on top of the figure. */
    private static void overlay(Graphics g, int x, int y, boolean seated, String gesture) {
        if ("raise_hand".equals(gesture)) {
            g.setColor(SKIN);
            g.fillRect(x + NpcSprites.W - 5, y - 9, 3, 11);
        } else if ("point".equals(gesture)) {
            g.setColor(SKIN);
            g.fillRect(x + NpcSprites.W - 2, y + 12, 9, 3);
        }
    }
}
