import java.util.Hashtable;
import javax.microedition.lcdui.Image;

/**
 * Procedural pixel-art portraits for the dialogue box: one face per character, with expressions.
 * A portrait is drawn at 36 x 36 and scaled up 2x to 72 x 72. Pictures are cached.
 */
public final class Portrait {
    public static final int SIZE = 72;
    private static final int S = 36;
    private static final Hashtable cache = new Hashtable();

    public static Image get(String who, String expr) {
        String k = who + "|" + expr;
        Image im = (Image) cache.get(k);
        if (im == null) {
            im = build(who, expr);
            cache.put(k, im);
        }
        return im;
    }

    // character appearance: skin, hair, hair style (0 short, 1 spiky, 2 long, 3 buzz),
    // shirt, tie (0 for none), background, suit flag, glasses flag
    private static final int[][] LOOK = {
        // jade (player)
        {0x8A5232, 0x141414, 0, 0xF4F4F4, 0x1E2A4A, 0x2A3F78, 0, 0},
        // mr davies
        {0x7A4A2C, 0x111111, 0, 0xF0F0F0, 0xB02020, 0x3A4C7E, 1, 1},
        // maya
        {0x9A6A44, 0x1A1010, 2, 0xF4F4F4, 0, 0x3E4A7A, 0, 0},
        // priya
        {0xC8906A, 0x1A1210, 2, 0x9A4A6A, 0, 0x3A4E6E, 0, 0},
        // tom
        {0xB07850, 0x6A4020, 1, 0x8A9AAA, 0, 0x3A4A6A, 0, 0},
        // jamie
        {0x6A4028, 0x0E0E0E, 3, 0xF4F4F4, 0x1E2A4A, 0x2A3F78, 0, 0},
    };
    private static final String[] NAMES = {"jade", "mr_davies", "maya", "priya", "tom", "jamie"};

