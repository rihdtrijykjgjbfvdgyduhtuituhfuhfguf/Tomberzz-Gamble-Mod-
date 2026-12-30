package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The menu backdrop (dim, particles, glow, gradient panel, rainbow line) shared by the extra screens. */
final class ThemeBg {
    private static final class Pt { float x, y, vx, vy, ph, size; }

    private final List<Pt> pts = new ArrayList<>();
    private final Random rnd = new Random();
    private String style = "";
    private int count = -1;
    private long last = System.nanoTime();
    boolean dim = true;

    static int bright(int c) {
        float b = Cfg.I.uiBrightness;
        return b >= 0 ? Ui.mix(c, 0xFFFFFFFF, b) : Ui.mix(c, 0xFF000000, -b);
    }

    static int accent() { return Cfg.I.uiRainbow ? Ui.rainbow(System.nanoTime() / 4.0e9f) : Cfg.I.uiAccent; }

    private void ensure(int W, int H) {
        Cfg c = Cfg.I;
        int want = Math.round(c.uiParticleCount);
        if (style.equals(c.uiParticleStyle) && count == want) return;
        style = c.uiParticleStyle;
        count = want;
        pts.clear();
        if (style.equals("none")) return;
        for (int i = 0; i < want; i++) {
            Pt p = new Pt();
            p.x = rnd.nextFloat() * W; p.y = rnd.nextFloat() * H; p.ph = rnd.nextFloat() * 6.28f;
            p.size = 1 + rnd.nextInt(2);
            p.vx = (rnd.nextFloat() - 0.5f) * 10;
            p.vy = switch (style) { case "snow" -> 15 + rnd.nextFloat() * 25; case "embers" -> -(20 + rnd.nextFloat() * 40); case "dots" -> -(5 + rnd.nextFloat() * 12); default -> 0; };
            pts.add(p);
        }
    }

    void draw(GuiGraphicsExtractor g, int W, int H, int x, int y, int w, int h, int headH, float o) {
        Cfg c = Cfg.I;
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - last) / 1e9f);
        last = nowN;
        float t = nowN / 1e9f;
        int ac = accent();
        int top = bright(c.uiBgTop), bot = bright(c.uiBgBottom);
        if (c.uiBgStyle.equals("aurora")) {
            top = Ui.mix(top, ac, 0.14f + 0.1f * (float) Math.sin(t * 0.7));
            bot = Ui.mix(bot, 0xFF2D6BFF, 0.16f + 0.1f * (float) Math.cos(t * 0.5));
        }
        if (dim && c.uiDim > 0) g.fill(0, 0, W, H, Ui.alpha(0xFF000000, c.uiDim * o));
        float bo = c.uiBgOpacity * o;
        if (c.uiGlowBorder) Ui.glow(g, x, y, w, h, c.uiBorderRainbow ? Ui.rainbow(t * 0.25f) : ac, 4, o * 0.8f);
        switch (c.uiBgStyle) {
            case "solid" -> g.fill(x, y, x + w, y + h, Ui.alpha(top, Math.min(1f, bo + 0.15f * o)));
            case "gradient" -> Ui.vgrad(g, x, y, w, h, Ui.alpha(top, Math.min(1f, bo + 0.2f * o)), Ui.alpha(bot, Math.min(1f, bo + 0.2f * o)));
            default -> {
                Ui.vgrad(g, x, y, w, h, Ui.alpha(top, bo), Ui.alpha(bot, bo));
                Ui.vgrad(g, x, y, w, h / 3, Ui.alpha(0xFFFFFFFF, 0.06f * o), Ui.alpha(0xFFFFFFFF, 0f));
            }
        }
        Ui.vgrad(g, x, y, w, headH - 3, Ui.alpha(Ui.mix(top, ac, 0.22f), 0.55f * o), Ui.alpha(Ui.mix(top, ac, 0.05f), 0.25f * o));
        ensure(W, H);
        for (Pt p : pts) {
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (p.y < -4) p.y = H + 4;
            if (p.y > H + 4) p.y = -4;
            if (p.x < -4) p.x = W + 4;
            if (p.x > W + 4) p.x = -4;
            int sx = (int) p.x, sy = (int) p.y, s = (int) p.size;
            switch (style) {
                case "stars" -> {
                    int col = Ui.alpha(0xFFFFF2B0, (0.3f + 0.7f * (0.5f + 0.5f * (float) Math.sin(t * 2 + p.ph))) * o);
                    g.fill(sx - 1, sy, sx + 2, sy + 1, col);
                    g.fill(sx, sy - 1, sx + 1, sy + 2, col);
                }
                case "snow" -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(0xFFFFFFFF, 0.6f * o));
                case "embers" -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(0xFFFF9F43, (0.4f + 0.4f * (float) Math.sin(t * 3 + p.ph)) * o));
                default -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(ac, 0.35f * o));
            }
        }
        if (c.uiRainbowLine) {
            for (int i = 0; i < w; i += 2)
                g.fill(x + i, y + headH - 3, x + i + 2, y + headH - 1, Ui.alpha(Ui.rainbow(t * 0.2f + i / (float) w), 0.95f * o));
        }
    }
}
