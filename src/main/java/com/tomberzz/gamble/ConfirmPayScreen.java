package com.tomberzz.gamble;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** "Are you sure?" screen shown before big /pay commands. It uses the same theme as the settings menu. */
public class ConfirmPayScreen extends Screen {
    private static final int PW = 330, PH = 178, HEAD = 34;

    private final String name, command;
    private final long amount;
    private final long openedAt = System.currentTimeMillis();
    private final UiKit ui = new UiKit();
    private final ThemeBg bg = new ThemeBg();
    private long lastNano = System.nanoTime();

    public ConfirmPayScreen(String name, long amount, String command) {
        super(Component.literal("Confirm payment"));
        this.name = name;
        this.amount = amount;
        this.command = command;
        Face.remember(name);
    }

    private boolean ready() { return (System.currentTimeMillis() - openedAt) >= Cfg.I.confirmDelaySec * 1000f; }

    private void confirm() {
        if (!ready()) return;
        Sounds.confirm();
        Minecraft mc = Minecraft.getInstance();
        minecraft.setScreenAndShow(null);
        TomberzzGamble.sendBypassed(mc, command);
    }

    private void cancel() { minecraft.setScreenAndShow(null); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (e.button() == 0 && ui.click(e.x(), e.y())) return true;
        return super.mouseClicked(e, dbl);
    }

    private float open() { return Ui.easeOut((System.currentTimeMillis() - openedAt) / 300f); }
    private int px() { return (width - PW) / 2; }
    private int py() { return (height - PH) / 2; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        bg.dim = Cfg.I.confirmDim;
        float o = open();
        bg.draw(g, width, height, px(), py() + (int) ((1 - o) * 16), PW, PH, HEAD, o);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastNano) / 1e9f);
        lastNano = nowN;
        ui.clear();
        super.extractRenderState(g, mx, my, delta);
        Cfg c = Cfg.I;
        Font f = font;
        float o = open();
        long now = System.currentTimeMillis();
        int x = px(), y = py() + (int) ((1 - o) * 16);
        int ac = c.confirmRainbow ? Ui.rainbow(now / 1500f) : ThemeBg.accent();

        Ui.scaled(g, x + 14, y + 9, 1.5f, () -> g.text(f, "SEND PAYMENT?", 0, 0, Ui.alpha(ac, o), true));

        int ay = y + 48, av = 40;
        if (c.confirmShowFace) {
            Avatar.draw(g, name, x + 18, ay, av);
            Ui.outline(g, x + 17, ay - 1, av + 2, av + 2, Ui.alpha(ac, o));
        }
        int tx = x + 18 + (c.confirmShowFace ? av + 12 : 0);
        g.text(f, "to", tx, ay + 2, Ui.alpha(0xFFB4B4C4, o), true);
        Ui.fitText(g, f, name, tx + 14, ay + 2, PW - (tx - x) - 14 - 18, Ui.alpha(c.confirmNameColor, o), true, false);
        float pop = 1f + 0.12f * (float) Math.sin(now / 260.0);
        String amt = "$" + Money.format(amount);
        Ui.scaled(g, tx, ay + 15, 2.1f * pop, () -> g.text(f, amt, 0, 0, Ui.alpha(c.confirmAmountColor, o), true));
        if (c.confirmShowTax && c.taxPercent > 0) {
            long tax = Math.round(amount * c.taxPercent / 100.0);
            String t1 = "They receive $" + Money.format(amount) + "  (the full amount)";
            String t2 = "Tax " + String.format("%.1f", c.taxPercent) + "% = $" + Money.format(tax) + " extra from you  ->  you pay $" + Money.format(amount + tax);
            Ui.textBlock(g, f, t1, x + 18, y + 90, PW - 36, 10, Ui.alpha(0xFFB4B4C4, o), true, false, false);
            Ui.textBlock(g, f, t2, x + 18, y + 102, PW - 36, 22, Ui.alpha(0xFFFFE066, o), true, false, false);
        }

        boolean rdy = ready();
        String ok = rdy ? "CONFIRM" : "WAIT " + (int) Math.ceil(Math.max(0, c.confirmDelaySec - (now - openedAt) / 1000f));
        int by = y + PH - 40, bw = (PW - 46) / 2;
        ui.button(g, f, "ok", x + 18, by, bw, 24, ok, rdy ? c.confirmOkColor : 0xFF4A4A5A, mx, my, dt, o, this::confirm);
        ui.button(g, f, "no", x + 28 + bw, by, bw, 24, "CANCEL", c.confirmCancelColor, mx, my, dt, o, this::cancel);
    }
}
