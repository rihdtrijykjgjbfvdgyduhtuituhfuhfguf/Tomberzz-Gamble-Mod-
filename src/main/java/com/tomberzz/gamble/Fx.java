package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** HUD drawing: profit / win streak / tax HUDs (animated), toasts, the popup layer and the giveaway / auction displays. */
public final class Fx {
    private static final Random RNG = new Random();

    private static final class P {
        float x, y, vx, vy, life, max, size;
        int color;
        boolean ember;
    }

    /** Last drawn (unscaled) size of every HUD, so the HUD editor can show real boxes. */
    public static final Map<String, int[]> SIZES = new HashMap<>();

    private static final List<P> parts = new ArrayList<>();
    private static long lastFrame = System.nanoTime();

    private static String toastText = "";
    private static long toastStart, toastUntil;

    // number animations
    private static long lastProfit = Long.MIN_VALUE, profitChangedAt, lastTax = Long.MIN_VALUE, taxChangedAt;
    private static float shownProfit, shownTax;
    private static final List<long[]> profitFloats = new ArrayList<>();

    private Fx() {}

    public static void toast(String text) {
        if (!Cfg.I.showToasts) return;
        toastText = text;
        toastStart = System.currentTimeMillis();
        toastUntil = toastStart + (long) (Cfg.I.toastSeconds * 1000f);
    }

    public static void confetti(int n, boolean burst) {
        if (!Cfg.I.fxConfetti) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        for (int i = 0; i < n; i++) {
            P p = new P();
            if (burst) { p.x = w / 2f; p.y = h / 2f; double a = RNG.nextDouble() * Math.PI * 2; float s = 60 + RNG.nextFloat() * 220; p.vx = (float) Math.cos(a) * s; p.vy = (float) Math.sin(a) * s - 80; }
            else { p.x = RNG.nextFloat() * w; p.y = -10 - RNG.nextFloat() * 60; p.vx = (RNG.nextFloat() - 0.5f) * 60; p.vy = 40 + RNG.nextFloat() * 120; }
            p.life = p.max = 2.2f + RNG.nextFloat() * 1.8f;
            p.size = 2 + RNG.nextInt(3);
            p.color = Ui.rainbow(RNG.nextFloat());
            parts.add(p);
        }
    }

    public static void clear() { parts.clear(); toastUntil = 0; PaymentPopup.clear(); }

    public static void render(GuiGraphicsExtractor g, Minecraft mc) {
        if (mc.level == null) return;
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        Font font = mc.font;
        int W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        Cfg c = Cfg.I;

        if (c.profitEnabled && (!c.profitPaused || c.profitShowPaused)) drawProfit(g, font, c, W, H, dt);
        if (c.showStreak && c.streakSeparate) drawStreak(g, font, c, W, H);
        if (c.taxHud) drawTax(g, font, c, W, H, dt);
        if (c.showPanel) AuctionHud.render(g, font, W, H);
        if (c.gwHud) GiveawayHud.render(g, font, W, H);
        drawToast(g, font, c, W, H);
        PaymentPopup.render(g, font, W, H, dt);
        drawParticles(g, dt, H);
    }

    private static String money(long v) { return (v < 0 ? "-$" : "$") + Money.format(v); }

    /** Draws "Win streak: 3" / "Lose streak: 2" with a pop + flash when it changes. Returns the width used. */
    private static int streakLine(GuiGraphicsExtractor g, Font f, Cfg c, int tx, int ly, boolean draw) {
        int s = c.streak;
        String label = (s < 0 ? c.streakLoseLabel : c.streakLabel) + " ";
        String num = Integer.toString(Math.abs(s));
        int base = s > 0 ? c.streakWinColor : s < 0 ? c.streakLoseColor : c.streakZeroColor;
        int width = f.width(label) + f.width(num);
        if (!draw) return width;
        long age = System.currentTimeMillis() - Streak.changedAt;
        float pop = 1f + 0.9f * (1f - Ui.easeOut(age / 450f));
        float flash = 1f - Ui.easeOut(age / 800f);
        int col = Ui.mix(base, 0xFFFFFFFF, flash * 0.65f);
        g.text(f, label, tx, ly, c.streakLabelColor, true);
        int nx = tx + f.width(label);
        final String fnum = num;
        final int fcol = col;
        Ui.scaled(g, nx - (pop - 1f) * f.width(num) / 2f, ly - (pop - 1f) * 4f, pop, () -> g.text(f, fnum, 0, 0, fcol, true));
        if (Streak.lastDelta != 0 && age < 1000) {
            float u = age / 1000f;
            String d = Streak.lastDelta > 0 ? "+1" : "-1";
            g.text(f, d, nx + f.width(num) + 5, ly - (int) (u * 12), Ui.alpha(Streak.lastDelta > 0 ? c.streakWinColor : c.streakLoseColor, 1f - u), true);
        }
        return width;
    }

