import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * A pedestrian. Most people stroll to a nearby spot on the pavement, stop for a while, glance
 * around or turn to a neighbour, and carry on. They keep off the road (except on crossings) and
 * step around each other. When something frightens them, they react according to personality:
 * brave people ignore it, frozen people stand still, cowards and panicky people run, and people
 * near a door duck inside for a while.
 */
public class Npc {
    public static final int NORMAL = 0, RECOGNISING = 1, FLEEING = 2, INSIDE = 3, STAND = 4, DEAD = 5;
    public static final int DOWN = 6, HURT = 7;
    public static final int TALKING = 8, DOOR_WAIT = 9;   // kept so existing references still compile
    public static final int IDLE = 0, WALK = 1;
    public static final int P_NORMAL = 0, P_COWARD = 1, P_FROZEN = 2, P_BRAVE = 3, P_PANIC = 4;

    private static final int[] CYCLE = {1, 0, 2, 0};   // walk animation frames
    private static final int[] RUN_CYCLE = {3, 4, 5, 4}; // run animation frames
    private static final int STROLL_RADIUS = 30;       // tiles from home

    public int x, y, dir, frame, state, personality, look;
    public int homeX, homeY;
    public int fx, fy;              // where the last threat came from
    public int hp = 100;
    public boolean kid = false;
    public int hitsTaken = 0;
    public int downTimer = 0;
    public boolean isAfraid = false;
    public int speed = 1;
    public int animTimer = 0;
    public boolean doorOpenRequest = false;
    public boolean doorOpened = false;

    private int timer = 0;          // counts down the current reaction
    private int pause = 0;          // standing still between strolls
    private int tx, ty;            // current stroll target
    private boolean hasTarget = false;
    private boolean moveX = true;     // the axis this trip is currently walking along
    private int stuck = 0;
    private int animTick = 0;
    private int insideTimer = 0;
    private int doorIdx = -1;      // door this person is running to, or -1
    private int knockX, knockY, knockT = 0;
    private NpcManager mgr;

    public Npc(int x, int y, int look, int personality) {
        this.x = x;
        this.y = y;
        this.look = look;
        this.personality = personality;
        this.dir = NpcManager.rnd(4);
        this.state = NORMAL;
        this.pause = NpcManager.rnd(60);
        this.homeX = x;
        this.homeY = y;
    }

    public void reset(int nx, int ny) {
        x = nx;
        y = ny;
        homeX = nx;
        homeY = ny;
        state = NORMAL;
        timer = 0;
        pause = 20 + NpcManager.rnd(60);
        hasTarget = false;
        stuck = 0;
        frame = 0;
        hp = 100;
        hitsTaken = 0;
        downTimer = 0;
        knockT = 0;
        knockX = 0;
        knockY = 0;
        insideTimer = 0;
        doorIdx = -1;
        speed = 1;
        isAfraid = false;
        doorOpenRequest = false;
        doorOpened = false;
    }

    public void update(NpcManager m, World w, Player k) {
        mgr = m;
        if (state == DEAD) return;

        if (knockT > 0) {                       // pushed back by a hit
            knockT--;
            frame = 0;
            if ((knockT & 1) == 0) moveTo(w, x + knockX, y + knockY);
            return;
        }

        switch (state) {
            case DOWN:
                frame = 0;
                if (--downTimer <= 0) {
                    if (hitsTaken >= maxHits() - 1) {
                        state = HURT;
                        timer = 120;
                    } else {
                        startFlee(w, 150, false);
                    }
                }
                return;
            case HURT:
                frame = 0;
                if (--timer <= 0) startFlee(w, 150, false);
                return;
            case RECOGNISING:
                frame = 0;
                faceToward(fx, fy);
                if (--timer <= 0) {
                    if (personality == P_FROZEN) {
                        state = STAND;
                        timer = 90 + NpcManager.rnd(120);
                    } else {
                        startFlee(w, personality == P_PANIC ? 200 : 140, personality == P_PANIC);
                    }
                }
                return;
            case STAND:
                frame = 0;
                if (--timer <= 0) calm(40);
                return;
            case FLEEING:
                flee(w);
                return;
            case INSIDE:
                frame = 0;
                if (--insideTimer <= 0) {
                    state = NORMAL;
                    unstick(w);
                    calm(60);
                }
                return;
            default:
                stroll(m, w);
        }
    }

