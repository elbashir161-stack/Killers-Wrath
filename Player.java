import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;

/** Killer. (x, y) is the point between his feet in world pixels. */
public class Player {
    private static final int[] CYCLE = {1, 0, 2, 0};       // walk frames
    private static final int[] RUN_CYCLE = {3, 4, 5, 4};   // run frames

    public int x, y;
    public int dir = Sprites.DOWN;
    public boolean running = false;
    private int frame = 0;
    private int animTick = 0;

    /** Double-tap a direction to run; running continues while that direction is held. */
    private static final int DOUBLE_TAP_TICKS = 12;
    private static final int[] DIR_BITS = {GameCanvas.UP_PRESSED, GameCanvas.DOWN_PRESSED,
            GameCanvas.LEFT_PRESSED, GameCanvas.RIGHT_PRESSED};
    private final int[] lastPress = {-1000, -1000, -1000, -1000};
    private int prevKeys = 0;
    private int tick = 0;
    private int runDir = -1;   // direction currently running, or -1

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update(int keys, World w) {
        int dx = 0, dy = 0;
        if ((keys & GameCanvas.LEFT_PRESSED) != 0) dx = -1;
        if ((keys & GameCanvas.RIGHT_PRESSED) != 0) dx = 1;
        if ((keys & GameCanvas.UP_PRESSED) != 0) dy = -1;
        if ((keys & GameCanvas.DOWN_PRESSED) != 0) dy = 1;
        tick++;
        for (int i = 0; i < 4; i++) {
            boolean now = (keys & DIR_BITS[i]) != 0;
            boolean was = (prevKeys & DIR_BITS[i]) != 0;
            if (now && !was) {
                if (tick - lastPress[i] <= DOUBLE_TAP_TICKS) runDir = i;
                lastPress[i] = tick;
            }
            if (!now && was && runDir == i) runDir = -1;
        }
        prevKeys = keys;
        running = runDir >= 0 && (keys & DIR_BITS[runDir]) != 0;

        if (dx == 0 && dy == 0) {
            frame = 0;
            animTick = 0;
            return;
        }
        if (dx != 0) dir = (dx < 0) ? Sprites.LEFT : Sprites.RIGHT;
        else dir = (dy < 0) ? Sprites.UP : Sprites.DOWN;

        int speed = running ? 4 : 2;
        move(dx, 0, speed * (dx < 0 ? -dx : dx), w);
        move(0, dy, speed * (dy < 0 ? -dy : dy), w);

        animTick++;
        int rate = running ? 2 : 4;
        frame = running ? RUN_CYCLE[(animTick / rate) % 4] : CYCLE[(animTick / rate) % 4];
    }

    private void move(int dx, int dy, int steps, World w) {
        for (int i = 0; i < steps; i++) {
            if (freeAt(x + dx, y + dy, w)) {
                x += dx;
                y += dy;
            } else {
                return;
            }
        }
    }

    /** Feet hitbox: 8 wide, 5 tall. */
    public boolean freeAt(int nx, int ny, World w) {
        return !w.solidAt(nx - 4, ny - 5) && !w.solidAt(nx + 3, ny - 5)
                && !w.solidAt(nx - 4, ny - 1) && !w.solidAt(nx + 3, ny - 1)
                && (w.npcs == null || !w.npcs.blocks(nx, ny, x, y, null));
    }

    /** Like freeAt, but ignores vehicles and people (used when a car pushes Killer out of its way). */
    public boolean freeTerrainAt(int nx, int ny, World w) {
        return !w.solidTerrain(nx - 4, ny - 5) && !w.solidTerrain(nx + 3, ny - 5)
                && !w.solidTerrain(nx - 4, ny - 1) && !w.solidTerrain(nx + 3, ny - 1);
    }

    public void draw(Graphics g, int camX, int camY) {
        g.drawImage(Sprites.killer[dir][frame], x - Sprites.W / 2 - camX, y - (Sprites.H - 2) - camY,
                Graphics.TOP | Graphics.LEFT);
    }
}
