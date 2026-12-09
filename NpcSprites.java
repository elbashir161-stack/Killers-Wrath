import javax.microedition.lcdui.Image;

/**
 * 12 adult kinds (6 men, 6 women), 8 kinds of child, and lying-down versions.
 * Everything is drawn by code (SpriteKit + Outfits), no picture files.
 */
public class NpcSprites {
    public static final int W = SpriteKit.W, H = SpriteKit.H;
    public static final int BASE_LOOKS = 12, KIDS = 8;
    public static final int LOOKS = BASE_LOOKS + NpcArt.COUNT;   // procedural looks first, then the art looks
    public static Image[][][] looks; // [kind][dir][frame]
    public static Image[][][] kids;
    public static Image[][] dead;    // [kind][0 head right / 1 head left]
    public static Image[][] deadKid;

    // skin tones, light to deep brown
    private static final int[] SK = {0xFFE8C4A0, 0xFFD9A982, 0xFFC4916A, 0xFFB87F58, 0xFFA66E48, 0xFF8A5A3A, 0xFF6E4630, 0xFF4A2E20};
    private static final int GREY = 0xFF9A9A98, BLACK = 0xFF161616, BROWN = 0xFF5A3418, BLOND = 0xFFC8A858, RED = 0xFF8A3418;

    // adult kinds: natural hair and skin, muted clothes, no props
    private static final int[] A_SKIN = {1, 4, 2, 6, 0, 3,   1, 2, 5, 4, 0, 6};
    private static final int[] A_HAIR = {BLACK, BROWN, GREY, BLACK, BROWN, BLACK,   BROWN, BLACK, BLOND, BROWN, RED, BLACK};
    private static final int[] A_STYLE = {1, 1, 0, 1, 1, 1,   2, 1, 2, 2, 1, 1};
    private static final int[] A_SHIRT = {0xFF3A3F47, 0xFF6B5A44, 0xFF4A5A4A, 0xFFD8D2C4, 0xFF2E3A52, 0xFF8A6A5A,
            0xFF9AA0A6, 0xFF6A3A3A, 0xFF35505A, 0xFFB9A88A, 0xFF5A5040, 0xFF2F2F2F};
    private static final int[] A_PANTS = {0xFF2E3138, 0xFF4A4238, 0xFF3A4252, 0xFF6A6A62, 0xFF262626, 0xFF3E4C63,
            0xFFB8AE98, 0xFF2B2A33, 0xFF4E4A42, 0xFF2A3346, 0xFF5C4C3C, 0xFF333A40};
    private static final boolean[] A_FEM = {false, false, false, false, false, false, true, true, true, true, true, true};
    private static final int[] A_EX = {
            Outfits.TIE,
            0,
            Outfits.CAPBACK,
            Outfits.GLASSES,
            0,
            Outfits.HAT,
            Outfits.BUN | Outfits.GLASSES,
            Outfits.GLASSES,
            0,
            Outfits.PONY,
            Outfits.BUN,
            Outfits.CROP};
    private static final int[] A_ACC = {0xFF2F3B4F, 0, 0xFF4A4A4A, 0, 0, 0xFF5A4A36,
            0, 0, 0, 0, 0, 0};

    // child kinds: everyday clothes, no balls or toys
    private static final int[] K_SKIN = {2, 3, 5, 7, 1, 4, 3, 6};
    private static final int[] K_HAIR = {BLACK, BROWN, BLACK, BLACK, BLOND, BLACK, BROWN, BLACK};
    private static final int[] K_STYLE = {1, 0, 1, 0, 1, 1, 1, 0};
    private static final int[] K_SHIRT = {0xFF8A9A6A, 0xFFB08A6A, 0xFF5A6A7A, 0xFFC8B89A, 0xFF7A3A3A, 0xFF4A5A4A,
            0xFFD8D0C0, 0xFF6A5A7A};
    private static final int[] K_PANTS = {0xFF3A3F47, 0xFF4A4238, 0xFF2E3138, 0xFF5A6A7A, 0xFF262626, 0xFF6A6A62,
            0xFF3A3A4A, 0xFF4E4A42};
    private static final boolean[] K_FEM = {false, true, false, true, false, false, false, false};
    private static final int[] K_EX = {Outfits.BACKPACK, Outfits.PIGTAILS, 0, Outfits.BRAIDS, 0,
            Outfits.GLASSES, 0, Outfits.BACKPACK};
    private static final int[] K_ACC = {0xFF4A5A6A, 0xFFB0708A, 0, 0xFFA0607A, 0, 0, 0, 0x00000000};
    private static final int[] K_SCALE = {70, 70, 70, 70, 70, 70, 50, 70};     // percent; kind 6 is a toddler

