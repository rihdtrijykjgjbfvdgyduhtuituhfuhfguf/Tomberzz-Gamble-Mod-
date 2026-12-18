// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class ConfirmActionScreen extends Screen
{
    private static final int W = 264;
    private static final int H = 130;
    private final Screen parent;
    private final String title;
    private final String line1;
    private final String line2;
    private final String okLabel;
    private final int accentRgb;
    private final double delaySec;
    private final Runnable onOk;
    private final Ui.Anim anim;
    private final long openedMs;
    private int px;
    private int py;
    
    public ConfirmActionScreen(final Screen parent, final String title, final String line1, final String line2, final String okLabel, final int accentRgb, final double delaySec, final Runnable onOk) {
        super((Component)Component.literal(title));
        this.anim = new Ui.Anim();
        this.openedMs = System.currentTimeMillis();
        this.parent = parent;
        this.title = title;
        this.line1 = line1;
        this.line2 = line2;
        this.okLabel = okLabel;
        this.accentRgb = accentRgb;
        this.delaySec = delaySec;
        this.onOk = onOk;
    }
    
    private double remaining() {
        return Math.max(0.0, this.delaySec - (System.currentTimeMillis() - this.openedMs) / 1000.0);
    }
    
    protected void init() {
        this.px = (this.width - 264) / 2;
        this.py = (this.height - 130) / 2;
        this.addRenderableWidget((GuiEventListener)new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> DonutPayConfig.get().confirmDim / 100.0));
        this.addRenderableWidget((GuiEventListener)new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 14, this.py + 130 - 32, 112, 22, () -> "Cancel", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmCancelColor), this::onClose).delayed(100));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 264 - 126, this.py + 130 - 32, 112, 22, () -> (this.remaining() > 0.0) ? (this.okLabel + " (" + (int)Math.ceil(this.remaining()) + "s)") : this.okLabel, () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmOkColor), this::confirm).enabledWhen(() -> this.remaining() <= 0.0).delayed(140));
        this.addRenderableWidget((GuiEventListener)new Ui.End());
    }
    
    private void confirm() {
        if (this.anim.closing()) {
            return;
        }
        this.onOk.run();
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
    
    private void paint(final GuiGraphicsExtractor g, final int mx, final int my) {
        final DonutPayConfig c = DonutPayConfig.get();
        final Font f = this.font;
        final float a = Ui.globalAlpha;
        final long now = System.currentTimeMillis();
        final int bg = DonutPayConfig.rgb(c.confirmBg);
        for (int i = 6; i >= 1; --i) {
            Gfx.rounded(g, this.px - i, this.py - i, 264 + 2 * i, 130 + 2 * i, Gfx.argb(a * 0.045f * (7 - i), this.accentRgb));
        }
        Gfx.rounded(g, this.px - 1, this.py - 1, 266, 132, Gfx.argb(a, this.accentRgb));
        Gfx.vgradient(g, this.px, this.py, 264, 130, Gfx.argb(0.97f * a, Gfx.lerp(bg, 16777215, 0.06f) & 0xFFFFFF), Gfx.argb(0.97f * a, bg));
        final int sx = this.px + (int)(now % 2200L / 2200.0f * 304.0f) - 20;
        final int l = Math.max(sx, this.px);
        final int r = Math.min(sx + 14, this.px + 264);
        if (l < r) {
            g.fill(l, this.py, r, this.py + 130, Gfx.argb(0.05f * a, 16777215));
        }
        final String head = this.title.toUpperCase();
        Gfx.fitText(g, f, head, this.px + (264 - Math.min(244, Gfx.width(f, head, 1.2f))) / 2, this.py + 9, 1.2f, 244, this.accentRgb, a);
        final int lineW = (int)(236.0f * Ui.easeOut((now - this.openedMs) / 350.0f));
        g.fill(this.px + 132 - lineW / 2, this.py + 25, this.px + 132 + lineW / 2, this.py + 26, Gfx.argb(a * 0.5f, this.accentRgb));
        Gfx.fitText(g, f, this.line1, this.px + 14, this.py + 38, 1.1f, 236, 16777215, a);
        Gfx.fitText(g, f, this.line2, this.px + 14, this.py + 56, 1.5f, 236, 8191802, a);
    }
    
    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}
