import java.util.Hashtable;
import javax.microedition.lcdui.Image;

/**
 * Dialogue portraits, drawn at full size (72 x 72) with curves, soft shading from the upper left,
 * and fine details: eyes with irises and highlights, brows, a nose, lips, hair strands and ears.
 * Expressions change the eyes, brows and mouth. Pictures are cached.
 */
public final class Portrait {
    public static final int SIZE = 72;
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

    // skin, hair, hair style (0 short, 1 spiky, 2 long, 3 buzz), shirt, tie (0 none), background top,
    // background bottom, suit flag, glasses flag
    private static final String[] NAMES = {"jade", "mr_davies", "maya", "priya", "tom", "jamie"};
    private static final int[][] LOOK = {
        // jade (player): the same dark tone as his sprite
        {0x9A6440, 0x161412, 0, 0xF2F2EE, 0x1E2A4A, 0x2E4A88, 0x18285A, 0, 0},
        // mr davies: the in-game teacher (NPC look 2): grey hair, bald on top, olive shirt
        {0xC4916A, 0x9A9A98, 0, 0x4A5A4A, 0, 0x3E5088, 0x1C2C60, 0, 0},
        // maya (NPC look 6): long brown hair, grey top
        {0xD9A982, 0x5A3418, 2, 0x9AA0A6, 0, 0x44528A, 0x1E2A64, 0, 0},
        // priya (NPC look 7): long black hair, muted burgundy top
        {0xC4916A, 0x161616, 1, 0x6A3A3A, 0, 0x3E5278, 0x1E2C58, 0, 0},
        // tom (NPC look 1): brown spiky hair, brown top
        {0xA66E48, 0x5A3418, 1, 0x6B5A44, 0, 0x3E4E72, 0x1E2C56, 0, 0},
        // jamie (NPC look 3): dark hair, cream top
        {0x6E4630, 0x161616, 1, 0xD8D2C4, 0, 0x2E4A88, 0x18285A, 0, 0},
    };

