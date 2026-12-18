// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class ConfirmPayScreen extends Screen
{
    private static final int W = 264;
    private static final int H = 150;
    private final Screen parent;
    private final String target;
    private final long amount;
    private final String command;
    private final Ui.Anim anim;
    private final long openedMs;
    private boolean soundPlayed;
    private int px;
    private int py;
    
    public ConfirmPayScreen(final Screen parent, final String target, final long amount, final String command) {
        super((Component)Component.literal("Confirm payment"));
        this.anim = new Ui.Anim();
        this.openedMs = System.currentTimeMillis();
        this.soundPlayed = false;
        this.parent = parent;
        this.target = target;
        this.amount = amount;
        this.command = command;
    }
    
    private double remainingSec() {
        final double need = DonutPayConfig.get().confirmDelaySec;
        return Math.max(0.0, need - (System.currentTimeMillis() - this.openedMs) / 1000.0);
    }
    
    protected void init() {
        final DonutPayConfig c = DonutPayConfig.get();
        this.px = (this.width - 264) / 2;
        this.py = (this.height - 150) / 2;
        Face.prefetch(this.target);
        if (!this.soundPlayed && c.confirmSoundEnabled) {
            this.soundPlayed = true;
            Sounds.playConfirm();
        }
        this.addRenderableWidget((GuiEventListener)new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> DonutPayConfig.get().confirmDim / 100.0));
        this.addRenderableWidget((GuiEventListener)new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 14, this.py + 150 - 34, 112, 22, () -> "Cancel", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmCancelColor), this::onClose).delayed(120));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 264 - 126, this.py + 150 - 34, 112, 22, () -> (this.remainingSec() > 0.0) ? ("Confirm (" + (int)Math.ceil(this.remainingSec()) + "s)") : "Confirm", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmOkColor), this::confirm).enabledWhen(() -> this.remainingSec() <= 0.0).delayed(160));
        this.addRenderableWidget((GuiEventListener)new Ui.End());
    }
    
    private void confirm() {
        if (this.anim.closing()) {
            return;
        }
        if (this.command != null) {
            PayConfirm.send(this.command);
        }
        this.onClose();
    }
    
    private void paint(final GuiGraphicsExtractor g, final int mx, final int my) {
        final DonutPayConfig c = DonutPayConfig.get();
        final Font f = this.font;
        final long now = System.currentTimeMillis();
        final float alpha = Ui.globalAlpha;
        final int accent = c.confirmRainbow ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.confirmAccent);
        final int bg = DonutPayConfig.rgb(c.confirmBg);
        for (int i = 6; i >= 1; --i) {
            Gfx.rounded(g, this.px - i, this.py - i, 264 + 2 * i, 150 + 2 * i, Gfx.argb(alpha * 0.045f * (7 - i), accent));
        }
        Gfx.rounded(g, this.px - 1, this.py - 1, 266, 152, Gfx.argb(alpha, accent));
        Gfx.vgradient(g, this.px, this.py, 264, 150, Gfx.argb(0.97f * alpha, Gfx.lerp(bg, 16777215, 0.06f) & 0xFFFFFF), Gfx.argb(0.97f * alpha, bg));
        final int sx = this.px + (int)(now % 2200L / 2200.0f * 304.0f) - 20;
        final int l = Math.max(sx, this.px);
        final int r = Math.min(sx + 14, this.px + 264);
        if (l < r) {
            g.fill(l, this.py, r, this.py + 150, Gfx.argb(0.05f * alpha, 16777215));
        }
        final String head = "CONFIRM PAYMENT";
        Gfx.text(g, f, head, this.px + (264 - Gfx.width(f, head, 1.2f)) / 2, this.py + 9, 1.2f, accent, alpha, true);
        final int lineW = (int)(236.0f * Ui.easeOut((now - this.openedMs) / 350.0f));
        g.fill(this.px + 132 - lineW / 2, this.py + 25, this.px + 132 + lineW / 2, this.py + 26, Gfx.argb(alpha * 0.5f, accent));
        int tx = this.px + 16;
        if (c.confirmShowFace) {
            g.fill(this.px + 14, this.py + 36, this.px + 54, this.py + 76, Gfx.argb(alpha, accent));
            Face.draw(g, this.target, this.px + 16, this.py + 38, 36);
            if (alpha < 1.0f) {
                g.fill(this.px + 14, this.py + 36, this.px + 54, this.py + 76, Gfx.argb(1.0f - alpha, bg));
            }
            tx = this.px + 64;
        }
        final int maxW = this.px + 264 - 14 - tx;
        final long tax = Math.round(this.amount * (c.confirmTaxPercent / 100.0));
        Gfx.text(g, f, "You are paying", tx, this.py + 33, 0.8f, 11184810, alpha, true);
        Gfx.fitText(g, f, this.target, tx, this.py + 43, 1.4f, maxW, DonutPayConfig.rgb(c.confirmNameColor), alpha);
        final float k = Ui.easeOut((now - this.openedMs) / 450.0f);
        Gfx.fitText(g, f, "$" + Money.format(Math.round(this.amount * (double)k)), tx, this.py + 58, 1.9f, maxW, DonutPayConfig.rgb(c.confirmAmountColor), alpha);
        final int y = this.py + 88;
        if (c.confirmShowTax && tax > 0L) {
            final String t = "+ $" + Money.format(tax) + " tax (" + trimPercent(c.confirmTaxPercent) + "%)";
            Gfx.text(g, f, t, this.px + 16, y, 0.9f, 11184810, alpha, true);
            final String total = "Total cost: $" + Money.format(this.amount + tax);
            Gfx.text(g, f, total, this.px + 264 - 16 - Gfx.width(f, total, 1.0f), y, 1.0f, 16777215, alpha, true);
        }
    }
    
    private static String trimPercent(final float p) {
        return (p == Math.floor(p)) ? Integer.toString((int)p) : Float.toString(p);
    }
    
    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}
