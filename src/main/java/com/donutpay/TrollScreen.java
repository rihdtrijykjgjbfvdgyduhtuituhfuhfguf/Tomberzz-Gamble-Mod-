// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class TrollScreen extends Screen
{
    private static final int W = 220;
    private static final int H = 120;
    private final Screen parent;
    private final Ui.Anim anim;
    private int px;
    private int py;
    
    public TrollScreen(final Screen parent) {
        super((Component)Component.literal("Secret menu"));
        this.anim = new Ui.Anim();
        this.parent = parent;
    }
    
    protected void init() {
        this.px = (this.width - 220) / 2;
        this.py = (this.height - 120) / 2;
        final DonutPayConfig c = DonutPayConfig.get();
        this.addRenderableWidget((GuiEventListener)new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> 0.6));
        this.addRenderableWidget((GuiEventListener)new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 14, this.py + 40, 192, 24, () -> "Ehxy Mode: " + (c.trollEhxy ? "ON" : "OFF"), () -> c.trollEhxy ? 8191802 : 11693055, () -> {
            c.trollEhxy = !c.trollEhxy;
            DonutPayConfig.save();
            return;
        }).delayed(60));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(this.px + 14, this.py + 120 - 30, 192, 20, () -> "Close", () -> 10395294, this::onClose).delayed(140));
        this.addRenderableWidget((GuiEventListener)new Ui.End());
    }
    
    private void paint(final GuiGraphicsExtractor g, final int mx, final int my) {
        final float a = Ui.globalAlpha;
        final long now = System.currentTimeMillis();
        final int accent = Gfx.rainbow(now, 0.0f);
        Gfx.rounded(g, this.px - 1, this.py - 1, 222, 122, Gfx.argb(a, accent));
        Gfx.vgradient(g, this.px, this.py, 220, 120, Gfx.argb(0.97f * a, 1841208), Gfx.argb(0.97f * a, 657428));
        Gfx.text(g, this.font, "SECRET MENU", this.px + 14, this.py + 10, 1.3f, accent, a, true);
        g.fill(this.px + 14, this.py + 28, this.px + 220 - 14, this.py + 29, Gfx.argb(0.5f * a, accent));
        Gfx.text(g, this.font, "Turns every player into Ehxy (only on your screen).", this.px + 14, this.py + 76, 0.75f, 13421772, a, true);
        Gfx.text(g, this.font, "May need a reconnect/relog to refresh skins.", this.px + 14, this.py + 87, 0.75f, 10066329, a, true);
    }
    
    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}
