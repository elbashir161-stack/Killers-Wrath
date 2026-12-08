import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * The dialogue box at the bottom of the screen: the speaker's portrait on the left, their name
 * on a tag above the text, the text in a pixel font, and a blinking arrow once the line is done.
 * The game view stays visible above it.
 */
public final class DialogueBox {
    private static final int BOX_H = 84;
    private static final int MARGIN = 3;
    private static final int NAME_TAG = 0x1E2F6E;

    private static int frames = 0;
    private static String shownWho = "";
    private static String shownExpr = "";
    private static Image shownImage = null;

    public static void draw(Graphics g, StoryRunner r, int sw, int sh, int unused) {
        if (r.state != StoryRunner.PLAYING || r.speaker.length() == 0) return;
        frames++;
        int by = sh - BOX_H - MARGIN;
        int boxW = sw - 2 * MARGIN;

        // the panel: black with a white double border, as in the reference
        g.setColor(0x000000);
        g.fillRect(MARGIN, by, boxW, BOX_H);
        g.setColor(0xE8E8E8);
        g.drawRect(MARGIN, by, boxW - 1, BOX_H - 1);
        g.drawRect(MARGIN + 1, by + 1, boxW - 3, BOX_H - 3);

        // the portrait, on a coloured square, to the left
        String who = StoryRunner.key(r.speaker);
        String expr = r.faceOf(who);
        if (!who.equals(shownWho) || !expr.equals(shownExpr) || shownImage == null) {
            shownImage = Portrait.get(who, expr);
            shownWho = who;
            shownExpr = expr;
        }
        int px = MARGIN + 4, py = by + 6;
        g.drawImage(shownImage, px, py, Graphics.TOP | Graphics.LEFT);
        g.setColor(0xE8E8E8);
        g.drawRect(px - 1, py - 1, Portrait.SIZE + 1, Portrait.SIZE + 1);

        // the text area, to the right of the portrait
        int tx = px + Portrait.SIZE + 10;
        int tw = sw - MARGIN - 6 - tx;
        int maxChars = tw / PixelFont.CHAR_W;

        // name tag: sits on the top edge of the text area, as in the reference
        String name = r.speaker;
        int tagW = PixelFont.width(name) + 10;
        g.setColor(NAME_TAG);
        g.fillRect(tx - 4, by - 9, tagW, 13);
        g.setColor(0xE8E8E8);
        g.drawRect(tx - 4, by - 9, tagW - 1, 12);
        PixelFont.draw(g, name, tx, by - 6, 0xFFFFFF);

        // the line, wrapped to the text width
        String visible = r.text.substring(0, Math.min(r.shown, r.text.length()));
        String[] lines = wrap(visible, maxChars);
        int ty = by + 12;
        for (int i = 0; i < lines.length && i < 5; i++) {
            PixelFont.draw(g, lines[i], tx, ty + i * PixelFont.LINE_H, 0xFFFFFF);
        }

        // the blinking arrow: only once the whole line is on screen
        if (r.shown >= r.text.length() && (frames / 12) % 2 == 0) {
            int ax = sw - MARGIN - 14, ay = by + BOX_H - 10;
            g.setColor(0xFFFFFF);
            for (int i = 0; i < 4; i++) g.fillRect(ax + i, ay + i, 7 - 2 * i, 1);
        }
    }

    /** Splits text into lines of at most maxChars characters, on word boundaries. */
    static String[] wrap(String s, int maxChars) {
        java.util.Vector out = new java.util.Vector();
        String line = "";
        String[] words = StoryRunner.split(s);
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            String trial = (line.length() == 0) ? w : line + " " + w;
            if (trial.length() > maxChars && line.length() > 0) {
                out.addElement(line);
                line = w;
            } else {
                line = trial;
            }
        }
        if (line.length() > 0) out.addElement(line);
        String[] arr = new String[out.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) out.elementAt(i);
        return arr;
    }
}