    public static void init() {
        if (looks != null) return;
        looks = new Image[LOOKS][4][6];
        kids = new Image[KIDS][4][6];
        dead = new Image[LOOKS][2];
        deadKid = new Image[KIDS][2];
        for (int k = 0; k < BASE_LOOKS; k++) {
            for (int d = 0; d < 4; d++) {
                for (int f = 0; f < 6; f++) {
                    int[] px = SpriteKit.build(d, f, SK[A_SKIN[k]], A_HAIR[k], A_STYLE[k], A_SHIRT[k], A_PANTS[k], A_FEM[k], false);
                    px = Outfits.apply(px, d, A_EX[k], A_HAIR[k], A_ACC[k], SK[A_SKIN[k]]);
                    looks[k][d][f] = Image.createRGBImage(px, W, H, true);
                    if (d == Sprites.DOWN && f == 0) makeDead(dead[k], px, W, H);
                }
            }
        }
        // art looks: from the sheets in the jar; if a sheet is missing, use a procedural look instead
        for (int a = 0; a < NpcArt.COUNT; a++) {
            int k = BASE_LOOKS + a;
            Image[][] art = NpcArt.load(a);
            for (int d = 0; d < 4; d++) {
                for (int f = 0; f < 6; f++) {
                    looks[k][d][f] = (art != null) ? art[d][f] : looks[a % BASE_LOOKS][d][f];
                }
            }
            dead[k] = dead[a % BASE_LOOKS];
        }
        for (int k = 0; k < KIDS; k++) {
            int kw = W * K_SCALE[k] / 100, kh = H * K_SCALE[k] / 100;
            for (int d = 0; d < 4; d++) {
                for (int f = 0; f < 6; f++) {
                    int[] px = SpriteKit.build(d, f, SK[K_SKIN[k]], K_HAIR[k], K_STYLE[k], K_SHIRT[k], K_PANTS[k], K_FEM[k], false);
                    px = Outfits.apply(px, d, K_EX[k], K_HAIR[k], K_ACC[k], SK[K_SKIN[k]]);
                    int[] sp = scale(px, kw, kh);
                    kids[k][d][f] = Image.createRGBImage(sp, kw, kh, true);
                    if (d == Sprites.DOWN && f == 0) makeDead(deadKid[k], sp, kw, kh);
                }
            }
        }
    }

    private static int[] scale(int[] src, int nw, int nh) {
        int[] o = new int[nw * nh];
        for (int y = 0; y < nh; y++) {
            int sy = (y * H + H / 2) / nh;
            if (sy >= H) sy = H - 1;
            for (int x = 0; x < nw; x++) {
                int sx = (x * W + W / 2) / nw;
                if (sx >= W) sx = W - 1;
                o[y * nw + x] = src[sy * W + sx];
            }
        }
        return o;
    }

    private static void makeDead(Image[] out, int[] px, int w, int h) {
        int[] cw = new int[w * h];
        int[] ccw = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int v = px[y * w + x];
                cw[x * h + (h - 1 - y)] = v;
                ccw[(w - 1 - x) * h + y] = v;
            }
        }
        out[0] = Image.createRGBImage(cw, h, w, true);
        out[1] = Image.createRGBImage(ccw, h, w, true);
    }
}