    // ---------------- strolling (ordinary life) ----------------

    private void calm(int restTicks) {
        state = NORMAL;
        pause = restTicks;
        hasTarget = false;
        stuck = 0;
        speed = 1;
    }

    /** A moving car close to this person (look both ways before stepping off the kerb). */
    private boolean carComing(World w) {
        if (w.vehicles == null) return false;
        Vehicle[] list = w.vehicles.list;
        for (int i = 0; i < list.length; i++) {
            Vehicle v = list[i];
            if (v == null || !v.ai || v.sp <= 0) continue;
            int dx = v.x - x, dy = v.y - y;
            if (dx * dx + dy * dy < 56 * 56) return true;
        }
        return false;
    }

    private void stroll(NpcManager m, World w) {
        frame = 0;
        if (pause > 0) {
            pause--;
            return;
        }
        // a car is close: wait for it to pass rather than walking into the road
        if (carComing(w)) {
            pause = 6;
            return;
        }
        if (!hasTarget && !pickTarget(w)) {
            pause = 30 + NpcManager.rnd(30);
            return;
        }
        int dx = tx - x, dy = ty - y;
        if (abs(dx) + abs(dy) <= 3) {
            hasTarget = false;
            stopAndLook(m);
            return;
        }
        // keep to one axis until that axis is level with the target, then switch to the other
        if (moveX && dx == 0) moveX = false;
        if (!moveX && dy == 0) moveX = true;
        boolean moved;
        if (moveX) {
            moved = moveTo(w, x + sgn(dx), y) || moveTo(w, x, y + sgn(dy));
        } else {
            moved = moveTo(w, x, y + sgn(dy)) || moveTo(w, x + sgn(dx), y);
        }
        if (moved) {
            stuck = 0;
            animTick++;
            frame = CYCLE[(animTick / 5) % 4];
        } else if (++stuck > 40) {          // can't get there: choose somewhere else
            hasTarget = false;
            stuck = 0;
            pause = 20;
        }
    }

    /** Picks a walkable spot near home, away from where they are now. */
    private boolean pickTarget(World w) {
        int hx = homeX / World.TS, hy = homeY / World.TS;
        for (int i = 0; i < 40; i++) {
            int ttx = hx + NpcManager.rnd(2 * STROLL_RADIUS + 1) - STROLL_RADIUS;
            int tty = hy + NpcManager.rnd(2 * STROLL_RADIUS + 1) - STROLL_RADIUS;
            if (!walkable(w.tileAt(ttx, tty))) continue;
            int px = ttx * World.TS + World.HALF, py = tty * World.TS + World.FOOT;
            if (w.solidAt(px, py)) continue;
            if (abs(px - x) + abs(py - y) < 24) continue;
            tx = px;
            ty = py;
            moveX = abs(px - x) >= abs(py - y);
            hasTarget = true;
            return true;
        }
        return false;
    }

    /** Stops for a moment: sometimes glances around, sometimes turns to someone close by. */
    private void stopAndLook(NpcManager m) {
        pause = 40 + NpcManager.rnd(120);
        Npc nearest = null;
        int best = 22 * 22;
        if (m != null) {
            for (int i = 0; i < m.npcs.length; i++) {
                Npc o = m.npcs[i];
                if (o == this || o.state != NORMAL || o.kid != kid) continue;
                int dx = o.x - x, dy = o.y - y, d = dx * dx + dy * dy;
                if (d < best) {
                    best = d;
                    nearest = o;
                }
            }
        }
        if (nearest != null && NpcManager.rnd(2) == 0) faceToward(nearest.x, nearest.y);
        else if (NpcManager.rnd(3) == 0) dir = NpcManager.rnd(4);
    }

    private void unstick(World w) {
        for (int i = 0; i < 8 && w.solidAt(x, y); i++) y += 4;
    }

