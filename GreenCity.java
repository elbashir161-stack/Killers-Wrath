import java.util.Random;

/** Builds the Green Quarter: same size and street arteries as the town, so the gates line up,
 *  but the blocks are parks, ponds, meadows and tree-lined lots instead of buildings.
 *  Writes tile ids straight into World.map (index = y * mw + x). */
public final class GreenCity {

    static final short GRASS = 0, SIDEWALK = 2, ROAD = 3, ROAD_VY = 4, ROAD_HY = 5, ROAD_VW = 6, ROAD_HW = 7,
            PLAZA = 12, WATER = 13, TREE = 18, LAMP = 28, GRASS2 = 35, GRASS3 = 36, SIDEWALK2 = 37,
            FGRASS = 40, FGRASS2 = 41, FGRASS3 = 42, BUSH = 44, FLOWER_W = 53, FLOWER_P = 54,
            FLOWER_R = 55, FLOWER_Y = 56, MUSHROOM = 57, FERN = 58, LILY = 60, FOAM = 64;

    // Same arteries as World.VX/VW and World.HY/HW.
    static final int[] VX = {19, 165, 287, 387, 471, 570, 628};
    static final int[] VW = {8, 9, 8, 12, 8, 8, 8};
    static final int[] HY = {27, 93, 165, 237, 310};
    static final int[] HW = {8, 12, 9, 9, 16};

    static final int SIDE = 2;    // sidewalk width in tiles
    static final int CELL = 48;   // park / pond / lot cell size in tiles

    public static void generate(short[] map, int mw, int mh, long seed) {
        Random rnd = new Random(seed);

        boolean[] roadX = new boolean[mw];
        int[] distX = new int[mw];
        for (int x = 0; x < mw; x++) {
            boolean in = false;
            int best = 9999;
            for (int i = 0; i < VX.length; i++) {
                int lo = VX[i] - VW[i] / 2, hi = lo + VW[i] - 1;
                if (x >= lo && x <= hi) { in = true; best = 0; }
                else if (x < lo) best = Math.min(best, lo - x);
                else best = Math.min(best, x - hi);
            }
            roadX[x] = in;
            distX[x] = best;
        }

        boolean[] roadY = new boolean[mh];
        int[] distY = new int[mh];
        for (int y = 0; y < mh; y++) {
            boolean in = false;
            int best = 9999;
            for (int i = 0; i < HY.length; i++) {
                int lo = HY[i] - HW[i] / 2, hi = lo + HW[i] - 1;
                if (y >= lo && y <= hi) { in = true; best = 0; }
                else if (y < lo) best = Math.min(best, lo - y);
                else best = Math.min(best, y - hi);
            }
            roadY[y] = in;
            distY[y] = best;
        }

        int cw = mw / CELL + 1, ch = mh / CELL + 1;
        int[] kind = new int[cw * ch];
        for (int i = 0; i < kind.length; i++) kind[i] = rnd.nextInt(10);

        for (int y = 0; y < mh; y++) {
            for (int x = 0; x < mw; x++) {
                int i = y * mw + x;
                if (roadX[x] || roadY[y]) {
                    map[i] = roadTile(x, y);
                } else if (distX[x] <= SIDE || distY[y] <= SIDE) {
                    map[i] = (rnd.nextInt(3) == 0) ? SIDEWALK2 : SIDEWALK;
                } else if ((distX[x] == SIDE + 1 || distY[y] == SIDE + 1) && ((x + y) & 3) == 0) {
                    map[i] = TREE;   // tree-lined street edge
                } else {
                    map[i] = interior(kind[(y / CELL) * cw + x / CELL], x, y, rnd);
                }
            }
        }
    }

    static short roadTile(int x, int y) {
        boolean v = roadCol(x), h = roadRow(y);
        if (v && h) return ROAD;
        if (v) return centreCol(x) ? ROAD_VY : ROAD_VW;
        return centreRow(y) ? ROAD_HY : ROAD_HW;
    }

    static boolean roadCol(int x) {
        for (int i = 0; i < VX.length; i++) {
            int lo = VX[i] - VW[i] / 2;
            if (x >= lo && x < lo + VW[i]) return true;
        }
        return false;
    }

    static boolean roadRow(int y) {
        for (int i = 0; i < HY.length; i++) {
            int lo = HY[i] - HW[i] / 2;
            if (y >= lo && y < lo + HW[i]) return true;
        }
        return false;
    }

    static boolean centreCol(int x) {
        for (int i = 0; i < VX.length; i++) if (VX[i] == x) return true;
        return false;
    }

    static boolean centreRow(int y) {
        for (int i = 0; i < HY.length; i++) if (HY[i] == y) return true;
        return false;
    }

    static short interior(int k, int x, int y, Random rnd) {
        int r = rnd.nextInt(24);
        if (k <= 3) {                                   // park
            if (r == 0) return TREE;
            if (r == 1) return FLOWER_W;
            if (r == 2) return FLOWER_P;
            if (r == 3) return FLOWER_R;
            if (r == 4) return FLOWER_Y;
            if (r == 5) return BUSH;
            if (r == 6) return MUSHROOM;
            if (r == 7) return FERN;
            return ((r & 1) == 0) ? FGRASS : FGRASS2;
        }
        if (k == 4) {                                   // pond with lily pads
            int cx = (x / CELL) * CELL + CELL / 2, cy = (y / CELL) * CELL + CELL / 2;
            int dx = x - cx, dy = y - cy, d = dx * dx + dy * dy;
            if (d <= 25) return WATER;
            if (d <= 49) return ((r & 1) == 0) ? LILY : FOAM;
            return GRASS2;
        }
        if (k <= 7) {                                   // tree-lined lot
            if (r <= 1) return TREE;
            if (r == 2) return BUSH;
            return ((r & 1) == 0) ? GRASS2 : GRASS3;
        }
        if (k == 8) {                                   // meadow of flowers
            if (r < 3) return FLOWER_Y;
            if (r < 6) return FLOWER_P;
            if (r < 9) return FLOWER_R;
            return FGRASS3;
        }
        return (r == 0) ? LAMP : PLAZA;                 // small plaza with a lamp
    }
}
