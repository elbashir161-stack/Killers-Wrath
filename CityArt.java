import javax.microedition.lcdui.Image;

/**
 * Ground tiles for the town and the Green Quarter, drawn by code at 16 x 16:
 * grass with blades and patches, paving slabs with joints, asphalt with lane lines,
 * zebra crossings, and a lighter plaza. Replaces the older ground pictures.
 */
public final class CityArt {
    private static final int T = 16;
    private static int[] px;

    private static void put(int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < T && y < T) px[y * T + x] = 0xFF000000 | (c & 0xFFFFFF);
    }
    private static void rect(int x, int y, int w, int h, int c) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) put(x + i, y + j, c);
    }
    private static int shade(int c, int pct) { return SpriteKit.adj(c, pct) & 0xFFFFFF; }
    private static int hash(int a, int b) {
        int h = a * 73856093 ^ b * 19349663;
        return (h ^ (h >>> 13)) & 0x7FFFFFFF;
    }

    /** Returns the picture for a ground tile id, or null if this class does not draw it. */
    public static Image make(int id, int variant) {
        px = new int[T * T];
        if (id == World.GRASS || id == World.GRASS2 || id == World.GRASS3 || id == World.TREE || id == World.ISLAND) {
            grass(variant);
        } else if (id == World.SIDEWALK || id == World.SIDEWALK2 || id == World.PATH) {
            paving(0x7A786E, 0x5E5C54, id == World.SIDEWALK2 ? 3 : 1);
        } else if (id == World.PLAZA) {
            paving(0x8C8676, 0x6E685C, 2);
        } else if (id == World.ZEBRA_V) {
            asphalt(1); zebra(true);
        } else if (id == World.ZEBRA_H) {
            asphalt(1); zebra(false);
        } else if (id == World.ROAD_VY) {
            asphalt(2); laneDash(true, 0xE8C040);
        } else if (id == World.ROAD_VW) {
            asphalt(3); laneDash(true, 0xE8E8E8);
        } else if (id == World.ROAD_HY) {
            asphalt(4); laneDash(false, 0xE8C040);
        } else if (id == World.ROAD_HW) {
            asphalt(5); laneDash(false, 0xE8E8E8);
        } else if (id == World.ROAD || id == World.ROAD_B || id == World.ROAD_C) {
            asphalt(6);
        } else if (id == World.PARKING) {
            asphalt(7); parkingLines();
        } else {
            return null;
        }
        return Image.createRGBImage(px, T, T, true);
    }

    private static void grass(int v) {
        int base = (v == 0) ? 0x3E6A32 : (v == 1) ? 0x46703A : 0x4E5A34;
        for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) {
            int h = hash(x * 7 + v, y * 13 + v * 3) % 100;
            int c = base;
            if (h < 22) c = shade(base, 118);          // light blades
            else if (h < 40) c = shade(base, 84);      // dark blades
            put(x, y, c);
        }
        // a few darker patches and lighter tufts
        for (int i = 0; i < 3; i++) {
            int cx = hash(i, v) % T, cy = hash(v, i + 5) % T;
            for (int y = cy - 2; y <= cy + 2; y++) for (int x = cx - 2; x <= cx + 2; x++)
                if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= 4) put(x, y, shade(base, 90));
        }
        // small grass tufts
        for (int i = 0; i < 4; i++) {
            int tx = hash(i + 9, v + 2) % (T - 2), ty = hash(v + 4, i + 1) % (T - 2);
            put(tx, ty, shade(base, 140)); put(tx + 1, ty - 1, shade(base, 130));
        }
    }

    private static void paving(int light, int dark, int style) {
        for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) {
            int c = light;
            boolean joint = (y % 8 == 7) || (x % 8 == 7) || ((x + 4) % 16 == 0 && (y / 8) % 2 == 1);
            if (joint) c = dark;
            else if (hash(x, y) % 9 == 0) c = shade(light, 96);
            if (style == 2 && ((x + y) % 8 == 0) && !joint) c = shade(light, 108);   // plaza diamonds
            if (style == 3 && (x % 4 == 1 || y % 4 == 1) && !joint) c = shade(light, 104);
            put(x, y, c);
        }
    }

    private static void asphalt(int variant) {
        int base = 0x3A3C40;
        for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) {
            int h = hash(x * 3 + variant, y * 5 + variant) % 100;
            int c = base;
            if (h < 14) c = shade(base, 124);
            else if (h < 28) c = shade(base, 84);
            put(x, y, c);
        }
        // patched crack
        if (variant == 4) { put(3, 5, shade(base, 70)); put(4, 6, shade(base, 70)); put(5, 6, shade(base, 70)); }
        if (variant == 6) { put(10, 3, shade(base, 70)); put(11, 4, shade(base, 70)); }
    }

    private static void laneDash(boolean vertical, int c) {
        if (vertical) {
            for (int y = 0; y < T; y++) if ((y / 4) % 2 == 0) { put(7, y, c); put(8, y, c); }
        } else {
            for (int x = 0; x < T; x++) if ((x / 4) % 2 == 0) { put(x, 7, c); put(x, 8, c); }
        }
    }

    private static void zebra(boolean vertical) {
        int c = 0xE8E8E8;
        for (int i = 0; i < T; i++) {
            if (vertical) { if ((i / 3) % 2 == 0) for (int x = 1; x < T - 1; x++) put(x, i, c); }
            else { if ((i / 3) % 2 == 0) for (int y = 1; y < T - 1; y++) put(i, y, c); }
        }
    }

    private static void parkingLines() {
        int c = 0xD8D8D0;
        for (int y = 0; y < T; y++) { put(1, y, c); put(T - 2, y, c); }
    }
}