    /** Profit of the day: title, big animated amount and (optionally) the streak line. */
    private static void drawProfit(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H, float dt) {
        long now = System.currentTimeMillis();
        long v = c.profitValue;
        if (lastProfit == Long.MIN_VALUE) { lastProfit = v; shownProfit = v; }
        if (v != lastProfit) {
            profitFloats.add(new long[]{now, v - lastProfit});
            lastProfit = v;
            profitChangedAt = now;
        }
        shownProfit += (v - shownProfit) * Math.min(1f, dt * 7f);
        long shown = Math.abs(v - shownProfit) < 1 ? v : (long) shownProfit;
        long age = now - profitChangedAt;
        float pop = 1f + 0.22f * (1f - Ui.easeOut(age / 380f));
        float flash = 1f - Ui.easeOut(age / 750f);

        String title = c.profitTitle;
        String val = c.profitPaused ? "PAUSED" : money(shown);
        int base = c.profitPaused ? 0xFF8888A0 : v > 0 ? c.profitGainColor : v < 0 ? c.profitLossColor : c.profitZeroColor;
        int flashCol = profitFloats.isEmpty() ? 0xFFFFFFFF : profitFloats.get(profitFloats.size() - 1)[1] >= 0 ? c.profitGainColor : c.profitLossColor;
        int vc = Ui.mix(base, Ui.mix(flashCol, 0xFFFFFFFF, 0.4f), flash * 0.7f);
        boolean line = c.showStreak && c.profitShowStreak && !c.streakSeparate;
        float vs = c.profitValueScale;
        int bar = c.profitAccentBar ? Math.max(1, Math.round(c.profitBarWidth)) : 0;
        int valW = (int) (font.width(val) * vs * 1.12f);
        int lineW = line ? streakLine(g, font, c, 0, 0, false) + 18 : 0;
        int w = Math.max(font.width(title), Math.max(valW, lineW)) + bar + 24;
        int h = 8 + 9 + 4 + (int) (9 * vs) + 5 + (line ? 12 : 0) + 6;
        SIZES.put("profit", new int[]{w, h});
        float x = W * c.profitX - w * c.profitScale / 2f, y = H * c.profitY;
        Ui.scaled(g, x, y, c.profitScale, () -> {
            Ui.hudPanel(g, 0, 0, w, h, c.profitBgColor, c.profitBgOpacity, c.profitAccentColor, bar, c.profitBorder, 0.7f, 1f, c.profitTheme, c.profitRainbow);
            int tx = bar + 12;
            g.text(font, title, tx, 7, c.profitTitleColor, true);
            int vy = 7 + 9 + 4;
            Ui.scaled(g, tx, vy - (pop - 1f) * 3f * vs, vs * pop, () -> g.text(font, val, 0, 0, vc, true));
            for (int i = profitFloats.size() - 1; i >= 0; i--) {
                long[] fl = profitFloats.get(i);
                float u = (now - fl[0]) / 1200f;
                if (u >= 1f) { profitFloats.remove(i); continue; }
                String d = (fl[1] >= 0 ? "+" : "-") + "$" + Money.format(Math.abs(fl[1]));
                g.text(font, d, tx + (int) (font.width(val) * vs * pop) + 6, vy + (int) (4 * vs) - (int) (u * 16), Ui.alpha(fl[1] >= 0 ? c.profitGainColor : c.profitLossColor, 1f - u), true);
            }
            if (line) streakLine(g, font, c, tx, vy + (int) (9 * vs) + 5, true);
        });
    }

