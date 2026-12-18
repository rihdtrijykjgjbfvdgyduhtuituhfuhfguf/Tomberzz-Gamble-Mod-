// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.ArrayDeque;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import java.util.Deque;

public final class PaymentPopup
{
    private static final Deque<Alert> QUEUE;
    private static Alert current;
    private static long startMs;
    private static boolean compact;
    private static final Alert SAMPLE;
    
    private PaymentPopup() {
    }
    
    public static void push(final String name, final long amount) {
        final DonutPayConfig c = DonutPayConfig.get();
        Face.prefetch(name);
        final boolean record = c.popupBest > 0L && amount > c.popupBest;
        if (amount > c.popupBest) {
            c.popupBest = amount;
            DonutPayConfig.save();
        }
        PaymentPopup.QUEUE.add(new Alert(name, amount, record));
    }
    
    public static void test() {
        PaymentPopup.QUEUE.add(new Alert("ExamplePlayer", 5000000000L, true));
        Face.prefetch("ExamplePlayer");
    }
    
    public static void test(final long amount) {
        PaymentPopup.QUEUE.add(new Alert("ExamplePlayer", amount, false));
        Face.prefetch("ExamplePlayer");
    }
    
    private static long duration() {
        final long base = Math.max(500L, (long)(DonutPayConfig.get().popupDurationSec * 1000.0f));
        if (PaymentPopup.compact) {
            return Math.max(600L, base / 2L);
        }
        return PaymentPopup.QUEUE.isEmpty() ? base : Math.max(900L, (long)(base * 0.6));
    }
    
