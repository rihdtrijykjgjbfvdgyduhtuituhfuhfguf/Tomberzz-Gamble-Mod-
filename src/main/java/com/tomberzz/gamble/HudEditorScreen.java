package com.tomberzz.gamble;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Click a HUD to pick it up, move the mouse, click again to drop it.
 * Click the little square in its bottom-right corner to resize it the same way. Scroll also resizes.
 */
public class HudEditorScreen extends Screen {
    private enum El {
        PANEL("Auction display", "panel", 200, 190), TOAST("Notification banner", "toast", 170, 22),
        STREAK("Win streak HUD", "streak", 100, 24), PROFIT("Profit HUD", "profit", 120, 56),
        TAX("Tax HUD", "tax", 90, 40), POPUP("Payment popup", "popup", 220, 76), GW("Giveaway HUD", "gw", 150, 56);
        final String label, key;
        final int w, h;
        El(String label, String key, int w, int h) { this.label = label; this.key = key; this.w = w; this.h = h; }
    }

    private final Screen parent;
    private El held, resizing;

    public HudEditorScreen(Screen parent) {
        super(Component.literal(TomberzzGamble.NAME + " - HUD editor"));
        this.parent = parent;
    }

    private static float scaleOf(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PANEL -> c.panelScale; case TOAST -> c.toastScale; case STREAK -> c.streakScale; case PROFIT -> c.profitScale; case TAX -> c.taxHudScale; case POPUP -> c.popupScale; case GW -> c.gwScale; };
    }

    private static void setScale(El e, float v) {
        Cfg c = Cfg.I;
        v = Math.round(Ui.clamp(v, 0.5f, 3f) * 20f) / 20f;
        switch (e) { case PANEL -> c.panelScale = v; case TOAST -> c.toastScale = v; case STREAK -> c.streakScale = v; case PROFIT -> c.profitScale = v; case TAX -> c.taxHudScale = v; case POPUP -> c.popupScale = v; case GW -> c.gwScale = v; }
    }

    private static float posX(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PANEL -> c.panelX; case TOAST -> c.toastX; case STREAK -> c.streakX; case PROFIT -> c.profitX; case TAX -> c.taxHudX; case POPUP -> PaymentPopup.fracs(c)[0]; case GW -> c.gwX; };
    }

    private static float posY(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PANEL -> c.panelY; case TOAST -> c.toastY; case STREAK -> c.streakY; case PROFIT -> c.profitY; case TAX -> c.taxHudY; case POPUP -> PaymentPopup.fracs(c)[1]; case GW -> c.gwY; };
    }

    private static void setPos(El e, float x, float y) {
        Cfg c = Cfg.I;
        x = Ui.clamp(x, 0f, 1f);
        y = Ui.clamp(y, 0f, 1f);
        switch (e) {
            case PANEL -> { c.panelX = x; c.panelY = y; }
            case TOAST -> { c.toastX = x; c.toastY = y; }
            case STREAK -> { c.streakX = x; c.streakY = y; }
            case PROFIT -> { c.profitX = x; c.profitY = y; }
            case TAX -> { c.taxHudX = x; c.taxHudY = y; }
            case POPUP -> { c.popupPreset = "custom"; c.popupX = x; c.popupY = y; }
            case GW -> { c.gwX = x; c.gwY = y; }
        }
    }

    private static int baseW(El e) { int[] s = Fx.SIZES.get(e.key); return s != null ? s[0] : e.w; }
    private static int baseH(El e) { int[] s = Fx.SIZES.get(e.key); return s != null ? s[1] : e.h; }

    private int bx(El e) { return (int) (width * posX(e) - baseW(e) * scaleOf(e) / 2f); }
    private int by(El e) { return (int) (height * posY(e)); }
    private int bw(El e) { return Math.max(24, (int) (baseW(e) * scaleOf(e))); }
    private int bh(El e) { return Math.max(14, (int) (baseH(e) * scaleOf(e))); }

    private El at(double mx, double my) {
        El[] all = El.values();
        for (int i = all.length - 1; i >= 0; i--) {
            El e = all[i];
            if (mx >= bx(e) && mx < bx(e) + bw(e) && my >= by(e) && my < by(e) + bh(e)) return e;
        }
        return null;
    }

    private boolean onHandle(El e, double mx, double my) {
        int hx = bx(e) + bw(e) - 11, hy = by(e) + bh(e) - 11;
        return mx >= hx - 2 && mx < hx + 13 && my >= hy - 2 && my < hy + 13;
    }

    private El handleAt(double mx, double my) {
        El[] all = El.values();
        for (int i = all.length - 1; i >= 0; i--) if (onHandle(all[i], mx, my)) return all[i];
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            if (held != null || resizing != null) { held = null; resizing = null; Cfg.save(); return true; }
            El h = handleAt(event.x(), event.y());
            if (h != null) { resizing = h; return true; }
            El e = at(event.x(), event.y());
            if (e != null) { held = e; return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        El e = resizing != null ? resizing : held != null ? held : at(mx, my);
        if (e != null) {
            setScale(e, scaleOf(e) + (float) Math.signum(sy) * 0.1f);
            Cfg.save();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public void onClose() {
        Cfg.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        Cfg c = Cfg.I;
        if (held != null) setPos(held, mx / (float) width, (my - bh(held) / 2f) / height);
        if (resizing != null) {
            float cx = width * posX(resizing);
            setScale(resizing, 2f * Math.max(8f, mx - cx) / baseW(resizing));
        }

        g.fill(width / 2, 0, width / 2 + 1, height, 0x33FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x33FFFFFF);

        int ac = ThemeBg.accent();
        El handleHover = handleAt(mx, my);
        El hover = held != null ? held : resizing != null ? resizing : at(mx, my);
        for (El e : El.values()) {
            int x = bx(e), y = by(e), w = bw(e), h = bh(e);
            boolean active = e == hover;
            int col = e == held || e == resizing ? c.positive : ac;
            if (active) Ui.glow(g, x, y, w, h, col, 3, 1f);
            Ui.roundRect(g, x, y, w, h, 3, Ui.alpha(0xFF101018, 0.88f));
            Ui.roundRing(g, x, y, w, h, 3, Ui.alpha(col, active ? 1f : 0.6f));
            String t = e.label + String.format("  %.2fx", scaleOf(e));
            Ui.textBlock(g, font, t, x + 3, y + 2, w - 6, h - 4, 0xFFFFFFFF, true, true, true);
            // resize handle (bottom-right corner)
            int hx = x + w - 11, hy = y + h - 11;
            boolean hh = e == handleHover || e == resizing;
            Ui.roundRect(g, hx, hy, 10, 10, 2, Ui.alpha(hh ? c.positive : col, hh ? 1f : 0.85f));
            for (int k = 0; k < 3; k++) g.fill(hx + 2 + k * 2, hy + 7 - k * 2, hx + 4 + k * 2, hy + 8 - k * 2, 0xFF101018);
        }
        if (handleHover != null || resizing != null) {
            El e = resizing != null ? resizing : handleHover;
            String tip = resizing != null ? "Move the mouse to resize, click to set" : "Click to resize";
            int tw = font.width(tip) + 8;
            int tx = Math.min(width - tw - 2, Math.max(2, bx(e) + bw(e) - tw)), ty = Math.min(height - 14, by(e) + bh(e) + 3);
            Ui.roundRect(g, tx, ty, tw, 12, 3, Ui.alpha(0xFF000000, 0.85f));
            g.text(font, tip, tx + 4, ty + 2, 0xFFFFE066, true);
        }

        String[] help = {
                "HUD EDITOR",
                held == null && resizing == null ? "Click a HUD to move it - click the corner square to resize it" : "Move the mouse, then click to place it",
                "Scroll over a HUD to resize it   |   ESC to finish"
        };
        for (int i = 0; i < help.length; i++) {
            Ui.textBlock(g, font, help[i], 6, 6 + i * 11, width - 12, 11, i == 0 ? ac : 0xFFDDDDEE, true, true, false);
        }
    }
}
