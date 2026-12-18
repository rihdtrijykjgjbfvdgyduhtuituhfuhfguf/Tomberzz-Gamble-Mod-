// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.List;

final class Notices
{
    private static final List<Note> NOTES;
    private static final long LIFE = 4200L;
    
    private Notices() {
    }
    
    static void push(final String text) {
        push(text, 16777215);
    }
    
    static void push(final String text, final int rgb) {
        Notices.NOTES.add(new Note(text, rgb, System.currentTimeMillis()));
        while (Notices.NOTES.size() > 5) {
            Notices.NOTES.remove(0);
        }
    }
    
    static void render(final GuiGraphicsExtractor g, final DeltaTracker dt) {
        if (Notices.NOTES.isEmpty()) {
            return;
        }
        final Minecraft mc = Minecraft.getInstance();
        final long now = System.currentTimeMillis();
        Note n = null;
        Notices.NOTES.removeIf(n -> now - n.ms() > 4200L);
        int y = g.guiHeight() / 2 - 40;
        final Iterator<Note> iterator = Notices.NOTES.iterator();
        while (iterator.hasNext()) {
            n = iterator.next();
            final long age = now - n.ms();
            final float a = Mth.clamp(Math.min(age / 200.0f, (4200L - age) / 400.0f), 0.0f, 1.0f);
            final int w = mc.font.width(n.text()) + 12;
            final int x = 4 - (int)((1.0f - Ui.easeOut(age / 250.0f)) * (w + 6));
            Gfx.rounded(g, x, y, w, 15, Gfx.argb(0.7f * a, 723732));
            g.fill(x, y + 2, x + 2, y + 13, Gfx.argb(a, n.rgb()));
            Gfx.text(g, mc.font, n.text(), x + 7, y + 4, 1.0f, n.rgb(), a, true);
            y += 17;
        }
    }
    
    static {
        NOTES = new ArrayList<Note>();
    }
    
    record Note(String text, int rgb, long ms) {}
}
