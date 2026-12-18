// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

public final class TaxHud
{
    private TaxHud() {
    }
    
    static boolean visible() {
        final DonutPayConfig c = DonutPayConfig.get();
        return c.taxTrack && c.taxHud;
    }
    
    private static String value() {
        return "-$" + Money.format(ProfitTracker.getTaxLost());
    }
    
    private static String title() {
        final DonutPayConfig c = DonutPayConfig.get();
        String t = (c.taxHudTitleText == null || c.taxHudTitleText.isBlank()) ? "TAX LOST" : c.taxHudTitleText;
        if (c.taxHudShowPaused && !ProfitTracker.isTracking()) {
            t += " - PAUSED";
        }
        return t;
    }
    
    static int[] size(final Font font) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int left = c.taxHudAccentBar ? 9 : 6;
        return new int[] { left + Math.max(Gfx.width(font, title(), 0.75f), Gfx.width(font, value(), 1.4f)) + 7, 34 };
    }
    
    static int[] rect(final Minecraft mc, final int guiW, final int guiH) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(mc.font);
        final int wpx = (int)Math.ceil(sz[0] * c.taxHudScale);
        final int hpx = (int)Math.ceil(sz[1] * c.taxHudScale);
        int x;
        int y;
        if (c.taxHudAutoPos) {
            final int[] pr = ProfitHud.rect(mc, guiW, guiH);
            int bottom = pr[1] + pr[3];
            if (StreakHud.separate()) {
                final int[] sr = StreakHud.rect(mc, guiW, guiH);
                bottom = Math.max(bottom, sr[1] + sr[3]);
            }
            x = guiW - wpx - 3;
            y = bottom + 4;
        }
        else {
            x = (int)(c.taxHudX * Math.max(0, guiW - wpx));
            y = (int)(c.taxHudY * Math.max(0, guiH - hpx));
        }
        return new int[] { x, Mth.clamp(y, 0, Math.max(0, guiH - hpx)), wpx, hpx };
    }
    
    static void moveTo(final int px, final int py, final int guiW, final int guiH, final int wpx, final int hpx) {
        final DonutPayConfig c = DonutPayConfig.get();
        c.taxHudAutoPos = false;
        c.taxHudX = Mth.clamp(px / (double)Math.max(1, guiW - wpx), 0.0, 1.0);
        c.taxHudY = Mth.clamp(py / (double)Math.max(1, guiH - hpx), 0.0, 1.0);
    }
    
    public static void render(final GuiGraphicsExtractor g, final DeltaTracker dt) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !visible()) {
            return;
        }
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        drawAt(g, mc.font, rect(mc, g.guiWidth(), g.guiHeight()));
    }
    
    static void drawAt(final GuiGraphicsExtractor g, final Font font, final int[] r) {
        final DonutPayConfig c = DonutPayConfig.get();
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(c.taxHudScale, c.taxHudScale);
        final int[] sz = size(font);
        final int w = sz[0];
        final int h = sz[1];
        final int accent = c.taxHudRainbow ? Gfx.rainbow(System.currentTimeMillis(), 0.0f) : DonutPayConfig.rgb(c.taxHudAccent);
        final int bg = DonutPayConfig.rgb(c.taxHudBgColor);
        final float opacity = c.taxHudBgOpacity / 100.0f;
        if (c.taxHudBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.taxHudAccentBar ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 16777215));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        }
        else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.taxHudAccentBar) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        final int left = c.taxHudAccentBar ? 9 : 6;
        final boolean zero = ProfitTracker.getTaxLost() == 0L;
        final int valueRgb = c.taxHudRainbow ? Gfx.rainbow(System.currentTimeMillis(), 0.3f) : (zero ? DonutPayConfig.rgb(c.taxHudZeroColor) : DonutPayConfig.rgb(c.taxHudColor));
        Gfx.text(g, font, title(), left, 6, 0.75f, DonutPayConfig.rgb(c.taxHudTitleColor), 1.0f, true);
        Gfx.text(g, font, value(), left, 16, 1.4f, valueRgb, 1.0f, true);
        g.pose().popMatrix();
    }
}
