import javax.microedition.lcdui.Image;

/** Pixel art for the classroom, drawn by code: wood floor, tables, chairs, walls, windows, board, etc. */
public final class SchoolArt {
    private static final int T = 16;
    private static int[] px;

    private static void put(int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < T && y < T) px[y * T + x] = 0xFF000000 | (c & 0xFFFFFF);
    }

    private static void rect(int x, int y, int w, int h, int c) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) put(x + i, y + j, c);
    }

    private static void frame(int x, int y, int w, int h, int c) {
        for (int i = 0; i < w; i++) { put(x + i, y, c); put(x + i, y + h - 1, c); }
        for (int j = 0; j < h; j++) { put(x, y + j, c); put(x + w - 1, y + j, c); }
    }

    private static int shade(int c, int pct) {
        return SpriteKit.adj(c, pct) & 0xFFFFFF;
    }

    private static int hash(int a, int b) {
        int h = a * 73856093 ^ b * 19349663;
        return (h ^ (h >>> 13)) & 0x7FFFFFFF;
    }

    /** Builds the picture for one classroom tile id. */
    public static Image make(int id) {
        px = new int[T * T];
        switch (id) {
            case School.FLOOR: floor(0); break;
            case School.CHAIR: floor(0); chair(); break;
            case School.CARPET: carpet(); break;
            case School.WALL: wall(); break;
            case School.WINDOW: window(); break;
            case School.BOARD: board(); break;
            case School.DESK_L: desk(true); break;
            case School.DESK_R: desk(false); break;
            case School.TDESK: teacherDesk(); break;
            case School.BOOKSHELF: bookshelf(); break;
            case School.BIN: bin(); break;
            case School.DOOR: door(); break;
            default: floor(0);
        }
        return Image.createRGBImage(px, T, T, true);
    }

    private static void floor(int seed) {
        int base = 0xA47A4C;
        for (int y = 0; y < T; y++) {
            int plank = y / 5;
            int seamRow = (y % 5 == 4) ? 1 : 0;
            int offset = plank * 5;
            for (int x = 0; x < T; x++) {
                int tint = (hash(plank, seed + 3) % 13) - 6;
                int c = shade(base, 100 + tint * 2);
                if (seamRow == 1) c = shade(base, 66);
                else if ((x + offset) % 8 == 0) c = shade(base, 72);
                else if ((x * 7 + y * 3 + plank * 5) % 11 == 0) c = shade(c, 92);
                put(x, y, c);
            }
        }
    }

    private static void chair() {
        rect(3, 3, 10, 9, 0x6A5440);            // seat
        frame(3, 3, 10, 9, 0x3E2E22);
        rect(4, 12, 8, 3, 0x4A3828);            // backrest, nearest the viewer
        frame(4, 12, 8, 3, 0x2E2218);
        put(3, 14, 0x2E2218); put(12, 14, 0x2E2218);   // legs
    }

    private static void carpet() {
        int base = 0x4A5C7C;
        for (int y = 0; y < T; y++)
            for (int x = 0; x < T; x++) {
                int c = base;
                if ((x + y) % 8 == 0) c = shade(base, 118);
                put(x, y, c);
            }
        frame(0, 0, T, T, 0x33405A);
    }

    private static void wall() {
        int base = 0xDCD3BE;
        for (int y = 0; y < T; y++)
            for (int x = 0; x < T; x++) {
                int c = base;
                if (y < 2) c = shade(base, 110);
                else if (y >= T - 2) c = shade(base, 80);
                if (x % 8 == 0) c = shade(c, 94);
                put(x, y, c);
            }
    }

    private static void window() {
        rect(0, 0, T, T, 0x6B5238);             // wooden frame
        rect(2, 2, T - 4, T - 4, 0x9CC8E8);     // glass
        for (int i = 0; i < 4; i++) put(3 + i, 3 + i, 0xDDF0FF);   // light on the glass
        rect(7, 2, 2, T - 4, 0x6B5238);         // centre mullion
        rect(2, 7, T - 4, 2, 0x6B5238);        // cross bar
    }

    private static void board() {
        rect(0, 0, T, T, 0x8A6A44);             // wooden frame
        rect(2, 2, T - 4, T - 4, 0x2F4F3F);     // chalkboard
        frame(2, 2, T - 4, T - 4, 0x23372C);
        int[][] chalk = {{4, 5}, {5, 5}, {6, 5}, {10, 9}, {11, 9}, {9, 10}};
        for (int i = 0; i < chalk.length; i++) put(chalk[i][0], chalk[i][1], 0xE8E8E0);
    }

    /** One half of a two-tile table, seen from above. */
    private static void desk(boolean left) {
        int top = 0xA27248;
        rect(0, 0, T, T, top);
        for (int y = 0; y < T; y += 4) rect(0, y, T, 1, shade(top, 90));   // wood grain
        rect(0, T - 3, T, 3, shade(top, 62));                              // front edge
        rect(0, 0, T, 1, shade(top, 120));                                 // back edge highlight
        if (left) {
            rect(2, 4, 8, 9, 0x9C3A3A);         // a book
            rect(2, 4, 1, 9, shade(0x9C3A3A, 70));
            rect(9, 5, 1, 7, 0xEEE8D8);        // pages
        } else {
            rect(6, 7, 8, 3, 0x3A6AA8);         // pencil case
            rect(6, 9, 8, 1, shade(0x3A6AA8, 70));
            rect(12, 2, 3, 3, 0xF0F0F0);        // mug
            put(15, 3, 0xF0F0F0);
        }
    }

    private static void teacherDesk() {
        int top = 0x6A4628;
        rect(0, 0, T, T, top);
        for (int y = 0; y < T; y += 4) rect(0, y, T, 1, shade(top, 90));
        rect(0, T - 3, T, 3, shade(top, 62));
        rect(4, 4, 8, 5, 0x3A3A44);            // laptop
        rect(5, 5, 6, 3, 0x6FB0D8);
        rect(11, 10, 3, 3, 0xB03A3A);          // pen pot
    }

    private static void bookshelf() {
        rect(0, 0, T, T, 0x5A3A22);
        int[] spines = {0x9C3A3A, 0x3A6AA8, 0xD8C040, 0x3A8A4A, 0xEEE8D8, 0x7A5A8A};
        for (int row = 0; row < 3; row++) {
            int y0 = 1 + row * 5;
            for (int x = 1; x < T - 1; ) {
                int w = 1 + (hash(x, row) % 2);
                int c = spines[hash(x + row, 7) % spines.length];
                rect(x, y0, w, 4, c);
                x += w + 1;
            }
            rect(0, y0 + 4, T, 1, 0x3A2412);
        }
    }

    private static void bin() {
        rect(3, 3, 10, 11, 0x5A6A5A);
        rect(3, 3, 10, 2, shade(0x5A6A5A, 130));       // rim
        for (int y = 6; y < 14; y += 3) rect(4, y, 8, 1, shade(0x5A6A5A, 80));
    }

    private static void door() {
        rect(0, 0, T, T, 0x7A5230);
        frame(2, 2, T - 4, T - 2, 0x5A3A22);
        frame(4, 5, T - 8, 6, 0x5A3A22);
        put(12, 9, 0xD8C040); put(12, 10, 0xD8C040);       // handle
    }
}