    // ---------------- reacting to danger ----------------

    public void startRecognise(int sx, int sy, boolean heard, int delay) {
        if (personality == P_BRAVE) return;
        if (state != NORMAL && state != STAND) return;
        fx = sx;
        fy = sy;
        hasTarget = false;
        speed = 1;
        state = RECOGNISING;
        timer = (delay < 2) ? 2 : delay;
        frame = 0;
    }

    private void startFlee(World w, int ticks, boolean fast) {
        state = FLEEING;
        timer = ticks;
        speed = fast ? 3 : 2;      // people who are scared run; panicking people run fastest
        hasTarget = false;
        doorIdx = -1;
        if (mgr != null && personality != P_BRAVE) {
            int d = mgr.findDoor(x, y);
            if (d >= 0) {
                int dx = mgr.doorX[d] - x, dy = mgr.doorY[d] - y;
                if (dx * dx + dy * dy <= 160 * 160) doorIdx = d;
            }
        }
    }

    private void flee(World w) {
        if (--timer <= 0) {
            calm(40);
            return;
        }
        frame = RUN_CYCLE[(animTick++ / 2) % 4];
        for (int s = 0; s < speed; s++) {
            if (doorIdx >= 0 && mgr != null) {
                int dx = mgr.doorX[doorIdx] - x, dy = mgr.doorY[doorIdx] - y;
                if (dx * dx + dy * dy <= 4 * 4) {
                    state = INSIDE;
                    insideTimer = 300 + NpcManager.rnd(600);
                    doorIdx = -1;
                    return;
                }
                int sx = sgn(dx), sy = sgn(dy);
                if (!(abs(dx) >= abs(dy) ? moveTo(w, x + sx, y) || moveTo(w, x, y + sy)
                        : moveTo(w, x, y + sy) || moveTo(w, x + sx, y))) {
                    doorIdx = -1;                 // door is blocked: run instead
                }
            } else {
                int ax = x - fx, ay = y - fy;
                int sx = sgn(ax), sy = sgn(ay);
                if (sx == 0 && sy == 0) sx = (NpcManager.rnd(2) == 0) ? 1 : -1;
                if (!(abs(ax) >= abs(ay) ? moveTo(w, x + sx, y) || moveTo(w, x, y + sy)
                        : moveTo(w, x, y + sy) || moveTo(w, x + sx, y))) {
                    // boxed in: try the other way round for a moment
                    moveTo(w, x - sx, y);
                }
            }
        }
    }

    public void hitByCar(int carSpeed, NpcManager m, int sx, int sy) {
        if (state == DEAD || state == INSIDE) return;
        int hits = 1;
        if (carSpeed >= 40) hits = 2;
        for (int i = 0; i < hits; i++) {
            hurt(40, m, sx, sy);
            if (state == DEAD) break;
            if (state == DOWN && hits == 2 && i == 0) break;
        }
    }

    public void hurt(int dmg, NpcManager m, int sx, int sy) {
        if (state == DEAD || state == INSIDE) return;
        hitsTaken++;
        hp -= dmg;
        m.addBlood(x, y - 6, dmg >= 60 ? 2 : (dmg >= 30 ? 1 : 0));
        int dx = x - sx;
        int dy = y - sy;
        if (dx == 0 && dy == 0) {
            dx = (dir == Sprites.LEFT) ? -1 : (dir == Sprites.RIGHT ? 1 : 0);
            dy = (dir == Sprites.UP) ? -1 : (dir == Sprites.DOWN ? 1 : 0);
            if (dx == 0 && dy == 0) dx = 1;
        }
        dx = sgn(dx);
        dy = sgn(dy);
        int power = 4;
        if (dmg >= 40) power = 6;
        if (hitsTaken > 1) power += 2;
        knockX = dx * power;
        knockY = dy * power;
        knockT = 10;
        hasTarget = false;
        doorIdx = -1;
        if (hitsTaken >= maxHits()) {
            state = DEAD;
            frame = 0;
            m.kills++;
            knockT = 12;
            return;
        }
        state = DOWN;
        downTimer = 75;
        frame = 0;
    }

