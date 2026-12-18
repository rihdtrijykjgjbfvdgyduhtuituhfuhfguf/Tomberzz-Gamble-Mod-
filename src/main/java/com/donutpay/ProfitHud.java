// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

public final class ProfitHud
{
    private static final float TITLE_SCALE = 0.75f;
    private static final float VALUE_SCALE = 1.4f;
    
    private ProfitHud() {
    }
    
    private static String title() {
        final boolean paused = !ProfitTracker.isTracking() && DonutPayConfig.get().profitShowPaused;
        return paused ? "PROFIT OF THE DAY - PAUSED" : "PROFIT OF THE DAY";
    }
    
    private static String value() {
        return Money.signed(ProfitTracker.getProfit());
    }
    
    private static boolean withStreak() {
        final DonutPayConfig c = DonutPayConfig.get();
        return c.streakEnabled && !c.streakSeparate;
    }
    
    private static String streakLabel() {
        return "Win streak: ";
    }
    
    static int[] size(final Font font) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int left = c.profitAccent ? 9 : 6;
        int textW = Math.max(Gfx.width(font, title(), 0.75f), Gfx.width(font, value(), 1.4f));
        int h = 34;
        if (withStreak()) {
            final int sw = Gfx.width(font, streakLabel() + ProfitTracker.getStreak(), 0.95f) + 8;
            textW = Math.max(textW, sw);
            h += 13;
        }
        return new int[] { left + textW + 7, h };
    }
    
    static int[] rect(final Minecraft mc, final int guiW, final int guiH) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(mc.font);
        final int wpx = (int)Math.ceil(sz[0] * c.profitScale);
        final int hpx = (int)Math.ceil(sz[1] * c.profitScale);
        int x;
        int y;
        if (c.profitAutoPos) {
            x = guiW - wpx - 3;
            y = autoY(mc, guiH);
        }
        else {
            x = (int)(c.profitX * Math.max(0, guiW - wpx));
            y = (int)(c.profitY * Math.max(0, guiH - hpx));
        }
        return new int[] { x, Mth.clamp(y, 0, Math.max(0, guiH - hpx)), wpx, hpx };
    }
    
    static int autoY(final Minecraft mc, final int guiH) {
        int y = guiH / 2 + 10;
        try {
            if (mc.level != null) {
                final Scoreboard sb = mc.level.getScoreboard();
                final Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
                if (obj != null) {
                    final int lines = Math.min(15, sb.listPlayerScores(obj).size());
                    y = guiH / 2 + lines * 9 / 3 + 14;
                }
            }
        }
        catch (final RuntimeException ex) {}
        return y;
    }
    
    static void moveTo(final int px, final int py, final int guiW, final int guiH, final int wpx, final int hpx) {
        final DonutPayConfig c = DonutPayConfig.get();
        c.profitAutoPos = false;
        c.profitX = Mth.clamp(px / (double)Math.max(1, guiW - wpx), 0.0, 1.0);
        c.profitY = Mth.clamp(py / (double)Math.max(1, guiH - hpx), 0.0, 1.0);
    }
    
    public static void render(final GuiGraphicsExtractor g, final DeltaTracker dt) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!DonutPayConfig.get().profitEnabled) {
            return;
        }
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        drawAt(g, mc.font, rect(mc, g.guiWidth(), g.guiHeight()));
    }
    
    static void drawAt(final GuiGraphicsExtractor g, final Font font, final int[] r) {
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(DonutPayConfig.get().profitScale, DonutPayConfig.get().profitScale);
        draw(g, font);
        g.pose().popMatrix();
    }
    
    private static void draw(final GuiGraphicsExtractor g, final Font font) {
        final DonutPayConfig c = DonutPayConfig.get();
        final int[] sz = size(font);
        final int w = sz[0];
        final int h = sz[1];
        final long profit = ProfitTracker.getProfit();
        final boolean tracking = ProfitTracker.isTracking();
        final int accent = DonutPayConfig.rgb(c.profitAccentColor);
        final int bg = DonutPayConfig.rgb(c.profitBgColor);
        final float opacity = c.profitBgOpacity / 100.0f;
        if (c.profitBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.profitAccent ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 16777215));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        }
        else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.profitAccent) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        final int left = c.profitAccent ? 9 : 6;
        final int titleRgb = tracking ? DonutPayConfig.rgb(c.profitTitleColor) : 11184810;
        final int valueRgb = (profit > 0L) ? DonutPayConfig.rgb(c.profitGainColor) : ((profit < 0L) ? DonutPayConfig.rgb(c.profitLossColor) : DonutPayConfig.rgb(c.profitZeroColor));
        Gfx.text(g, font, title(), left, 6, 0.75f, titleRgb, 1.0f, true);
        Gfx.text(g, font, value(), left, 16, 1.4f, valueRgb, 1.0f, true);
        if (withStreak()) {
            StreakHud.drawLine(g, font, w / 2, 31, 0.95f);
        }
    }
}
