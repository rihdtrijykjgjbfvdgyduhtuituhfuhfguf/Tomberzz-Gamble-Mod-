package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * One animated round. The winner is chosen before the animation starts, so the show is only a show:
 * every engine is written so that the chosen player really does win it.
 */
public abstract class Minigame {
    protected final GameDef def;
    protected final List<String> names;
    protected final int winner;
    protected final Random rng;
    protected final Burst fx = new Burst();
    protected float t;
    protected boolean done;
    protected String caption = "";
    /** Set while the host skips ahead so the fast-forward does not play every sound at once. */
    static boolean muted;
    /** Set by a game when its winner celebration starts. */
    protected float endAt = -1;
    protected boolean winFx;

    protected Minigame(GameDef def, List<String> names, int winner, Random rng) {
        this.def = def;
        this.names = names;
        this.winner = winner;
        this.rng = rng;
    }

    public final void update(float dt) {
        if (!done) { t += dt; step(dt); }
        fx.update(dt);
    }

    protected abstract void step(float dt);

    public abstract void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h);

    public boolean isDone() { return done; }
    public String winnerName() { return names.get(winner); }
    public String caption() { return caption; }

    // ---------------------------------------------------------------- shared drawing helpers
    protected void stage(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, Ui.alpha(def.c1(), 0.96f), Ui.alpha(def.c2(), 0.96f));
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.28f));
    }

    protected static String trim(Font f, String s, int maxW) {
        String t = s;
        while (f.width(t) > maxW && t.length() > 2) t = t.substring(0, t.length() - 1);
        return t;
    }

    protected static void center(GuiGraphicsExtractor g, Font f, String s, int cx, int y, int color, float scale) {
        float w = f.width(s) * scale;
        Ui.scaled(g, cx - w / 2f, y, scale, () -> g.text(f, s, 0, 0, color, true));
    }

    protected static void icon(GuiGraphicsExtractor g, String item, float x, float y, float scale) {
        Ui.scaled(g, x, y, scale, () -> ItemIcon.draw(g, item, 0, 0));
    }

    protected static void disk(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy += 2) {
            int w = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - w, cy + dy, cx + w, cy + dy + 2, color);
        }
    }

    protected static void tag(GuiGraphicsExtractor g, Font f, String name, int cx, int y, int maxW, int color) {
        String s = trim(f, name, maxW);
        int w = f.width(s);
        g.fill(cx - w / 2 - 2, y - 1, cx + w / 2 + 2, y + 9, Ui.alpha(0xFF000000, 0.55f));
        g.text(f, s, cx - w / 2, y, color, false);
    }

    protected void sound(String id, float vol, float pitch) {
        if (Cfg.I.gwSounds && !muted) Sounds.play(id, vol, pitch);
    }

    /** Call every step once the result is known: celebrates, then finishes after `extra` seconds. */
    protected void ending(float extra) {
        if (endAt < 0) { endAt = t; winFx = true; sound("entity.player.levelup", 0.8f, 1f); }
        if (t > endAt + extra) done = true;
    }

    /** Gold burst + confetti, once, when the celebration starts. */
    protected void celebrate(float cx, float cy, int x, int y, int w) {
        if (winFx) { winFx = false; fx.add(cx, cy, 60, 0xFFFFD700, 150); fx.confetti(x, y + 4, w, 80); }
    }

    protected static void box(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, int c) {
        g.fill((int) x1, (int) y1, (int) x2, (int) y2, c);
    }

    protected int opponent() {
        if (names.size() < 2) return winner;
        return winner == 0 ? 1 : 0;
    }

    /** Small avatars of everybody except a and b, as a cheering crowd. */
    protected void crowd(GuiGraphicsExtractor g, Font f, int x, int y, int w, int a, int b) {
        int n = names.size();
        int cnt = 0;
        for (int i = 0; i < n; i++) if (i != a && i != b) cnt++;
        if (cnt == 0) return;
        int s = Math.max(8, Math.min(12, (w - 8) / cnt - 2));
        int sx = x + (w - cnt * (s + 2)) / 2, k = 0;
        for (int i = 0; i < n; i++) {
            if (i == a || i == b) continue;
            int bob = (int) (Math.abs(Math.sin(t * 5 + i)) * 2);
            Avatar.draw(g, names.get(i), sx + k * (s + 2), y - bob, s);
            k++;
        }
    }

    protected static float lerp(float a, float b, float u) { return a + (b - a) * Ui.clamp(u, 0, 1); }

    protected static void line(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, int color, int thick) {
        int steps = (int) Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int s = 0; s <= steps; s += 1) {
            int px = (int) (x1 + (x2 - x1) * s / steps), py = (int) (y1 + (y2 - y1) * s / steps);
            g.fill(px, py, px + thick, py + thick, color);
        }
    }
}