    /** Win streak as its own HUD (when "Separate HUD" is on). */
    private static void drawStreak(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        int bar = c.streakAccentBar ? 3 : 0;
        int w = streakLine(g, font, c, 0, 0, false) + bar + 30, h = 24;
        SIZES.put("streak", new int[]{w, h});
        float x = W * c.streakX - w * c.streakScale / 2f, y = H * c.streakY;
        Ui.scaled(g, x, y, c.streakScale, () -> {
            Ui.hudPanel(g, 0, 0, w, h, c.streakBgColor, c.streakBgOpacity, c.streakAccentColor, bar, c.streakBorder, 0.7f, 1f, c.streakTheme, c.streakRainbow);
            streakLine(g, font, c, bar + 12, 8, true);
        });
    }

    private static void drawTax(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H, float dt) {
        long now = System.currentTimeMillis();
        if (lastTax == Long.MIN_VALUE) { lastTax = c.taxLost; shownTax = c.taxLost; }
        if (c.taxLost != lastTax) { lastTax = c.taxLost; taxChangedAt = now; }
        shownTax += (c.taxLost - shownTax) * Math.min(1f, dt * 7f);
        long shown = Math.abs(c.taxLost - shownTax) < 1 ? c.taxLost : (long) shownTax;
        long age = now - taxChangedAt;
        float pop = 1f + 0.2f * (1f - Ui.easeOut(age / 380f));
        float flash = 1f - Ui.easeOut(age / 750f);
        String val = shown == 0 ? "$0" : "-$" + Money.format(shown);
        int rb = Ui.rainbow(now / 1200f);
        int base = c.taxHudRainbow ? rb : shown == 0 ? c.taxHudZeroColor : c.taxHudColor;
        int vc = Ui.mix(base, 0xFFFFFFFF, flash * 0.6f);
        int titleCol = c.taxHudRainbow ? Ui.rainbow(now / 1200f + 0.3f) : c.taxHudTitleColor;
        String title = c.taxHudTitle;
        float vs = c.taxHudValueScale;
        int bar = c.taxHudAccentBar ? 3 : 0;
        int w = Math.max(font.width(title), (int) (font.width(val) * vs * 1.1f)) + bar + 24, h = 8 + 9 + 4 + (int) (9 * vs) + 6;
        SIZES.put("tax", new int[]{w, h});
        float x = W * c.taxHudX - w * c.taxHudScale / 2f, y = H * c.taxHudY;
        Ui.scaled(g, x, y, c.taxHudScale, () -> {
            Ui.hudPanel(g, 0, 0, w, h, c.taxHudBgColor, c.taxHudBgOpacity, c.taxHudAccent, bar, c.taxHudBorder, 0.6f, 1f, c.taxHudTheme, c.taxHudRainbow);
            g.text(font, title, bar + 12, 7, titleCol, true);
            Ui.scaled(g, bar + 12, 20 - (pop - 1f) * 3f, vs * pop, () -> g.text(font, val, 0, 0, vc, true));
        });
    }

    private static void drawToast(GuiGraphicsExtractor g, Font f, Cfg c, int W, int H) {
        long now = System.currentTimeMillis();
        if (now >= toastUntil) return;
        float in = Ui.easeBack((now - toastStart) / 400f);
        float out = Ui.clamp((toastUntil - now) / 400f, 0, 1);
        float a = Math.min(Ui.clamp(in, 0, 1), out);
        int w = f.width(toastText) + 28, h = 22;
        SIZES.put("toast", new int[]{w, h});
        float x = W * c.toastX - w * c.toastScale / 2f, y = H * c.toastY + (1 - Ui.clamp(in, 0, 1)) * -20f;
        Ui.scaled(g, x, y, c.toastScale, () -> {
            Ui.hudPanel(g, 0, 0, w, h, c.panelBg, c.toastOpacity, c.panelAccent, 3, true, 0.7f, a, c.toastTheme, false);
            g.text(f, toastText, 14, 7, Ui.alpha(0xFFFFFFFF, a), true);
        });
    }

    private static void drawParticles(GuiGraphicsExtractor g, float dt, int H) {
        for (int i = parts.size() - 1; i >= 0; i--) {
            P p = parts.get(i);
            p.life -= dt;
            if (p.life <= 0 || p.y > H + 20 || p.y < -80) { parts.remove(i); continue; }
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (!p.ember) p.vy += 90f * dt;
            float a = Ui.clamp(p.life / p.max * 1.5f, 0, 1);
            int x = (int) p.x, y = (int) p.y, s = (int) p.size;
            g.fill(x, y, x + s, y + s, Ui.alpha(p.color, a));
        }
    }
}
