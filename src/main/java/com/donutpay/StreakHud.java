// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class StreakHud
{
    private StreakHud() {
    }
    
    static void drawLine(final GuiGraphicsExtractor g, final Font font, final int centerX, final int y, final float scale) {
        final DonutPayConfig c = DonutPayConfig.get();
        final String label = "Win streak: ";
        final String num = Integer.toString(ProfitTracker.getStreak());
        final float pop = Mth.clamp(1.0f - (System.currentTimeMillis() - ProfitTracker.streakChangedMs()) / 450.0f, 0.0f, 1.0f);
        final int total = Gfx.width(font, label, scale) + Gfx.width(font, num, scale);
        final int x = centerX - total / 2;
        Gfx.text(g, font, label, x, y, scale, DonutPayConfig.rgb(c.streakLabelColor), 1.0f, true);
        final int nx = x + Gfx.width(font, label, scale);
        final int numRgb = Gfx.lerp(DonutPayConfig.rgb(c.streakNumColor), 16777215, pop) & 0xFFFFFF;
        Gfx.text(g, font, num, nx, y - (int)(pop * 2.0f), scale * (1.0f + 0.35f * pop), numRgb, 1.0f, true);
    }
    
    static boolean separate() {
        final DonutPayConfig c = DonutPayConfig.get();
        return c.streakEnabled && c.streakSeparate;
    }
    
    static int[] size(final Font font) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int left = c.streakAccentBar ? 9 : 6;
        final int textW = Math.max(Gfx.width(font, "WIN STREAK", 0.75f), Gfx.width(font, Integer.toString(ProfitTracker.getStreak()), 1.89f));
        return new int[] { left + textW + 7, 34 };
    }
    
    static int[] rect(final Minecraft mc, final int guiW, final int guiH) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(mc.font);
        final int wpx = (int)Math.ceil(sz[0] * c.streakScale);
        final int hpx = (int)Math.ceil(sz[1] * c.streakScale);
        int x;
        int y;
        if (c.streakAutoPos) {
            final int[] pr = ProfitHud.rect(mc, guiW, guiH);
            x = pr[0] + pr[2] - wpx;
            y = pr[1] + pr[3] + 4;
        }
        else {
            x = (int)(c.streakX * Math.max(0, guiW - wpx));
            y = (int)(c.streakY * Math.max(0, guiH - hpx));
        }
        return new int[] { x, Mth.clamp(y, 0, Math.max(0, guiH - hpx)), wpx, hpx };
    }
    
    static void moveTo(final int px, final int py, final int guiW, final int guiH, final int wpx, final int hpx) {
        final DonutPayConfig c = DonutPayConfig.get();
        c.streakAutoPos = false;
        c.streakX = Mth.clamp(px / (double)Math.max(1, guiW - wpx), 0.0, 1.0);
        c.streakY = Mth.clamp(py / (double)Math.max(1, guiH - hpx), 0.0, 1.0);
    }
    
    public static void render(final GuiGraphicsExtractor g, final DeltaTracker dt) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!separate()) {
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
        g.pose().scale(c.streakScale, c.streakScale);
        final int[] sz = size(font);
        final int w = sz[0];
        final int h = sz[1];
        final int accent = DonutPayConfig.rgb(c.streakAccentColor);
        final int bg = DonutPayConfig.rgb(c.streakBgColor);
        final float opacity = c.streakBgOpacity / 100.0f;
        if (c.streakBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.streakAccentBar ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 16777215));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        }
        else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.streakAccentBar) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        final float pop = Mth.clamp(1.0f - (System.currentTimeMillis() - ProfitTracker.streakChangedMs()) / 450.0f, 0.0f, 1.0f);
        final String title = "WIN STREAK";
        final String num = Integer.toString(ProfitTracker.getStreak());
        final float numScale = 1.4f * (1.0f + 0.35f * pop);
        Gfx.text(g, font, title, (w - Gfx.width(font, title, 0.75f)) / 2, 6, 0.75f, DonutPayConfig.rgb(c.streakLabelColor), 1.0f, true);
        final int numRgb = Gfx.lerp(DonutPayConfig.rgb(c.streakNumColor), 16777215, pop) & 0xFFFFFF;
        Gfx.text(g, font, num, (w - Gfx.width(font, num, numScale)) / 2, 16 - (int)(pop * 2.0f), numScale, numRgb, 1.0f, true);
        g.pose().popMatrix();
    }
}
