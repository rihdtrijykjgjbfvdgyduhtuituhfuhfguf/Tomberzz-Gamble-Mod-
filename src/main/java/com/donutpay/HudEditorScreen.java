// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

public class HudEditorScreen extends Screen
{
    private final Screen parent;
    private Drag drag;
    private double grabX;
    private double grabY;
    
    public HudEditorScreen(final Screen parent) {
        super((Component)Component.literal("Move HUDs"));
        this.drag = Drag.NONE;
        this.parent = parent;
    }
    
    private static int accent() {
        return DonutPayConfig.rgb(DonutPayConfig.get().uiAccent);
    }
    
    protected void init() {
        final int cx = this.width / 2;
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(cx - 106, this.height - 28, 102, 20, () -> "Reset positions", HudEditorScreen::accent, () -> {
            final DonutPayConfig c = DonutPayConfig.get();
            c.profitAutoPos = true;
            c.streakAutoPos = true;
            c.taxHudAutoPos = true;
            c.popupX = 0.5;
            c.popupY = 0.03;
            DonutPayConfig.save();
            return;
        }));
        this.addRenderableWidget((GuiEventListener)new Ui.Btn(cx + 4, this.height - 28, 102, 20, () -> "Done", () -> 3066993, this::onClose));
    }
    
    public void extractRenderState(final GuiGraphicsExtractor g, final int mouseX, final int mouseY, final float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        final Minecraft mc = Minecraft.getInstance();
        final int[] pr = ProfitHud.rect(mc, this.width, this.height);
        ProfitHud.drawAt(g, this.font, pr);
        Gfx.outline(g, pr[0] - 2, pr[1] - 2, pr[2] + 4, pr[3] + 4, (this.drag == Drag.PROFIT) ? -1 : -1711276033);
        g.text(this.font, "Profit of the day", pr[0], pr[1] - 12, -1, true);
        if (StreakHud.separate()) {
            final int[] sr = StreakHud.rect(mc, this.width, this.height);
            StreakHud.drawAt(g, this.font, sr);
            Gfx.outline(g, sr[0] - 2, sr[1] - 2, sr[2] + 4, sr[3] + 4, (this.drag == Drag.STREAK) ? -1 : -1711276033);
            g.text(this.font, "Win streak", sr[0], sr[1] + sr[3] + 5, -1, true);
        }
        if (TaxHud.visible()) {
            final int[] tr = TaxHud.rect(mc, this.width, this.height);
            TaxHud.drawAt(g, this.font, tr);
            Gfx.outline(g, tr[0] - 2, tr[1] - 2, tr[2] + 4, tr[3] + 4, (this.drag == Drag.TAX) ? -1 : -1711276033);
            g.text(this.font, "Tax lost", tr[0], tr[1] + tr[3] + 5, -1, true);
        }
        final int[] ar = PaymentPopup.previewRect(mc, this.width, this.height);
        PaymentPopup.drawPreview(g, mc);
        Gfx.outline(g, ar[0] - 2, ar[1] - 2, ar[2] + 4, ar[3] + 4, (this.drag == Drag.POPUP) ? -1 : -1711276033);
        g.text(this.font, "Popup alert", ar[0], ar[1] + ar[3] + 5, -1, true);
        final String help = "Drag the boxes with your mouse. Press Done when you're happy.";
        g.text(this.font, help, (this.width - this.font.width(help)) / 2, this.height - 44, -5592406, true);
    }
    
    private static boolean hit(final int[] r, final double x, final double y) {
        return x >= r[0] - 2 && x <= r[0] + r[2] + 2 && y >= r[1] - 2 && y <= r[1] + r[3] + 2;
    }
    
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() == 0) {
            final Minecraft mc = Minecraft.getInstance();
            final int[] ar = PaymentPopup.previewRect(mc, this.width, this.height);
            final int[] pr = ProfitHud.rect(mc, this.width, this.height);
            if (TaxHud.visible()) {
                final int[] tr = TaxHud.rect(mc, this.width, this.height);
                if (hit(tr, event.x(), event.y())) {
                    this.drag = Drag.TAX;
                    this.grabX = event.x() - tr[0];
                    this.grabY = event.y() - tr[1];
                    return true;
                }
            }
            if (hit(ar, event.x(), event.y())) {
                this.drag = Drag.POPUP;
                this.grabX = event.x() - ar[0];
                this.grabY = event.y() - ar[1];
                return true;
            }
            if (StreakHud.separate()) {
                final int[] sr = StreakHud.rect(mc, this.width, this.height);
                if (hit(sr, event.x(), event.y())) {
                    this.drag = Drag.STREAK;
                    this.grabX = event.x() - sr[0];
                    this.grabY = event.y() - sr[1];
                    return true;
                }
            }
            if (hit(pr, event.x(), event.y())) {
                this.drag = Drag.PROFIT;
                this.grabX = event.x() - pr[0];
                this.grabY = event.y() - pr[1];
                return true;
            }
        }
        return false;
    }
    
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (this.drag != Drag.NONE) {
            final Minecraft mc = Minecraft.getInstance();
            final int px = (int)(event.x() - this.grabX);
            final int py = (int)(event.y() - this.grabY);
            if (this.drag == Drag.POPUP) {
                final int[] r = PaymentPopup.previewRect(mc, this.width, this.height);
                PaymentPopup.moveTo(px, py, this.width, this.height, r[2], r[3]);
            }
            else if (this.drag == Drag.TAX) {
                final int[] r = TaxHud.rect(mc, this.width, this.height);
                TaxHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            }
            else if (this.drag == Drag.STREAK) {
                final int[] r = StreakHud.rect(mc, this.width, this.height);
                StreakHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            }
            else {
                final int[] r = ProfitHud.rect(mc, this.width, this.height);
                ProfitHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }
    
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (this.drag != Drag.NONE) {
            this.drag = Drag.NONE;
            DonutPayConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }
    
    public void onClose() {
        DonutPayConfig.save();
        this.minecraft.setScreenAndShow(this.parent);
    }
    
    private enum Drag
    {
        NONE, 
        PROFIT, 
        POPUP, 
        STREAK, 
        TAX;
    }
}
