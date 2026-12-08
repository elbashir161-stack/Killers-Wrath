import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

/**
 * Plays a scene script (see Story.java). Each press of 5 or F shows the next line of dialogue.
 * Cues run by themselves in between: @cam moves the camera, @pose sets a gesture for the next
 * speaker, @sit / @stand change seating, @enter brings a person into the room, @wait pauses,
 * @end_scene ends the scene and @to_be_continued marks the story as paused.
 */
public class StoryRunner {
    public static final int IDLE = 0, PLAYING = 1, DONE = 2, TO_BE_CONTINUED = 3;
    private static final int TICKS_PER_SECOND = 30;

    private final String[] lines;
    private int pc = 0;
    private int waitTicks = 0;
    private int typeTick = 0;

    public int state = IDLE;
    public int shown = 0;                    // letters of the current line on screen
    public String speaker = "";
    public String text = "";
    public String camera = "room";
    public boolean leftAll = false;          // students have left the room
    public Vector entered = new Vector();    // people brought into the room by @enter
    private String poseChar = "", poseName = "";
    private final Hashtable seatOverride = new Hashtable();

    public StoryRunner(String[] lines) {
        this.lines = lines;
    }

    public void start() {
        pc = 0;
        waitTicks = 0;
        shown = 0;
        typeTick = 0;
        speaker = "";
        text = "";
        poseChar = "";
        poseName = "";
        seatOverride.clear();
        state = PLAYING;
        advance();
    }

    /** The fire button: finishes the line on screen if it is still typing, otherwise moves to the next line. */
    public void press() {
        if (state != PLAYING || waitTicks > 0) return;
        if (shown < text.length()) {
            shown = text.length();
            return;
        }
        advance();
    }

    /** Called once per game tick: types out the line and runs @wait pauses. */
    public void update() {
        if (state == PLAYING && shown < text.length()) {
            if (++typeTick >= 2) {
                typeTick = 0;
                shown++;
            }
        }
        if (state != PLAYING || waitTicks <= 0) return;
        if (--waitTicks == 0) advance();
    }

    public boolean isPlaying() {
        return state == PLAYING;
    }

    /** Whether the person is seated: the script's last @sit / @stand, else the default. */
    public boolean seated(String who, boolean defaultSeated) {
        Object o = seatOverride.get(who);
        if (o == null) return defaultSeated;
        return ((Boolean) o).booleanValue();
    }

    /** Students vanish after they leave; named people who have entered stay. */
    public boolean visible(String who) {
        if (who.equals(StageActors.TEACHER) || who.equals(StageActors.JADE)) return true;
        if (entered.contains(who)) return true;
        return !leftAll;
    }

    /** The gesture a person is doing right now, or "" if none. */
    public String gestureOf(String who) {
        return who.equals(poseChar) ? poseName : "";
    }

    private void advance() {
        while (pc < lines.length) {
            String ln = lines[pc++];
            if (ln.startsWith("@")) {
                cue(ln);
                if (state != PLAYING || waitTicks > 0) return;
                continue;
            }
            int c = ln.indexOf(':');
            if (c > 0 && isSpeakerName(ln.substring(0, c))) {
                speaker = ln.substring(0, c);
                text = ln.substring(c + 1).trim();
                shown = 0;
                typeTick = 0;
                if (!key(speaker).equals(poseChar)) {
                    poseChar = "";
                    poseName = "";
                }
                return;
            }
        }
        state = DONE;
    }

    private void cue(String ln) {
        String[] p = split(ln);
        String op = p[0];
        if (op.equals("@cam") && p.length > 1) {
            camera = p[1];
        } else if (op.equals("@pose") && p.length > 2) {
            poseChar = p[1];
            poseName = p[2];
        } else if (op.equals("@sit") && p.length > 1) {
            seatOverride.put(p[1], Boolean.TRUE);
        } else if (op.equals("@stand") && p.length > 1) {
            if (p[1].equals("all")) {
                leftAll = true;
                seatOverride.clear();
            } else {
                seatOverride.put(p[1], Boolean.FALSE);
            }
        } else if (op.equals("@enter") && p.length > 1) {
            if (!entered.contains(p[1])) entered.addElement(p[1]);
        } else if (op.equals("@wait") && p.length > 1) {
            waitTicks = Integer.parseInt(p[1]) * TICKS_PER_SECOND;
        } else if (op.equals("@end_scene")) {
            state = DONE;
        } else if (op.equals("@to_be_continued")) {
            state = TO_BE_CONTINUED;
        }
    }

    /** "MR. DAVIES" -> "mr_davies", the key used by @cam, @pose, @sit and @enter. */
    public static String key(String name) {
        StringBuffer b = new StringBuffer();
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            if (ch == '.') continue;
            if (ch == ' ') b.append('_');
            else b.append(Character.toLowerCase(ch));
        }
        return b.toString();
    }

    private static boolean isSpeakerName(String s) {
        if (s.length() == 0) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            boolean ok = (ch >= 'A' && ch <= 'Z') || ch == ' ' || ch == '.' || ch == '\'';
            if (!ok) return false;
        }
        return true;
    }

    /** Draws the dialogue box along the bottom of the screen. */
    public void drawBox(Graphics g, Font f, int sw, int sh) {
        if (state != PLAYING || speaker.length() == 0) return;
        int boxH = 58, margin = 4;
        int by = sh - boxH - margin;
        g.setColor(0x101216);
        g.fillRect(margin, by, sw - 2 * margin, boxH);
        g.setColor(0xE8C23A);
        g.drawRect(margin, by, sw - 2 * margin, boxH);
        g.setFont(f);
        g.drawString(speaker, margin + 6, by + 4, Graphics.TOP | Graphics.LEFT);
        int maxW = sw - 2 * margin - 12;
        int y = by + 4 + f.getHeight() + 2;
        String line = "";
        String[] words = split(text.substring(0, Math.min(shown, text.length())));
        g.setColor(0xFFFFFF);
        for (int i = 0; i < words.length; i++) {
            String trial = (line.length() == 0) ? words[i] : line + " " + words[i];
            if (f.stringWidth(trial) > maxW && line.length() > 0) {
                g.drawString(line, margin + 6, y, Graphics.TOP | Graphics.LEFT);
                y += f.getHeight();
                line = words[i];
            } else {
                line = trial;
            }
        }
        if (line.length() > 0) g.drawString(line, margin + 6, y, Graphics.TOP | Graphics.LEFT);
    }

    /** Splits on spaces. (String.split is not in the phone's library, so this does it by hand.) */
    static String[] split(String s) {
        Vector v = new Vector();
        int start = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || s.charAt(i) == ' ') {
                if (i > start) v.addElement(s.substring(start, i));
                start = i + 1;
            }
        }
        String[] out = new String[v.size()];
        for (int i = 0; i < out.length; i++) out[i] = (String) v.elementAt(i);
        return out;
    }
}