    private static int[] lookOf(String who) {
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(who)) return LOOK[i];
        return new int[] {0xA07050, 0x222222, 0, 0xF4F4F4, 0x333333, 0x3A4C7E, 0, 0};
    }

    private static void put(int[] p, int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < S && y < S) p[y * S + x] = 0xFF000000 | (c & 0xFFFFFF);
    }

    private static void rect(int[] p, int x, int y, int w, int h, int c) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) put(p, x + i, y + j, c);
    }

    private static Image build(String who, String expr) {
        int[] L = lookOf(who);
        int skin = L[0], hair = L[1], style = L[2], shirt = L[3], tie = L[4], bg = L[5];
        boolean suit = L[6] == 1, glasses = L[7] == 1;
        int[] p = new int[S * S];
        rect(p, 0, 0, S, S, bg);

        // shoulders and shirt
        int shirtC = suit ? 0x2E3848 : shirt;
        for (int y = 26; y < S; y++) {
            int half = 13 + (y - 26) / 2;
            for (int x = 18 - half; x <= 18 + half; x++) put(p, x, y, shirtC);
        }
        if (suit) {
            for (int y = 26; y < 31; y++) { put(p, 16, y, shirt); put(p, 17, y, shirt); put(p, 18, y, shirt); put(p, 19, y, shirt); put(p, 20, y, shirt); }
        } else {
            for (int y = 26; y < 29; y++) { put(p, 16, y, shirt); put(p, 20, y, shirt); }
        }
        if (tie != 0) {
            rect(p, 17, 28, 2, 6, tie);
            put(p, 17, 34, tie); put(p, 18, 34, tie);
        }

        // neck
        rect(p, 15, 23, 6, 4, shadow(skin));

        // head: ellipse centred on (18, 15)
        for (int y = 5; y <= 25; y++) {
            for (int x = 9; x <= 27; x++) {
                int dx = x - 18, dy = y - 15;
                if (dx * dx * 100 + dy * dy * 64 <= 6400) put(p, x, y, skin);
            }
        }
        // ears
        put(p, 9, 14, shadow(skin)); put(p, 9, 15, shadow(skin)); put(p, 27, 14, shadow(skin)); put(p, 27, 15, shadow(skin));

        // hair
        if (style == 3) {
            for (int y = 6; y <= 9; y++) for (int x = 10; x <= 26; x++) {
                int dx = x - 18, dy = y - 9;
                if (dx * dx * 4 + dy * dy * 16 <= 8 * 8 * 4) put(p, x, y, hair);
            }
        } else {
            for (int y = 3; y <= 12; y++) for (int x = 8; x <= 28; x++) {
                int dx = x - 18, dy = y - 11;
                if (dx * dx * 16 + dy * dy * 25 <= 1600 && (y <= 11 || Math.abs(dx) >= 7)) put(p, x, y, hair);
            }
            if (style == 1) { put(p, 14, 2, hair); put(p, 18, 1, hair); put(p, 22, 2, hair); }
        }
        if (style == 2) {
            rect(p, 8, 11, 3, 14, hair);
            rect(p, 25, 11, 3, 14, hair);
        }

        // glasses
        if (glasses) {
            for (int x = 12; x <= 16; x++) { put(p, x, 14, 0x111111); put(p, x, 17, 0x111111); }
            put(p, 12, 15, 0x111111); put(p, 16, 15, 0x111111); put(p, 12, 16, 0x111111); put(p, 16, 16, 0x111111);
            for (int x = 20; x <= 24; x++) { put(p, x, 14, 0x111111); put(p, x, 17, 0x111111); }
            put(p, 20, 15, 0x111111); put(p, 24, 15, 0x111111); put(p, 20, 16, 0x111111); put(p, 24, 16, 0x111111);
            put(p, 17, 15, 0x111111); put(p, 18, 15, 0x111111); put(p, 19, 15, 0x111111);
        }

        face(p, expr, skin);
        return scale2(p);
    }

    private static void face(int[] p, String expr, int skin) {
        int ink = 0x1A1210, white = 0xFFFFFF, mouthC = 0x6A2A22;
        if (expr.equals("happy")) {
            put(p, 13, 15, ink); put(p, 14, 14, ink); put(p, 15, 15, ink);
            put(p, 21, 15, ink); put(p, 22, 14, ink); put(p, 23, 15, ink);
            put(p, 15, 20, mouthC); put(p, 16, 21, mouthC); rect(p, 17, 21, 3, 1, mouthC); put(p, 20, 21, mouthC); put(p, 21, 20, mouthC);
        } else if (expr.equals("angry")) {
            put(p, 12, 12, ink); put(p, 13, 13, ink); put(p, 14, 13, ink); put(p, 15, 14, ink);
            put(p, 24, 12, ink); put(p, 23, 13, ink); put(p, 22, 13, ink); put(p, 21, 14, ink);
            rect(p, 14, 15, 2, 1, ink); rect(p, 21, 15, 2, 1, ink);
            rect(p, 15, 22, 6, 1, mouthC); put(p, 15, 23, mouthC); put(p, 20, 23, mouthC);
        } else if (expr.equals("sad") || expr.equals("worried")) {
            put(p, 12, 13, ink); put(p, 13, 12, ink); put(p, 14, 12, ink);
            put(p, 24, 13, ink); put(p, 23, 12, ink); put(p, 22, 12, ink);
            rect(p, 14, 15, 2, 2, ink); rect(p, 21, 15, 2, 2, ink);
            put(p, 15, 22, mouthC); rect(p, 16, 21, 4, 1, mouthC); put(p, 20, 22, mouthC);
            if (expr.equals("worried")) { put(p, 16, 22, mouthC); put(p, 19, 22, mouthC); }
        } else if (expr.equals("surprised")) {
            rect(p, 13, 13, 3, 3, white); rect(p, 14, 14, 1, 1, ink);
            rect(p, 21, 13, 3, 3, white); rect(p, 22, 14, 1, 1, ink);
            rect(p, 12, 11, 2, 1, ink); rect(p, 22, 11, 2, 1, ink);
            rect(p, 17, 21, 3, 3, mouthC); rect(p, 18, 22, 1, 1, skin);
        } else if (expr.equals("smirk")) {
            put(p, 13, 11, ink); put(p, 14, 11, ink);
            rect(p, 14, 15, 2, 2, ink); rect(p, 21, 15, 2, 1, ink);
            rect(p, 15, 21, 5, 1, mouthC); put(p, 20, 20, mouthC); put(p, 21, 19, mouthC);
        } else if (expr.equals("bored")) {
            rect(p, 13, 13, 2, 1, ink); rect(p, 21, 13, 2, 1, ink);
            rect(p, 14, 15, 2, 1, ink); rect(p, 21, 15, 2, 1, ink);
            rect(p, 16, 21, 4, 1, mouthC);
        } else {
            // neutral
            rect(p, 14, 14, 2, 2, ink); rect(p, 21, 14, 2, 2, ink);
            put(p, 14, 14, white); put(p, 21, 14, white);
            rect(p, 16, 21, 4, 1, mouthC);
        }
    }

    private static int shadow(int c) {
        int r = ((c >> 16) & 255) * 85 / 100, g = ((c >> 8) & 255) * 85 / 100, b = (c & 255) * 85 / 100;
        return (r << 16) | (g << 8) | b;
    }

    private static Image scale2(int[] p) {
        int[] out = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++)
            for (int x = 0; x < SIZE; x++)
                out[y * SIZE + x] = p[(y / 2) * S + (x / 2)];
        return Image.createRGBImage(out, SIZE, SIZE, true);
    }
}
