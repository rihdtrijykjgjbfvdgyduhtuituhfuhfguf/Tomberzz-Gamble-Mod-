package com.tomberzz.gamble;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The big animated "payment received" card. */
public final class PaymentPopup {
    private static final Random R = new Random();

    private static final class Alert {
        String name;
        long amount, start, dur;
        boolean record;
    }

    private static final class Lay {
        int w, h, avatar, pad = 12, gap;
        boolean title, msg, record;
        String msgText, fullAmt;
        int nameW, msgW, amtW;
    }

    private static Alert cur;
    private static final ArrayDeque<Alert> queue = new ArrayDeque<>();

    private PaymentPopup() {}

    /** True while a popup, a queued popup or its screen effects are still playing. */
    public static boolean busy() { return cur != null || !queue.isEmpty() || PopupFx.active(); }

    public static void clear() { cur = null; queue.clear(); PopupFx.clear(); }

    public static void add(String name, long amount) {
        Cfg c = Cfg.I;
        if (!c.popupEnabled || amount < c.popupMin) return;
        push(name, amount, false);
    }

    public static void test(long amount) { push("Tomberzz", amount, true); }

    private static void push(String name, long amount, boolean test) {
        Cfg c = Cfg.I;
        Alert a = new Alert();
        a.name = name;
        a.amount = amount;
        a.record = amount > c.popupBest;
        if (a.record && !test) { c.popupBest = amount; Cfg.save(); }
        if (cur == null) begin(a, false);
        else if (queue.size() < 20) { queue.add(a); Sounds.popup(true); }
    }

    public static float[] fracs(Cfg c) {
        return switch (c.popupPreset) {
            case "center" -> new float[]{0.5f, 0.38f};
            case "bottom" -> new float[]{0.5f, 0.70f};
            case "topleft" -> new float[]{0.2f, 0.06f};
            case "topright" -> new float[]{0.8f, 0.06f};
            case "custom" -> new float[]{c.popupX, c.popupY};
            default -> new float[]{0.5f, 0.06f};
        };
    }

    private static float[] anchor(Cfg c, int W, int H) {
        float[] f = fracs(c);
        return new float[]{W * f[0], H * f[1]};
    }

    private static void begin(Alert a, boolean queued) {
        Cfg c = Cfg.I;
        Minecraft mc = Minecraft.getInstance();
        int W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        a.start = System.currentTimeMillis();
        float dur = c.popupSeconds * 1000f;
        if (c.popupCompactQueued && !queue.isEmpty()) dur *= 0.6f;
        a.dur = (long) Math.max(1500f, dur);
        cur = a;
        float[] an = anchor(c, W, H);
        float factor = 1f;
        if (c.popupTiers) factor = Ui.clamp(1f + (float) Math.log10(Math.max(1.0, a.amount / (double) Math.max(1L, c.popupMin))), 1f, 3f);
        PopupFx.trigger(a.amount, factor, a.dur, W, H, an[0], an[1] + 40 * c.popupScale);
        Sounds.popup(queued);
    }

    private static Lay measure(Font font, Alert a, Cfg c) {
        Lay l = new Lay();
        l.title = c.popupTitleOn && !c.popupTitleText.isEmpty();
        l.msg = c.popupMessageOn && !c.popupMessageText.isEmpty();
        l.record = a.record && c.popupRecordTag;
        l.msgText = " " + c.popupMessageText;
        l.fullAmt = (c.popupShowPlus ? "+" : "") + "$" + Money.format(a.amount);
        l.nameW = (int) (font.width(a.name) * c.popupNameScale);
        l.msgW = l.msg ? (int) (font.width(l.msgText) * c.popupNameScale * 0.85f) : 0;
        l.amtW = (int) (font.width(l.fullAmt) * c.popupAmountScale);
        l.avatar = c.popupShowFace ? (int) (34 * c.popupFaceSize) : 0;
        l.gap = l.avatar > 0 ? 10 : 0;
        int textW = Math.max(l.nameW + l.msgW, l.amtW);
        if (l.title) textW = Math.max(textW, (int) (font.width(c.popupTitleText) * 0.9f));
        l.w = Math.max(150, l.pad * 2 + l.avatar + l.gap + textW);
        l.h = l.pad * 2 + (l.title ? 12 : 0) + (int) (9 * c.popupNameScale) + 4 + (int) (9 * c.popupAmountScale)
                + (l.record ? 12 : 0) + (c.popupTimerBar ? 6 : 0);
        l.h = Math.max(l.h, l.avatar + l.pad * 2 + (l.title ? 12 : 0));
        return l;
    }

