package com.tomberzz.gamble;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The little on-screen card that shows how to join, the entry count and the countdown (or the winners). */
public final class GiveawayHud {
    private GiveawayHud() {}

    public static void render(GuiGraphicsExtractor g, Font f, int W, int H) {
        Cfg c = Cfg.I;
        Giveaway.State st = Giveaway.state;
        if (st == Giveaway.State.IDLE) return;
        long now = System.currentTimeMillis();
        int bar = 3;
        String title = "GIVEAWAY";
        String l1 = c.gwPrize;
        String l2, l3 = "";
        int accent = c.gwAccent;
        if (st == Giveaway.State.OPEN) {
            l2 = "Type " + Giveaway.how();
            int s = Giveaway.secondsLeft();
            l3 = Giveaway.entries.size() + " entries" + (s >= 0 ? "  |  " + (s / 60) + ":" + String.format("%02d", s % 60) : "");
        } else if (st == Giveaway.State.PLAYING) {
            l2 = "Minigame in progress...";
            l3 = Giveaway.entries.size() + " players";
        } else {
            l2 = Giveaway.winners.isEmpty() ? "No winner" : "Winner: " + String.join(", ", Giveaway.winners);
            accent = 0xFF4ADE80;
        }
        int w = Math.max(f.width(title) + 20, Math.max(f.width(l1), Math.max(f.width(l2), f.width(l3)))) + bar + 16;
        w = Math.min(w, 230);
        int h = 8 + 11 + 11 + 11 + (l3.isEmpty() ? 0 : 11) + 6;
        Fx.SIZES.put("gw", new int[]{w, h});
        float x = W * c.gwX - w * c.gwScale / 2f, y = H * c.gwY;
        final String ft = title, f1 = l1, f2 = l2, f3 = l3;
        final int fa = accent, fw = w, fh = h;
        Ui.scaled(g, x, y, c.gwScale, () -> {
            Ui.hudPanel(g, 0, 0, fw, fh, 0xFF0A0A18, c.gwOpacity, fa, bar, true, 0.7f, 1f, c.gwTheme, c.gwRainbow);
            g.text(f, ft, bar + 12, 5, fa, true);
            Ui.fitText(g, f, f1, bar + 12, 16, fw - bar - 18, 0xFFFFFFFF, true, false);
            Ui.fitText(g, f, f2, bar + 12, 27, fw - bar - 18, 0xFFFFE066, true, false);
            if (!f3.isEmpty()) Ui.fitText(g, f, f3, bar + 12, 38, fw - bar - 18, 0xFFB4B4C4, true, false);
            if (st == Giveaway.State.OPEN && Giveaway.endsAt > 0 && Cfg.I.gwSeconds > 0) {
                float frac = Ui.clamp((Giveaway.endsAt - now) / (Cfg.I.gwSeconds * 1000f), 0, 1);
                g.fill(bar + 8, fh - 4, fw - 6, fh - 2, Ui.alpha(0xFFFFFFFF, 0.15f));
                g.fill(bar + 8, fh - 4, bar + 8 + (int) ((fw - bar - 14) * frac), fh - 2, fa);
            }
        });
    }
}