    private int maxHits() {
        return kid ? 2 : 3;
    }

    // ---------------- movement helpers ----------------

    private void faceToward(int px, int py) {
        int dx = px - x, dy = py - y;
        if (abs(dx) >= abs(dy)) dir = (dx < 0) ? Sprites.LEFT : Sprites.RIGHT;
        else dir = (dy < 0) ? Sprites.UP : Sprites.DOWN;
    }

    /** Steps to (nx, ny) if the space is free. Sets facing. Returns true if it moved. */
    private boolean moveTo(World w, int nx, int ny) {
        if (nx == x && ny == y) return false;
        if (!free(nx, ny, w)) return false;
        int dx = nx - x, dy = ny - y;
        x = nx;
        y = ny;
        if (dx < 0) dir = Sprites.LEFT;
        else if (dx > 0) dir = Sprites.RIGHT;
        else if (dy < 0) dir = Sprites.UP;
        else dir = Sprites.DOWN;
        return true;
    }

    private boolean free(int nx, int ny, World w) {
        boolean inside = w.vehicles != null && w.vehicles.hitParked(x, y - 2);
        if (blockedAt(nx - 4, ny - 5, w, inside) || blockedAt(nx + 3, ny - 5, w, inside)
                || blockedAt(nx - 4, ny - 1, w, inside) || blockedAt(nx + 3, ny - 1, w, inside)) return false;
        if (isRoad(w.tileAt(nx / World.TS, ny / World.TS))) return false;
        return mgr == null || !mgr.blocks(nx, ny, x, y, this);
    }

    private boolean blockedAt(int px, int py, World w, boolean ignoreVehicles) {
        return ignoreVehicles ? w.solidTerrain(px, py) : w.solidAt(px, py);
    }

    private static boolean walkable(int t) {
        return t == World.SIDEWALK || t == World.SIDEWALK2 || t == World.PLAZA || t == World.PATH
                || t == World.ZEBRA_V || t == World.ZEBRA_H
                || t == World.GRASS || t == World.GRASS2 || t == World.GRASS3
                || t == World.FGRASS || t == World.FGRASS2 || t == World.FGRASS3;
    }

    private static boolean isRoad(int t) {
        return t == World.ROAD || t == World.ROAD_VY || t == World.ROAD_HY
                || t == World.ROAD_VW || t == World.ROAD_HW || t == World.ROAD_B || t == World.ROAD_C;
    }

    private static int abs(int v) { return v < 0 ? -v : v; }
    private static int sgn(int v) { return v > 0 ? 1 : (v < 0 ? -1 : 0); }

    // ---------------- drawing ----------------

    public void draw(Graphics g, int camX, int camY) {
        if (state == INSIDE || state == DEAD) return;
        if (kid) {
            Image ki = NpcSprites.kids[look][dir][frame];
            g.drawImage(ki, x - ki.getWidth() / 2 - camX, y - (ki.getHeight() - 1) - camY,
                    Graphics.TOP | Graphics.LEFT);
            return;
        }
        g.drawImage(NpcSprites.looks[look][dir][frame], x - NpcSprites.W / 2 - camX, y - (NpcSprites.H - 2) - camY,
                Graphics.TOP | Graphics.LEFT);
    }

    /** Small speech bubble: "!" when startled, "..." when frozen with fear. */
    public void drawBubble(Graphics g, Font f, int camX, int camY) {
        String s;
        if (state == RECOGNISING) s = "!";
        else if (state == STAND && personality == P_FROZEN) s = "...";
        else return;
        int bw = f.stringWidth(s) + 6, bh = 12;
        int bx = x - bw / 2 - camX;
        int by = y - 30 - camY;
        g.setColor(0xFFFFFF);
        g.fillRect(bx, by, bw, bh);
        g.setColor(0x000000);
        g.drawRect(bx, by, bw, bh);
        g.setFont(f);
        g.drawString(s, bx + 3, by + 1, Graphics.TOP | Graphics.LEFT);
    }
}