    public static void render(GuiGraphicsExtractor g, Font font, int W, int H, float dt) {
        PopupFx.render(g, font, W, H, dt, true);
        draw(g, font, W, H);
        PopupFx.render(g, font, W, H, dt, false);
    }

    private static void draw(GuiGraphicsExtractor g, Font font, int W, int H) {
        if (cur == null && !queue.isEmpty()) begin(queue.poll(), true);
        if (cur == null) return;
        Cfg c = Cfg.I;
        Alert a = cur;
        long now = System.currentTimeMillis();
        long t = now - a.start;
        if (t >= a.dur) { cur = null; return; }

        float inP = Ui.clamp(t / Math.max(1f, c.popupInMs), 0, 1);
        float outP = Ui.clamp((a.dur - t) / Math.max(1f, c.popupOutMs), 0, 1);
        float alpha = 1f, scale = 1f, dx = 0, dy = 0;
        switch (c.popupAnimIn) {
            case "slide" -> { float e = Ui.easeOut(inP); dy = (1 - e) * -80; alpha = e; }
            case "drop" -> { float e = Ui.bounceOut(inP); dy = (1 - e) * -170; alpha = Math.min(1f, inP * 4f); }
            case "zoom" -> { float e = Ui.easeOut(inP); scale = 2.4f - 1.4f * e; alpha = e; }
            case "fade" -> alpha = inP;
            case "bounce" -> { scale = Ui.easeBack(inP) * (1f + 0.04f * (float) Math.sin(inP * 18) * (1 - inP)); alpha = Math.min(1f, inP * 3f); }
            default -> { scale = Ui.easeBack(inP); alpha = Math.min(1f, inP * 3f); }
        }
        if (outP < 1f) {
            switch (c.popupAnimOut) {
                case "fade" -> alpha *= outP;
                case "slide" -> { dy += (1 - outP) * -70; alpha *= outP; }
                case "shrink" -> { scale *= Math.max(0.01f, outP); alpha *= outP; }
                default -> { }
            }
        }
        switch (c.popupIdle) {
            case "float" -> dy += 3f * (float) Math.sin(now / 350.0);
            case "pulse" -> scale *= 1f + 0.02f * (float) Math.sin(now / 250.0);
            case "wobble" -> dx += 3f * (float) Math.sin(now / 300.0);
            default -> { }
        }
        if (c.popupShake && t < 450) {
            float k = 1f - t / 450f;
            dx += (R.nextFloat() - 0.5f) * 10f * k;
            dy += (R.nextFloat() - 0.5f) * 10f * k;
        }
        if (alpha < 0.02f) return;

        Lay l = measure(font, a, c);
        Fx.SIZES.put("popup", new int[]{l.w, l.h});
        float[] an = anchor(c, W, H);
        float s = c.popupScale * Math.max(0.01f, scale);
        float cx = an[0] + dx, cy = an[1] + l.h * c.popupScale / 2f + dy;
        final float fa = alpha;
        Ui.scaled(g, cx, cy, s, () -> drawCard(g, font, a, l, t, fa, c));
    }

