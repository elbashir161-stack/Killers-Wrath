import javax.microedition.lcdui.Image;

/** Killer's sprites: 4 directions x 6 frames (0-2 walk, 3-5 run). */
public class Sprites {
    public static final int W = SpriteKit.W, H = SpriteKit.H;
    public static final int DOWN = 0, UP = 1, LEFT = 2, RIGHT = 3;
    public static Image[][] killer;

    public static void init() {
        if (killer != null) return;
        killer = new Image[4][6];
        // Killer's art from the atlas: idle, walk and run sheets (rows Up, Down, Left, Right; 3 columns each)
        Image idle = NpcArt.cell(NpcArt.KILLER_IDLE);
        Image walk = NpcArt.cell(NpcArt.KILLER_WALK);
        Image run = NpcArt.cell(NpcArt.KILLER_RUN);
        if (idle != null && walk != null && run != null) {
            int[] rowDir = {UP, DOWN, LEFT, RIGHT};
            for (int r = 0; r < 4; r++) {
                int d = rowDir[r];
                for (int f = 0; f < 6; f++) {
                    Image src = (f < 3) ? walk : run;
                    int col = f % 3;
                    killer[d][f] = Image.createImage(src, col * W, r * H, W, H, 0);
                }
                killer[d][0] = Image.createImage(idle, 0, r * H, W, H, 0);   // standing still
            }
            // match the NPCs: same reference proportions as the rest of the people
            for (int d = 0; d < 4; d++)
                for (int f = 0; f < 6; f++)
                    killer[d][f] = SpriteKit.reproportion(killer[d][f]);
            return;
        }
        // fallback: the drawn sprite, if the art is missing
        for (int d = 0; d < 4; d++) {
            for (int f = 0; f < 6; f++) {
                int[] px = SpriteKit.build(d, f, 0xFF553322, 0xFF000000, 0,
                        0xFF23272D, 0xFF14161A, false, true);
                killer[d][f] = Image.createRGBImage(px, W, H, true);
            }
        }
    }
}