    private static int[] lookOf(String who) {
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(who)) return LOOK[i];
        return new int[] {0xA8785A, 0x222222, 0, 0xF2F2EE, 0x333333, 0x3E5088, 0x1C2C60, 0, 0};
    }

    // ---- drawing helpers ----

    private static void put(int[] p, int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) p[y * SIZE + x] = 0xFF000000 | (c & 0xFFFFFF);
    }

    private static int mix(int a, int b, int t) {              // t in 0..256, 0 = a, 256 = b
        int r = (((a >> 16) & 255) * (256 - t) + ((b >> 16) & 255) * t) >> 8;
        int g = (((a >> 8) & 255) * (256 - t) + ((b >> 8) & 255) * t) >> 8;
        int bl = ((a & 255) * (256 - t) + (b & 255) * t) >> 8;
        return (r << 16) | (g << 8) | bl;
    }

    private static int light(int c, int amount) {              // amount: -100..100
        return amount >= 0 ? mix(c, 0xFFFFFF, amount * 2) : mix(c, 0x000000, -amount * 2);
    }

    /** Filled ellipse with edge shading: lit on the upper left, shadowed on the lower right. */
    private static void shadedEllipse(int[] p, float cx, float cy, float rx, float ry, int c, int shadeAmt) {
        for (int y = (int) (cy - ry) - 1; y <= cy + ry + 1; y++) {
            for (int x = (int) (cx - rx) - 1; x <= cx + rx + 1; x++) {
                float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry;
                float d = dx * dx + dy * dy;
                if (d > 1f) continue;
                float lit = (-dx * 0.35f - dy * 0.45f) * 40f;   // light from the upper left
                int amt = (int) (lit - shadeAmt * d * d);
                put(p, x, y, light(c, amt));
            }
        }
    }

    private static void ellipseRing(int[] p, float cx, float cy, float rx, float ry, int c) {
        for (int y = (int) (cy - ry) - 1; y <= cy + ry + 1; y++) {
            for (int x = (int) (cx - rx) - 1; x <= cx + rx + 1; x++) {
                float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry;
                float d = dx * dx + dy * dy;
                if (d <= 1f && d >= 0.62f) put(p, x, y, c);
            }
        }
    }

    private static void line(int[] p, int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int n = 0; n < 400; n++) {
            put(p, x0, y0, c);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    private static void thick(int[] p, int x0, int y0, int x1, int y1, int c) {
        line(p, x0, y0, x1, y1, c);
        line(p, x0, y0 + 1, x1, y1 + 1, c);
    }

    // ---- building a portrait ----

    private static Image build(String who, String expr) {
        int[] L = lookOf(who);
        int skin = L[0], hair = L[1], style = L[2], shirt = L[3], tie = L[4];
        int bgTop = L[5], bgBot = L[6];
        boolean suit = L[7] == 1, glasses = L[8] == 1;
        int[] p = new int[SIZE * SIZE];

        // background: soft vertical gradient
        for (int y = 0; y < SIZE; y++) {
            int c = mix(bgTop, bgBot, y * 256 / SIZE);
            for (int x = 0; x < SIZE; x++) p[y * SIZE + x] = 0xFF000000 | c;
        }

        // long hair falls behind the head and shoulders
        if (style == 2) shadedEllipse(p, 36, 44, 24, 30, hair, 30);

        // shoulders and shirt
        int shirtC = suit ? 0x2C3646 : shirt;
        shadedEllipse(p, 36, 92, 40, 36, shirtC, 35);
        if (suit) {
            // lapels: two narrow shapes either side of the shirt front
            for (int i = 0; i < 12; i++) {
                line(p, 30 - i / 2, 58 + i, 24, 66 + i, light(0x2C3646, -25));
                line(p, 42 + i / 2, 58 + i, 48, 66 + i, light(0x2C3646, -25));
            }
            for (int y = 60; y < 72; y++) for (int x = 31; x <= 41; x++) put(p, x, y, shirt);
        } else {
            // collar: a soft V in the shirt colour, with a shadowed inner edge
            for (int y = 56; y < 68; y++) {
                int half = (y - 56) / 2 + 3;
                for (int x = 36 - half; x <= 36 + half; x++) put(p, x, y, light(shirt, -18));
            }
            thick(p, 30, 56, 36, 66, light(shirt, -40));
            thick(p, 42, 56, 36, 66, light(shirt, -40));
        }

        // tie: a tapered shape with a highlight line
        if (tie != 0) {
            for (int y = 58; y < 74; y++) {
                int half = 2 + (y - 58) / 8;
                int knot = (y < 64) ? 1 : 0;
                for (int x = 36 - half + knot; x <= 36 + half - knot; x++) put(p, x, y, tie);
            }
            line(p, 35, 66, 35, 72, light(tie, 35));
        }

        // neck
        shadedEllipse(p, 36, 56, 9, 10, light(skin, -15), 40);

        // long hair in front of the neck, at the sides
        if (style == 2) {
            shadedEllipse(p, 16, 44, 4, 16, hair, 20);
            shadedEllipse(p, 56, 44, 4, 16, hair, 20);
        }

        // ears
        shadedEllipse(p, 18.5f, 37, 3f, 5f, skin, 35);
        shadedEllipse(p, 53.5f, 37, 3f, 5f, skin, 35);
        put(p, 19, 37, light(skin, -45)); put(p, 53, 37, light(skin, -45));

        // face: an oval with a narrower jaw, lit from the upper left
        for (int y = 12; y < 60; y++) {
            float jaw = (y > 44) ? (y - 44) * 0.35f : 0f;
            for (int x = 14; x < 58; x++) {
                float dx = (x + 0.5f - 36f) / (18f - jaw * 0.6f), dy = (y + 0.5f - 36f) / 24f;
                float d = dx * dx + dy * dy;
                if (d > 1f) continue;
                float lit = (-dx * 0.30f - dy * 0.35f) * 45f;
                put(p, x, y, light(skin, (int) (lit - d * d * 25f)));
            }
        }
        // cheek warmth, a soft shadow along the right edge
        shadedEllipse(p, 29, 46, 6, 4, light(skin, 0), 0);

        // hair on top of the head
        if (style == 0 || style == 2) {
            for (int y = 8; y < 32; y++) {
                for (int x = 12; x < 60; x++) {
                    float dx = (x + 0.5f - 36f) / 20f, dy = (y + 0.5f - 30f) / 19f;
                    float d = dx * dx + dy * dy;
                    if (d > 1f || (y > 26 && d < 0.7f && Math.abs(dx) < 0.6f)) continue;
                    // a sweep of fringe: the hair line dips in the middle
                    float hairline = 27f - 4f * (1f - Math.abs(dx)) * (1f - Math.abs(dx));
                    if (y > hairline && d < 0.9f) continue;
                    put(p, x, y, light(hair, (int) (-dx * 18f - 12f * (y - 8) / 24f)));
                }
            }
        } else if (style == 1) {
            // short with upward tufts
            for (int y = 10; y < 30; y++) for (int x = 14; x < 58; x++) {
                float dx = (x + 0.5f - 36f) / 19f, dy = (y + 0.5f - 28f) / 16f;
                if (dx * dx + dy * dy <= 1f && y < 26) put(p, x, y, light(hair, (int) (-dx * 15f - dy * 10f)));
            }
            for (int t = 0; t < 4; t++) {
                int tx = 22 + t * 9;
                line(p, tx, 12 + (t % 2), tx + 3, 4, hair);
                line(p, tx + 1, 12 + (t % 2), tx + 4, 5, hair);
            }
        } else {
            // buzz cut: a dark cap with a fine texture
            for (int y = 11; y < 26; y++) for (int x = 16; x < 56; x++) {
                float dx = (x + 0.5f - 36f) / 20f, dy = (y + 0.5f - 24f) / 14f;
                if (dx * dx + dy * dy <= 1f) put(p, x, y, light(hair, (int) (-dx * 15f - dy * 10f)));
            }
        }

        // glasses: thin frames around each eye
        if (glasses) {
            ellipseRing(p, 28, 35, 5.5f, 4f, 0x14141A);
            ellipseRing(p, 44, 35, 5.5f, 4f, 0x14141A);
            thick(p, 33, 34, 39, 34, 0x14141A);
        }

        face(p, expr, skin, hair);
        return Image.createRGBImage(p, SIZE, SIZE, true);
    }

    /** Brows, eyes, nose and mouth for one expression. */
    private static void face(int[] p, String expr, int skin, int hair) {
        int ink = 0x1C120E, sclera = 0xEFE8DC, iris = 0x4A2C1A, lip = 0x9A4A3E, lipDark = 0x6A2C26;
        boolean happy = expr.equals("happy"), angry = expr.equals("angry");
        boolean sad = expr.equals("sad") || expr.equals("worried");
        boolean surprised = expr.equals("surprised"), smirk = expr.equals("smirk");
        boolean bored = expr.equals("bored");

        // eyes
        int eyeH = surprised ? 6 : happy ? 2 : bored ? 3 : 4;
        int[] ex = {28, 44};
        for (int i = 0; i < 2; i++) {
            int cx = ex[i];
            int cy = 35;
            int half = (smirk && i == 1) ? 1 : (eyeH / 2);
            for (int y = cy - half - 1; y <= cy + half + 1; y++) {
                for (int x = cx - 4; x <= cx + 4; x++) {
                    float dx = (x + 0.5f - cx) / 4.2f, dy = (y + 0.5f - cy) / (half + 0.5f);
                    if (dx * dx + dy * dy <= 1f) put(p, x, y, sclera);
                }
            }
            int ir = surprised ? 2 : 2;
            for (int y = cy - ir; y <= cy + ir; y++)
                for (int x = cx - ir; x <= cx + ir; x++)
                    if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= ir * ir + 1) put(p, x, y, iris);
            put(p, cx, cy, ink);
            put(p, cx - 1, cy - 1, 0xFFFFFF);                  // highlight
            // upper lid line
            for (int x = cx - 4; x <= cx + 4; x++) put(p, x, cy - half - 1, ink);
            if (angry) {                                        // lid pushed down over the top of the eye
                for (int x = cx - 4; x <= cx + 4; x++) put(p, x, cy - half, skin);
            }
            if (bored) {                                        // heavy lids
                for (int x = cx - 4; x <= cx + 4; x++) { put(p, x, cy - half, skin); put(p, x, cy - half - 1, ink); }
            }
            if (happy) {                                        // cheeks push the lower lid up
                for (int x = cx - 4; x <= cx + 4; x++) put(p, x, cy + half, skin);
            }
        }

        // brows: thick curves that angle in for anger, rise for surprise and sadness
        int by = surprised ? 26 : 28;
        if (angry) {
            thick(p, 23, 27, 32, 30, hair);
            thick(p, 40, 30, 49, 27, hair);
        } else if (sad) {
            thick(p, 23, 29, 32, 27, hair);
            thick(p, 40, 27, 49, 29, hair);
        } else if (smirk) {
            thick(p, 23, by, 32, by - 1, hair);
            thick(p, 40, by - 3, 49, by - 2, hair);
        } else {
            thick(p, 23, by, 32, by - 1, hair);
            thick(p, 40, by - 1, 49, by, hair);
        }

        // nose: a shadow on the right side and two nostrils
        line(p, 38, 38, 38, 44, light(skin, -25));
        line(p, 37, 44, 39, 44, light(skin, -35));
        put(p, 35, 45, light(skin, -50)); put(p, 38, 45, light(skin, -50));

        // mouth
        int mx = 36, my = 50;
        if (surprised) {
            for (int y = my - 3; y <= my + 3; y++)
                for (int x = mx - 3; x <= mx + 3; x++) {
                    float dx = (x - mx) / 3.2f, dy = (y - my) / 3.8f;
                    float d = dx * dx + dy * dy;
                    if (d <= 1f) put(p, x, y, d > 0.45f ? lipDark : 0x2A1410);
                }
        } else if (happy) {
            for (int x = 29; x <= 43; x++) {
                int dy = (x - mx) * (x - mx) / 22;
                put(p, x, my - 1 + dy, lipDark);
                put(p, x, my + dy, lip);
            }
            put(p, 30, my - 2, lipDark); put(p, 42, my - 2, lipDark);
        } else if (sad) {
            for (int x = 30; x <= 42; x++) {
                int dy = -((x - mx) * (x - mx)) / 40 + 1;
                put(p, x, my + 2 + dy, lipDark);
                put(p, x, my + 3 + dy, lip);
            }
        } else if (angry) {
            for (int x = 31; x <= 41; x++) { put(p, x, my, lipDark); put(p, x, my + 1, lip); }
            put(p, 30, my + 1, lipDark); put(p, 42, my + 1, lipDark);
        } else if (smirk) {
            for (int x = 31; x <= 42; x++) {
                int dy = (x > mx) ? -(x - mx) / 3 : 0;
                put(p, x, my + dy, lipDark);
                put(p, x, my + 1 + dy, lip);
            }
            put(p, 43, my - 2, lipDark);
        } else if (bored) {
            for (int x = 32; x <= 40; x++) { put(p, x, my, lipDark); put(p, x, my + 1, lip); }
        } else {
            // neutral: a closed, relaxed mouth with a soft curve
            for (int x = 31; x <= 41; x++) {
                int dy = (x - mx) * (x - mx) / 60;
                put(p, x, my + dy, lipDark);
                put(p, x, my + 1 + dy, lip);
            }
        }
    }
}
