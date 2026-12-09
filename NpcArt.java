/** The 50 NPC looks from the cut sheets (12 characters plus recoloured variants).
 *  Each sheet is art/npc_art/<name>.png: 72 x 136, 3 walk steps (columns) x 4 directions (rows: Up, Down, Left, Right). */
public final class NpcArt {
    public static final String[] NAMES = {
        "black_hoodie_boy_00",
        "black_hoodie_boy_gold",
        "black_hoodie_boy_navy",
        "black_hoodie_boy_teal",
        "black_hoodie_boy_violet",
        "blonde_girl_00",
        "blonde_girl_crimson",
        "blonde_girl_forest",
        "blonde_girl_navy",
        "blonde_girl_rust",
        "braid_girl_pink_00",
        "braid_girl_pink_plum",
        "braid_girl_pink_rust",
        "braid_girl_pink_sky",
        "braid_girl_purple_00",
        "braid_girl_purple_gold",
        "braid_girl_purple_teal",
        "braid_girl_purple_violet",
        "brown_hair_girl_00",
        "brown_hair_girl_crimson",
        "brown_hair_girl_forest",
        "brown_hair_girl_navy",
        "green_hoodie_boy_00",
        "green_hoodie_boy_plum",
        "green_hoodie_boy_rust",
        "green_hoodie_boy_sky",
        "grey_hoodie_boy_00",
        "grey_hoodie_boy_gold",
        "grey_hoodie_boy_teal",
        "grey_hoodie_boy_violet",
        "hoodie_boy_afro_00",
        "hoodie_boy_afro_crimson",
        "hoodie_boy_afro_forest",
        "hoodie_boy_afro_navy",
        "pink_long_hair_girl_00",
        "pink_long_hair_girl_plum",
        "pink_long_hair_girl_rust",
        "pink_long_hair_girl_sky",
        "purple_hoodie_girl_00",
        "purple_hoodie_girl_gold",
        "purple_hoodie_girl_teal",
        "purple_hoodie_girl_violet",
        "red_varsity_boy_00",
        "red_varsity_boy_b_00",
        "red_varsity_boy_b_crimson",
        "red_varsity_boy_b_forest",
        "red_varsity_boy_b_navy",
        "red_varsity_boy_plum",
        "red_varsity_boy_rust",
        "red_varsity_boy_sky",
    };
    public static final int COUNT = NAMES.length;
    public static final int W = 24, H = 34;
    public static final int CELL_W = 72, CELL_H = 136, COLS = 10;

    // rows in the sheet are Up, Down, Left, Right; the game's direction numbers are Down=0, Up=1, Left=2, Right=3
    private static final int[] ROW_DIR = {1, 0, 2, 3};
    // frames 0..2 are the walk steps; 3..5 (running) reuse them
    private static final int[] FRAME_COL = {0, 1, 2, 1, 0, 2};

    /** Loads one look as [dir][frame]. Returns null if the sheet is not in the jar. */
    public static javax.microedition.lcdui.Image[][] load(int index) {
        try {
            javax.microedition.lcdui.Image atlas = javax.microedition.lcdui.Image.createImage("/npc/npc_atlas.png");
            int ax = (index % COLS) * CELL_W, ay = (index / COLS) * CELL_H;
            javax.microedition.lcdui.Image sheet = javax.microedition.lcdui.Image.createImage(atlas, ax, ay, CELL_W, CELL_H, 0);
            javax.microedition.lcdui.Image[][] out = new javax.microedition.lcdui.Image[4][6];
            for (int r = 0; r < 4; r++) {
                for (int f = 0; f < 6; f++) {
                    out[ROW_DIR[r]][f] = javax.microedition.lcdui.Image.createImage(sheet, FRAME_COL[f] * W, r * H, W, H, 0);
                }
            }
            return out;
        } catch (Exception e) {
            return null;
        }
    }
}