    private static void drawCard(GuiGraphicsExtractor g, Font font, Alert a, Lay l, long t, float alpha, Cfg c) {
        long now = System.currentTimeMillis();
        int w = l.w, h = l.h, x0 = -w / 2, y0 = -h / 2;
        String style = c.popupStyle;
        boolean themed = style.equals("theme");
        int border = c.popupRainbow ? Ui.rainbow(now / 1500f) : themed ? ThemeBg.accent() : c.popupBorderColor;

        if (c.popupGlow) {
            float gs = c.popupGlowStrength * (style.equals("neon") ? 1.6f : 1f) * (style.equals("minimal") ? 0.3f : 1f);
            Ui.glow(g, x0, y0, w, h, border, 5, Math.min(2f, gs) * alpha);
        }
        int bw = Math.max(1, Math.round(c.popupBorderWidth));
        if (themed) {
            int top = ThemeBg.bright(c.uiBgTop), bot = ThemeBg.bright(c.uiBgBottom);
            float bo = Math.min(1f, c.popupBgOpacity) * alpha;
            Ui.roundGrad(g, x0, y0, w, h, 4, Ui.alpha(top, bo), Ui.alpha(bot, bo));
            Ui.roundRect(g, x0 + 1, y0 + 1, w - 2, Math.max(4, h / 3), 3, Ui.alpha(0xFFFFFFFF, 0.06f * alpha));
            if (c.uiRainbowLine) {
                for (int i = 0; i < w - 8; i += 2)
                    g.fill(x0 + 4 + i, y0 + 2, x0 + 6 + i, y0 + 4, Ui.alpha(Ui.rainbow(now / 5000f + i / (float) w), 0.9f * alpha));
            }
            for (int i = 0; i < 12; i++) {
                double ph = i * 2.399;
                int sx = x0 + 6 + (int) (Math.abs(Math.sin(ph * 3.1)) * (w - 12));
                int sy = y0 + 6 + (int) (Math.abs(Math.cos(ph * 1.7)) * (h - 12));
                int sc = Ui.alpha(0xFFFFF2B0, (0.25f + 0.75f * (0.5f + 0.5f * (float) Math.sin(now / 300.0 + i))) * alpha);
                g.fill(sx - 1, sy, sx + 2, sy + 1, sc);
                g.fill(sx, sy - 1, sx + 1, sy + 2, sc);
            }
            for (int i = 0; i < bw; i++) Ui.roundRing(g, x0 + i, y0 + i, w - i * 2, h - i * 2, Math.max(1, 4 - i), Ui.alpha(border, alpha));
        } else {
            int bg = Ui.alpha(c.popupBgColor, c.popupBgOpacity * alpha * (style.equals("minimal") ? 0.7f : 1f));
            if (style.equals("gradient") || (style.equals("classic") && c.popupBgGradient)) {
                Ui.vgrad(g, x0 + 1, y0 + 1, w - 2, h - 2, Ui.alpha(c.popupBgColor, c.popupBgOpacity * alpha), Ui.alpha(c.popupBgColor2, c.popupBgOpacity * alpha));
            } else if (style.equals("neon")) {
                Ui.rrect(g, x0, y0, w, h, Ui.alpha(0xFF05050A, 0.94f * alpha));
            } else {
                Ui.rrect(g, x0, y0, w, h, bg);
            }
            if (style.equals("minimal")) {
                g.fill(x0, y0, x0 + 3, y0 + h, Ui.alpha(border, alpha));
                g.fill(x0, y0 + h - 1, x0 + w, y0 + h, Ui.alpha(border, alpha * 0.6f));
            } else {
                for (int i = 0; i < bw; i++) Ui.outline(g, x0 + i, y0 + i, w - i * 2, h - i * 2, Ui.alpha(border, alpha));
            }
        }
        if (c.popupShine) Ui.shine(g, x0 + 1, y0 + 1, w - 2, h - 2, (now % 2600) / 2600f, 0.14f * alpha);

        int cy = y0 + l.pad;
        if (l.title) {
            int tw = (int) (font.width(c.popupTitleText) * 0.9f);
            final int ty = cy - 2;
            Ui.scaled(g, -tw / 2f, ty, 0.9f, () -> g.text(font, c.popupTitleText, 0, 0, Ui.alpha(c.popupTitleColor, alpha), c.popupTextShadow));
            cy += 12;
        }
        int tx = x0 + l.pad;
        if (l.avatar > 0) {
            float bounce = c.popupFaceBounce ? -Math.abs((float) Math.sin(t / 280.0)) * 4f : 0f;
            int ay = (int) (y0 + (h - l.avatar) / 2f + (l.title ? 5 : 0) + bounce);
            if (alpha >= 0.3f) Avatar.draw(g, a.name, tx, ay, l.avatar);
            Ui.outline(g, tx - 1, ay - 1, l.avatar + 2, l.avatar + 2, Ui.alpha(border, alpha));
            tx += l.avatar + l.gap;
        }

        final int nameX = tx, nameY = cy;
        Ui.scaled(g, nameX, nameY, c.popupNameScale, () -> g.text(font, a.name, 0, 0, Ui.alpha(c.popupNameColor, alpha), c.popupTextShadow));
        if (l.msg) {
            Ui.scaled(g, nameX + l.nameW, nameY + 1, c.popupNameScale * 0.85f,
                    () -> g.text(font, l.msgText, 0, 0, Ui.alpha(0xFFCCCCDD, alpha), c.popupTextShadow));
        }
        long shown = c.popupCountUp ? (long) (a.amount * Ui.easeOut(Ui.clamp(t / 1400f, 0, 1))) : a.amount;
        String amt = (c.popupShowPlus ? "+" : "") + "$" + Money.format(shown);
        int amtCol = c.popupAmountRainbow ? Ui.rainbow(now / 700f) : c.popupAmountColor;
        float as = c.popupAmountScale * (c.popupAmountPulse ? 1f + 0.04f * (float) Math.sin(now / 160.0) : 1f);
        int ay2 = cy + (int) (9 * c.popupNameScale) + 4;
        final float fas = as;
        Ui.scaled(g, tx, ay2 - (fas - c.popupAmountScale) * 4f, fas, () -> g.text(font, amt, 0, 0, Ui.alpha(amtCol, alpha), c.popupTextShadow));
        if (l.record) {
            int ry = ay2 + (int) (9 * c.popupAmountScale) + 3;
            float pulse = 0.6f + 0.4f * (float) Math.sin(now / 140.0);
            g.text(font, c.popupRecordText, tx, ry, Ui.alpha(c.popupRecordColor, alpha * pulse), true);
        }
        if (c.popupTimerBar) {
            float frac = 1f - Ui.clamp(t / (float) a.dur, 0, 1);
            g.fill(x0 + 4, y0 + h - 5, x0 + w - 4, y0 + h - 3, Ui.alpha(0xFF000000, 0.45f * alpha));
            g.fill(x0 + 4, y0 + h - 5, x0 + 4 + (int) ((w - 8) * frac), y0 + h - 3, Ui.alpha(c.popupBarColor, alpha));
        }
        if (c.popupSparkles) {
            int n = Math.round(c.popupSparkleCount);
            for (int i = 0; i < n; i++) {
                double ph = i * 2.399 + now / 1800.0;
                float rx = (float) Math.cos(ph) * (w / 2f + 10 + 6 * (float) Math.sin(ph * 3));
                float ry = (float) Math.sin(ph) * (h / 2f + 8 + 4 * (float) Math.cos(ph * 2));
                float sa = (0.5f + 0.5f * (float) Math.sin(now / 200.0 + i)) * alpha;
                int sx = (int) rx, sy = (int) ry, col = Ui.alpha(0xFFFFF2B0, sa);
                g.fill(sx - 1, sy, sx + 2, sy + 1, col);
                g.fill(sx, sy - 1, sx + 1, sy + 2, col);
            }
        }
    }
}
