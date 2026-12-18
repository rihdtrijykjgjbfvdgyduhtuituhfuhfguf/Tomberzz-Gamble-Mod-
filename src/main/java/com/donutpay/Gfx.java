// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

final class Gfx
{
    private Gfx() {
    }
    
    static int argb(final float alpha, final int rgb) {
        final int a = Mth.clamp((int)(alpha * 255.0f), 0, 255);
        return a << 24 | (rgb & 0xFFFFFF);
    }
    
    static void rounded(final GuiGraphicsExtractor g, final int x, final int y, final int w, final int h, final int color) {
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x, y + 1, x + w, y + h - 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
    }
    
    static void outline(final GuiGraphicsExtractor g, final int x, final int y, final int w, final int h, final int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
    
    static int lerp(final int a, final int b, final float t) {
        int r = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            final int ca = a >>> shift & 0xFF;
            final int cb = b >>> shift & 0xFF;
            r |= ((int)(ca + (cb - ca) * t) & 0xFF) << shift;
        }
        return r;
    }
    
    static int shade(final int rgb, final int pct) {
        final int target = (pct >= 0) ? 16777215 : 0;
        return lerp(rgb & 0xFFFFFF, target, Math.min(1.0f, Math.abs(pct) / 100.0f)) & 0xFFFFFF;
    }
    
    static void vgradient(final GuiGraphicsExtractor g, final int x, final int y, final int w, final int h, final int top, final int bottom) {
        for (int i = 0; i < h; ++i) {
            final float t = (h <= 1) ? 0.0f : (i / (float)(h - 1));
            g.fill(x, y + i, x + w, y + i + 1, lerp(top, bottom, t));
        }
    }
    
    static int width(final Font font, final String s, final float scale) {
        return (int)Math.ceil(font.width(s) * scale);
    }
    
    static void text(final GuiGraphicsExtractor g, final Font font, final String s, final int x, final int y, final float scale, final int rgb, final float alpha, final boolean shadow) {
        final int a = Mth.clamp((int)(alpha * 255.0f), 0, 255);
        if (a < 8) {
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate((float)x, (float)y);
        g.pose().scale(scale, scale);
        g.text(font, s, 0, 0, a << 24 | (rgb & 0xFFFFFF), shadow);
        g.pose().popMatrix();
    }
    
    static void fitText(final GuiGraphicsExtractor g, final Font font, final String s, final int x, final int y, float scale, final int maxWidth, final int rgb, final float alpha) {
        final float w = font.width(s) * scale;
        if (w > maxWidth) {
            scale *= maxWidth / w;
        }
        text(g, font, s, x, y, scale, rgb, alpha, true);
    }
    
    static int rainbow(final long now, final float offset) {
        return Mth.hsvToRgb((now / 6L % 360L / 360.0f + offset) % 1.0f, 0.8f, 1.0f);
    }
}
