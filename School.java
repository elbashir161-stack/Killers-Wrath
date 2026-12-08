/**
 * Room 14 at Ashgrove High: the classroom map used by story mode.
 * Tile ids below 72 are walkable; ids from 73 up are solid (see World.solidT).
 */
public final class School {
    public static final int W = 30, H = 22;
    public static final short FLOOR = 69, DOOR = 70, CARPET = 71;
    public static final short WALL = 73, DESK = 74, BOARD = 75, WINDOW = 76, TDESK = 77, BOOKSHELF = 78, BIN = 79;

    /** Desks are two tiles wide. A student sits on the tile above their desk. */
    public static final int[] DESK_X = {6, 10, 14, 18, 22};
    public static final int[] DESK_Y = {8, 11, 14};
    public static final int TEACHER_X = 15, TEACHER_Y = 5;
    public static final int DOOR_X = 15, DOOR_Y = 21;

    public static void generate(short[] map, int mw, int mh) {
        for (int y = 0; y < mh; y++) {
            for (int x = 0; x < mw; x++) {
                boolean edge = (x == 0 || y == 0 || x == mw - 1 || y == mh - 1);
                map[y * mw + x] = edge ? WALL : FLOOR;
            }
        }
        // windows along the left and right walls, and the top wall
        for (int y = 5; y <= 12; y++) {
            map[y * mw + 0] = WINDOW;
            map[y * mw + (mw - 1)] = WINDOW;
        }
        for (int x = 4; x <= 7; x++) map[0 * mw + x] = WINDOW;
        for (int x = 22; x <= 25; x++) map[0 * mw + x] = WINDOW;
        // the board across the top
        for (int x = 10; x <= 19; x++) map[1 * mw + x] = BOARD;
        // rug in front of the board
        for (int y = 4; y <= 7; y++)
            for (int x = 11; x <= 19; x++) map[y * mw + x] = CARPET;
        // teacher's desk
        for (int x = 14; x <= 16; x++) map[3 * mw + x] = TDESK;
        // student desks, two tiles wide
        for (int r = 0; r < DESK_Y.length; r++) {
            for (int c = 0; c < DESK_X.length; c++) {
                int x = DESK_X[c], y = DESK_Y[r];
                map[y * mw + x] = DESK;
                map[y * mw + x + 1] = DESK;
            }
        }
        // bins by the back corners, bookshelf on the right
        map[19 * mw + 2] = BIN;
        map[19 * mw + (mw - 3)] = BIN;
        for (int y = 14; y <= 16; y++) map[y * mw + (mw - 2)] = BOOKSHELF;
        // the door in the bottom wall
        map[DOOR_Y * mw + DOOR_X] = DOOR;
    }
}
