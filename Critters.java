import javax.microedition.lcdui.Graphics;

/** Harmless wildlife for the Green Quarter: butterflies over the parks, and cats and dogs on the
 *  pavements. They wander on their own and never react to Killer. */
public class Critters {
    private static final int BUTTERFLY = 0, CAT = 1, DOG = 2;
    private static final int COUNT = 36;
    private static final int[] DX8 = {1, 1, 0, -1, -1, -1, 0, 1};
    private static final int[] DY8 = {0, 1, 1, 1, 0, -1, -1, -1};

    private final World world;
    private final int[] kind = new int[COUNT];
    private final int[] x = new int[COUNT];
    private final int[] y = new int[COUNT];
    private final int[] dx = new int[COUNT];
    private final int[] dy = new int[COUNT];
    private final int[] timer = new int[COUNT];
    private final int[] color = new int[COUNT];
    private int tick = 0;

    public Critters(World w) {
        world = w;
        for (int i = 0; i < COUNT; i++) {
            kind[i] = (i < COUNT / 2) ? BUTTERFLY : ((i % 2 == 0) ? CAT : DOG);
            color[i] = pickColor(kind[i], i);
            placeAt(i);
            pickDir(i);
        }
    }

    private static int pickColor(int k, int i) {
        if (k == BUTTERFLY) {
            int[] c = {0xF2C230, 0xE8703A, 0xB58AE0, 0xF4F0E0};
            return c[i % 4];
        }
        if (k == CAT) {
            int[] c = {0x8A8A8A, 0x5A3A22, 0xD8C8A8};
            return c[i % 3];
        }
        int[] c = {0xB07A3A, 0x3A2A1A, 0xE8E0D0};
        return c[i % 3];
    }

    private void placeAt(int i) {
        for (int t = 0; t < 80; t++) {
            int tx = NpcManager.rnd(world.mw), ty = NpcManager.rnd(world.mh);
            if (ok(i, tx, ty)) {
                x[i] = tx * World.TS + World.HALF;
                y[i] = ty * World.TS + World.HALF;
                return;
            }
        }
        x[i] = -1;   // no free spot found: this critter stays hidden
    }

    private boolean ok(int i, int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= world.mw || ty >= world.mh) return false;
        if (world.solidAt(tx * World.TS + World.HALF, ty * World.TS + World.HALF)) return false;
        if (kind[i] != BUTTERFLY && isRoad(world.tileAt(tx, ty))) return false;
        return true;
    }

    private static boolean isRoad(int t) {
        return t == World.ROAD || t == World.ROAD_VY || t == World.ROAD_HY
                || t == World.ROAD_VW || t == World.ROAD_HW
                || t == World.ZEBRA_V || t == World.ZEBRA_H;
    }

    private void pickDir(int i) {
        int r = NpcManager.rnd(8);
        dx[i] = DX8[r];
        dy[i] = DY8[r];
        timer[i] = 30 + NpcManager.rnd(120);
    }

    public void update() {
        tick++;
        for (int i = 0; i < COUNT; i++) {
            if (x[i] < 0) continue;
            if (--timer[i] <= 0) pickDir(i);
            if (kind[i] != BUTTERFLY && (tick & 1) != 0) continue;   // animals walk slower
            int nx = x[i] + dx[i], ny = y[i] + dy[i];
            if (nx < 0 || ny < 0) { dx[i] = -dx[i]; dy[i] = -dy[i]; continue; }
            if (ok(i, nx / World.TS, ny / World.TS)) {
                x[i] = nx;
                y[i] = ny;
            } else {
                dx[i] = -dx[i];
                dy[i] = -dy[i];
                timer[i] = 10 + NpcManager.rnd(30);
            }
        }
    }

    public void draw(Graphics g, int camX, int camY) {
        int sw = g.getClipWidth(), sh = g.getClipHeight();
        for (int i = 0; i < COUNT; i++) {
            if (x[i] < 0) continue;
            int sx = x[i] - camX, sy = y[i] - camY;
            if (sx < -16 || sy < -16 || sx > sw + 16 || sy > sh + 16) continue;
            if (kind[i] == BUTTERFLY) drawButterfly(g, i, sx, sy);
            else drawAnimal(g, i, sx, sy, kind[i] == DOG);
        }
    }

    private void drawButterfly(Graphics g, int i, int sx, int sy) {
        int wing = ((tick / 3 + i) % 2 == 0) ? 4 : 2;   // wings open and close
        g.setColor(color[i]);
        g.fillArc(sx - wing - 1, sy - 3, wing + 1, 4, 0, 360);
        g.fillArc(sx + 1, sy - 3, wing + 1, 4, 0, 360);
        g.setColor(0x222222);
        g.fillRect(sx, sy - 2, 1, 4);
    }

    private void drawAnimal(Graphics g, int i, int sx, int sy, boolean dog) {
        int bw = dog ? 10 : 8, bh = 4;
        int face = (dx[i] < 0) ? -1 : 1;
        int legA = ((tick / 4 + i) % 2 == 0) ? 0 : 1;
        g.setColor(color[i]);
        g.fillRect(sx - bw / 2, sy - bh, bw, bh);                          // body
        int hx = (face > 0) ? sx + bw / 2 - 2 : sx - bw / 2 - 2;
        g.fillRect(hx, sy - bh - 3, 4, 4);                                  // head
        g.fillRect(sx - bw / 2 + 1, sy, 1, 2 + legA);                       // legs
        g.fillRect(sx + bw / 2 - 2, sy, 1, 2 + (1 - legA));
        g.drawLine(sx - face * bw / 2, sy - bh, sx - face * (bw / 2 + 3), sy - bh - 3);   // tail
    }
}
