/** The 50 NPC looks from the cut sheets (12 characters plus recoloured variants).
 *  Each sheet is art/npc_art/<name>.png: 72 x 136, 3 walk steps (columns) x 4 directions (rows: Up, Down, Left, Right). */
public final class NpcArt {
    public static final String[] NAMES = {};
    public static final int COUNT = 0;   // the NPC art is removed; the original NPCs are used
    public static final int W = 24, H = 34;
    public static final int CELL_W = 72, CELL_H = 136, COLS = 10;

    // rows in the sheet are Up, Down, Left, Right; the game's direction numbers are Down=0, Up=1, Left=2, Right=3
    private static final int[] ROW_DIR = {1, 0, 2, 3};
    // frames 0..2 are the walk steps; 3..5 (running) reuse them
    private static final int[] FRAME_COL = {0, 1, 2, 1, 0, 2};

    /** Atlas cells used by the player (Killer): idle, walk and run sheets. */
    public static final int KILLER_IDLE = 0, KILLER_WALK = 1, KILLER_RUN = 2;

    /** One atlas cell as an image (72 x 136), or null if the atlas is not in the jar. */
    public static javax.microedition.lcdui.Image cell(int index) {
        try {
            javax.microedition.lcdui.Image atlas = javax.microedition.lcdui.Image.createImage("/npc/npc_atlas.png");
            return javax.microedition.lcdui.Image.createImage(atlas, (index % COLS) * CELL_W, (index / COLS) * CELL_H, CELL_W, CELL_H, 0);
        } catch (Exception e) {
            return null;
        }
    }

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