    private static float tierScale(final long amount) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1.0f;
        }
        return switch (PopupFx.tier(amount)) {
            case 0 -> 0.92f;
            case 1 -> 1.0f;
            case 2 -> 1.1f;
            default -> 1.2f;
        };
    }
    
    static int[] anchor(final int guiW, final int guiH, final int wpx, final int hpx) {
        final DonutPayConfig c = DonutPayConfig.get();
        final String s;
        final String p = s = ((c.popupPreset == null) ? "custom" : c.popupPreset);
        int n = -1;
        switch (s.hashCode()) {
            case 115029: {
                if (s.equals("top")) {
                    n = 0;
                    break;
                }
                break;
            }
            case -1139167524: {
                if (s.equals("topleft")) {
                    n = 1;
                    break;
                }
                break;
            }
            case -948793881: {
                if (s.equals("topright")) {
                    n = 2;
                    break;
                }
                break;
            }
            case -1364013995: {
                if (s.equals("center")) {
                    n = 3;
                    break;
                }
                break;
            }
            case 103164673: {
                if (s.equals("lower")) {
                    n = 4;
                    break;
                }
                break;
            }
            case -1383228885: {
                if (s.equals("bottom")) {
                    n = 5;
                    break;
                }
                break;
            }
        }
        int x = 0;
        int y = 0;
        switch (n) {
            case 0: {
                x = (guiW - wpx) / 2;
                y = 14;
                break;
            }
            case 1: {
                x = 10;
                y = 14;
                break;
            }
            case 2: {
                x = guiW - wpx - 10;
                y = 14;
                break;
            }
            case 3: {
                x = (guiW - wpx) / 2;
                y = (guiH - hpx) / 2;
                break;
            }
            case 4: {
                x = (guiW - wpx) / 2;
                y = (int)(guiH * 0.7) - hpx / 2;
                break;
            }
            case 5: {
                x = (guiW - wpx) / 2;
                y = guiH - hpx - 40;
                break;
            }
            default: {
                x = (int)(c.popupX * Math.max(0, guiW - wpx));
                y = (int)(c.popupY * Math.max(0, guiH - hpx));
                break;
            }
        }
        return new int[] { Mth.clamp(x, 0, Math.max(0, guiW - wpx)), Mth.clamp(y, 0, Math.max(0, guiH - hpx)) };
    }
    
    public static void render(final GuiGraphicsExtractor g, final DeltaTracker dt) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        final DonutPayConfig c = DonutPayConfig.get();
        final long now = System.currentTimeMillis();
        final int gw = g.guiWidth();
        final int gh = g.guiHeight();
        if (PaymentPopup.current != null && now - PaymentPopup.startMs >= duration()) {
            PaymentPopup.current = null;
        }
        boolean started = false;
        if (PaymentPopup.current == null) {
            final Alert next = PaymentPopup.QUEUE.poll();
            if (next != null) {
                PaymentPopup.current = next;
                PaymentPopup.startMs = now;
                PaymentPopup.compact = !PaymentPopup.QUEUE.isEmpty();
                started = true;
                if (c.soundEnabled && (!PaymentPopup.compact || c.soundForQueued)) {
                    Sounds.playPopup();
                }
            }
        }
        PopupFx.renderBack(g, gw, gh, now);
        if (PaymentPopup.current != null) {
            final long t = now - PaymentPopup.startMs;
            final long dur = duration();
            final int[] sz = size(mc.font, PaymentPopup.current, PaymentPopup.compact);
            final float sc = c.popupScale * tierScale(PaymentPopup.current.amount());
            final int wpx = (int)(sz[0] * sc);
            final int hpx = (int)(sz[1] * sc);
            final int[] pos = anchor(gw, gh, wpx, hpx);
            final int px = pos[0];
            final int py = pos[1];
            if (started && !PaymentPopup.compact) {
                final int accent = c.popupRainbow ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.popupBorderColor);
                PopupFx.trigger(PaymentPopup.current.amount(), gw, gh, px + wpx / 2.0f, py + hpx / 2.0f, accent);
            }
            final long inMs = Math.max(1, c.popupAnimInMs);
            final long outMs = "cut".equals(c.popupAnimOut) ? 0L : Math.min(Math.max(1, c.popupAnimOutMs), dur / 2L);
            float show = 1.0f;
            float leave = 1.0f;
            if (t < inMs) {
                show = ("bounce".equals(c.popupAnim) ? (Ui.easeOutBack(t / (float)inMs) * 1.0f) : Ui.easeOutBack(t / (float)inMs));
            }
            if (outMs > 0L && t > dur - outMs) {
                leave = Mth.clamp((dur - t) / (float)outMs, 0.0f, 1.0f);
            }
            float s = 1.0f;
            float dx = 0.0f;
            float dy = 0.0f;
            float rot = 0.0f;
            float alpha = Mth.clamp(show, 0.0f, 1.0f);
            final String s2 = (c.popupAnim == null) ? "pop" : c.popupAnim;
            switch (s2) {
                case "slide": {
                    dy = -(1.0f - show) * (py + hpx + 12);
                    alpha = Mth.clamp(show * 1.6f, 0.0f, 1.0f);
                    break;
                }
                case "side": {
                    dx = -(1.0f - show) * (px + wpx + 12);
                    alpha = Mth.clamp(show * 1.6f, 0.0f, 1.0f);
                    break;
                }
                case "right": {
                    dx = (1.0f - show) * (gw - px + 12);
                    alpha = Mth.clamp(show * 1.6f, 0.0f, 1.0f);
                    break;
                }
                case "rise": {
                    dy = (1.0f - show) * (gh - py + 12);
                    alpha = Mth.clamp(show * 1.6f, 0.0f, 1.0f);
                    break;
                }
                case "zoom": {
                    s = 1.0f + 0.7f * (1.0f - show);
                    break;
                }
                case "spin": {
                    s = 0.4f + 0.6f * show;
                    rot = (1.0f - show) * 6.28f;
                    break;
                }
                case "drop": {
                    dy = -(1.0f - show) * 80.0f;
                    alpha = Mth.clamp(show * 2.0f, 0.0f, 1.0f);
                    break;
                }
                case "bounce": {
                    s = 0.3f + 0.7f * show;
                    break;
                }
                case "fade": {
                    break;
                }
                default: {
                    s = 0.55f + 0.45f * show;
                    break;
                }
            }
            if (leave < 1.0f) {
                final float e = 1.0f - leave;
                final String s3 = (c.popupAnimOut == null) ? "fade" : c.popupAnimOut;
                switch (s3) {
                    case "shrink": {
                        s *= 0.4f + 0.6f * leave;
                        alpha *= leave;
                        break;
                    }
                    case "up": {
                        dy -= e * 40.0f;
                        alpha *= leave;
                        break;
                    }
                    case "zoomout": {
                        s *= 1.0f + e * 0.5f;
                        alpha *= leave;
                        break;
                    }
                    case "explode": {
                        s *= 1.0f + e * 1.0f;
                        alpha *= leave * leave;
                        break;
                    }
                    default: {
                        alpha *= leave;
                        break;
                    }
                }
            }
            final String s4 = (c.popupIdle == null) ? "none" : c.popupIdle;
            switch (s4) {
                case "float": {
                    dy += (float)Math.sin(t / 350.0) * 2.5f;
                    break;
                }
                case "shake": {
                    dx += (float)Math.sin(t / 35.0) * 1.2f;
                    break;
                }
                case "pulse": {
                    s *= 1.0f + 0.035f * (float)Math.sin(t / 180.0);
                    break;
                }
                case "wiggle": {
                    rot += (float)Math.sin(t / 200.0) * 0.05f;
                    break;
                }
            }
            final float[] sh = PopupFx.shake(now);
            dx += sh[0];
            dy += sh[1];
            final float remain = 1.0f - t / (float)dur;
            g.pose().pushMatrix();
            g.pose().translate(px + wpx / 2.0f + dx, py + hpx / 2.0f + dy);
            if (rot != 0.0f) {
                g.pose().rotate(rot);
            }
            g.pose().scale(sc * s, sc * s);
            g.pose().translate(-sz[0] / 2.0f, -sz[1] / 2.0f);
            drawPanel(g, mc.font, PaymentPopup.current, PaymentPopup.compact, t, now, Mth.clamp(alpha, 0.0f, 1.0f), remain);
            g.pose().popMatrix();
        }
        PopupFx.renderFront(g, mc.font, gw, gh, now);
    }
    
    static int[] previewRect(final Minecraft mc, final int guiW, final int guiH) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(mc.font, PaymentPopup.SAMPLE, false);
        final float sc = c.popupScale * tierScale(PaymentPopup.SAMPLE.amount());
        final int wpx = (int)(sz[0] * sc);
        final int hpx = (int)(sz[1] * sc);
        final int[] pos = anchor(guiW, guiH, wpx, hpx);
        return new int[] { pos[0], pos[1], wpx, hpx };
    }
    
    static void drawPreview(final GuiGraphicsExtractor g, final Minecraft mc) {
        final int[] r = previewRect(mc, g.guiWidth(), g.guiHeight());
        final float s = DonutPayConfig.get().popupScale * tierScale(PaymentPopup.SAMPLE.amount());
        final long now = System.currentTimeMillis();
        final long t = now % 2400L;
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(s, s);
        drawPanel(g, mc.font, PaymentPopup.SAMPLE, false, t, now, 1.0f, 1.0f - t / 2400.0f);
        g.pose().popMatrix();
    }
    
    static void moveTo(final int px, final int py, final int guiW, final int guiH, final int wpx, final int hpx) {
        final DonutPayConfig c = DonutPayConfig.get();
        c.popupPreset = "custom";
        c.popupX = Mth.clamp(px / (double)Math.max(1, guiW - wpx), 0.0, 1.0);
        c.popupY = Mth.clamp(py / (double)Math.max(1, guiH - hpx), 0.0, 1.0);
    }
    
    private static String shortName(final String name) {
        return (name.length() > 18) ? name.substring(0, 17) : name;
    }
    
    private static String amountText(final long amount) {
        return (DonutPayConfig.get().popupShowPlus ? "+" : "") + "$" + Money.format(amount);
    }
    
    private static String nameLine(final Alert a) {
        final DonutPayConfig c = DonutPayConfig.get();
        String n = shortName(a.name());
        if (c.popupMessageOn && c.popupMessageText != null && !c.popupMessageText.isBlank()) {
            n = n + " " + c.popupMessageText;
        }
        return n;
    }
    
    private static boolean banner() {
        return "banner".equals(DonutPayConfig.get().popupStyle);
    }
    
    static int[] size(final Font font, final Alert a, final boolean compact) {
        final DonutPayConfig c = DonutPayConfig.get();
        final String amt = amountText(a.amount());
        final String name = nameLine(a);
        final int fs = Mth.clamp(c.popupFaceSize, 12, 40);
        final int left = c.popupShowFace ? (compact ? 19 : (fs + 9)) : 6;
        if (compact) {
            final int w = left + Gfx.width(font, shortName(a.name()), 1.0f) + 10 + Gfx.width(font, amt, 1.0f) + 5;
            return new int[] { Mth.clamp(w, 90, 200), 16 };
        }
        final float ns = 0.9f * c.popupNameScale;
        final float as = 1.2f * c.popupAmountScale;
        final int titleH = c.popupTitleOn ? 10 : 0;
        int textW = Math.max(Gfx.width(font, name, ns), Gfx.width(font, amt, as * 1.07f));
        if (c.popupTitleOn) {
            textW = Math.max(textW, Gfx.width(font, c.popupTitleText, 0.7f) - 0);
        }
        final int w2 = Math.max(banner() ? 150 : 96, left + textW + 10);
        final int nameY = 5 + titleH;
        final int amtY = nameY + Math.round(9.0f * ns) + 1;
        final int h = Math.max((c.popupShowFace ? (fs + 8) : 0) + titleH, amtY + Math.round(9.0f * as * 1.07f) + 5);
        return new int[] { w2, Math.max(30, h) };
    }
    
    private static void txt(final GuiGraphicsExtractor g, final Font font, final String s, final int x, final int y, final float sc, final int rgb, final float alpha) {
        final DonutPayConfig c = DonutPayConfig.get();
        if (c.popupBold) {
            Gfx.text(g, font, s, x + 1, y, sc, rgb, alpha, false);
        }
        Gfx.text(g, font, s, x, y, sc, rgb, alpha, c.popupTextShadow);
    }
    
    static void drawPanel(final GuiGraphicsExtractor g, final Font font, final Alert a, final boolean compact, final long t, final long now, final float alpha, final float remain) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(font, a, compact);
        final int w = sz[0];
        final int h = sz[1];
        final int bg = DonutPayConfig.rgb(c.popupBgColor);
        final int bg2 = DonutPayConfig.rgb(c.popupBgColor2);
        final boolean tier3 = c.popupTiers && PopupFx.tier(a.amount()) >= 3;
        final int border = (c.popupRainbow || tier3) ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.popupBorderColor);
        final int bw = Mth.clamp(c.popupBorderWidth, 1, 3);
        final String style = (c.popupStyle == null) ? "classic" : c.popupStyle;
        final float bgOp = c.popupBgOpacity / 100.0f;
        if (c.popupGlow && c.popupGlowStrength > 0 && !style.equals("minimal")) {
            final float gs = c.popupGlowStrength / 100.0f * (style.equals("neon") ? 1.8f : 1.0f);
            final float pulse = 0.8f + 0.2f * (float)Math.sin(t / 130.0);
            int i;
            for (int layers = i = (style.equals("neon") ? 6 : 3); i >= 1; --i) {
                Gfx.rounded(g, -i, -i, w + 2 * i, h + 2 * i, Gfx.argb(alpha * 0.07f * (layers + 1 - i) * gs * pulse * 3.0f / layers, border));
            }
        }
        final String s = style;
        switch (s) {
            case "neon": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                Gfx.rounded(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * Math.max(bgOp, 0.85f), Gfx.shade(bg, -70)));
                break;
            }
            case "glass": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha * 0.35f, 16777215));
                Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(alpha * bgOp * 0.55f, Gfx.shade(bg, 25)));
                g.fill(2, 1, w - 2, 2, Gfx.argb(alpha * 0.45f, 16777215));
                break;
            }
            case "minimal": {
                g.fill(0, h - 1, w, h, Gfx.argb(alpha * 0.8f, border));
                g.fill(0, 0, w, h - 1, Gfx.argb(alpha * bgOp * 0.25f, bg));
                break;
            }
            case "banner": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                final int top = c.popupBgGradient ? bg2 : bg;
                Gfx.vgradient(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, top), Gfx.argb(alpha * bgOp, bg));
                g.fill(bw, bw, bw + 4, h - bw, Gfx.argb(alpha, border));
                break;
            }
            default: {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                if (c.popupBgGradient) {
                    Gfx.vgradient(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, bg2), Gfx.argb(alpha * bgOp, bg));
                    break;
                }
                Gfx.rounded(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, bg));
                break;
            }
        }
        if (c.popupShine && !compact && !style.equals("minimal")) {
            final int sx = (int)(t % 900L / 900.0f * (w + 20)) - 10;
            final int l = Math.max(sx, bw);
            final int r = Math.min(sx + 8, w - bw);
            if (l < r) {
                g.fill(l, bw, r, h - bw, Gfx.argb(alpha * 0.12f, 16777215));
            }
        }
        int textX = 6;
        if (c.popupShowFace) {
            final int fs = compact ? 12 : Mth.clamp(c.popupFaceSize, 12, 40);
            final int fx = compact ? 3 : 4;
            int fy = (h - fs) / 2;
            if (c.popupFaceBounce && !compact) {
                fy += (int)Math.round(Math.sin(t / 150.0) * 1.5);
            }
            if (c.popupFaceBorder) {
                g.fill(fx - 1, fy - 1, fx + fs + 1, fy + fs + 1, Gfx.argb(alpha, border));
            }
            Face.draw(g, a.name(), fx, fy, fs);
            if (alpha < 1.0f) {
                g.fill(fx - 1, fy - 1, fx + fs + 1, fy + fs + 1, Gfx.argb(1.0f - alpha, bg));
            }
            textX = fx + fs + 5;
        }
        final int nameRgb = DonutPayConfig.rgb(c.popupNameColor);
        final int amtRgb = c.popupAmountRainbow ? Gfx.rainbow(now, 0.2f) : DonutPayConfig.rgb(c.popupAmountColor);
        final float cu = c.popupCountUp ? Ui.easeOut(t / 600.0f) : 1.0f;
        final String amt = amountText(Math.round(a.amount() * (double)cu));
        if (compact) {
            final String name = shortName(a.name());
            txt(g, font, name, textX, 4, 1.0f, nameRgb, alpha);
            txt(g, font, amt, w - Gfx.width(font, amt, 1.0f) - 5, 4, 1.0f, amtRgb, alpha);
        }
        else {
            final float ns = 0.9f * c.popupNameScale;
            float as = 1.2f * c.popupAmountScale;
            if (c.popupAmountPulse) {
                as *= 1.0f + 0.06f * (float)Math.sin(t / 110.0);
            }
            final int titleH = c.popupTitleOn ? 10 : 0;
            if (c.popupTitleOn) {
                final int tw = Gfx.width(font, c.popupTitleText, 0.7f);
                txt(g, font, c.popupTitleText, (w - tw) / 2, 4, 0.7f, DonutPayConfig.rgb(c.popupTitleColor), alpha);
            }
            final int nameY = 5 + titleH;
            final int amtY = nameY + Math.round(9.0f * ns) + 1;
            txt(g, font, nameLine(a), textX, nameY, ns, nameRgb, alpha);
            txt(g, font, amt, textX, amtY, as, amtRgb, alpha);
            if (c.popupRecordTag && a.record()) {
                final String rt = (c.popupRecordText == null) ? "NEW RECORD!" : c.popupRecordText;
                final int rw = Gfx.width(font, rt, 0.7f) + 6;
                final int rx = w - rw - 3;
                final int ry = -4;
                final int rc = DonutPayConfig.rgb(c.popupRecordColor);
                final float blink = 0.75f + 0.25f * (float)Math.sin(t / 120.0);
                Gfx.rounded(g, rx, ry, rw, 9, Gfx.argb(alpha * blink, rc));
                Gfx.text(g, font, rt, rx + 3, ry + 1, 0.7f, 16777215, alpha, true);
            }
        }
        if (c.popupTimerBar && !style.equals("minimal")) {
            final int bx = bw + 1;
            final int by = h - bw - 2;
            final int full = w - 2 * bw - 2;
            g.fill(bx, by, bx + (int)(full * Mth.clamp(remain, 0.0f, 1.0f)), by + 1, Gfx.argb(alpha * 0.9f, DonutPayConfig.rgb(c.popupBarColor)));
        }
        if (c.popupSparkles && !compact) {
            final int[] cols = { 16766720, 8191802, 16753920, 16777215 };
            int n = Mth.clamp(c.popupSparkleCount, 1, 24);
            if (tier3) {
                n = Math.min(40, n * 2);
            }
            for (int j = 0; j < n; ++j) {
                final float life = (t * 0.0016f + j * 0.37f) % 1.0f;
                final double ang = j * 2.4;
                final int px = (int)(w / 2.0f + Math.cos(ang) * (w / 2.0f + life * 14.0f));
                final int py = (int)(h / 2.0f + Math.sin(ang) * (h / 2.0f + life * 10.0f));
                g.fill(px, py, px + 2, py + 2, Gfx.argb(alpha * (1.0f - life), cols[j % cols.length]));
            }
        }
    }
    
    static {
        QUEUE = new ArrayDeque<Alert>();
        SAMPLE = new Alert("ExamplePlayer", 5000000000L, true);
    }
    
    record Alert(String name, long amount, boolean record) {}
}
