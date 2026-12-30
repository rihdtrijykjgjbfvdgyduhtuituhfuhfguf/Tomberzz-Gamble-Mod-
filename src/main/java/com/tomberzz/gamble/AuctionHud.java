package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The floating auction display: the item bobbing in front of you, top bid and all bids underneath. */
public final class AuctionHud {
    private AuctionHud() {}

    private static void disk(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy += 2) {
            int w = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - w, cy + dy, cx + w, cy + dy + 2, color);
        }
    }

    private static String clock(int secs) { return (secs / 60) + ":" + String.format("%02d", secs % 60); }

    private static void centered(GuiGraphicsExtractor g, Font f, String s, int y, int color, float scale) {
        int w = (int) (f.width(s) * scale);
        Ui.scaled(g, -w / 2f, y, scale, () -> g.text(f, s, 0, 0, color, true));
    }

    public static void render(GuiGraphicsExtractor g, Font font, int W, int H) {
        long now = System.currentTimeMillis();
        Cfg c = Cfg.I;
        boolean live = AuctionState.active;
        boolean res = AuctionState.resultShown && now < AuctionState.resultUntil;
        if (!live && !res) return;

        float appear = Ui.clamp(Ui.easeBack(((now - (live ? AuctionState.startedAt : AuctionState.resultStart)) / 550f)), 0, 1.15f);
        float al = Ui.clamp(appear, 0, 1);
        if (al < 0.02f) return;

        String item = live ? AuctionState.item : AuctionState.resultItem;
        int count = live ? AuctionState.count : AuctionState.resultCount;
        List<Map.Entry<String, Long>> bids = new ArrayList<>(AuctionState.bids.entrySet());
        bids.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        boolean flash = live && now < AuctionState.snipeFlashUntil;
        int baseAccent = c.panelTheme ? ThemeBg.accent() : c.panelAccent;
        int accent = flash ? Ui.mix(baseAccent, c.snipeColor, 0.5f + 0.5f * (float) Math.sin(now / 60.0)) : baseAccent;
        int cw = 200;
        float x = W * c.panelX, y = H * c.panelY;
        final int fa = accent;
        Ui.scaled(g, x, y - (1 - al) * 30, c.panelScale * (0.85f + 0.15f * Ui.clamp(appear, 0, 1)), () ->
                body(g, font, c, now, live, item, count, bids, al, fa, cw));
    }

    private static void body(GuiGraphicsExtractor g, Font f, Cfg c, long now, boolean live, String item, int count,
                             List<Map.Entry<String, Long>> bids, float al, int accent, int cw) {
        int half = cw / 2;
        int pbg = c.panelTheme ? ThemeBg.bright(c.uiBgBottom) : c.panelBg;
        int y = 0;
        centered(g, f, live ? "LIVE AUCTION" : "AUCTION ENDED", y, Ui.alpha(accent, al), 1f);
        y += 13;

        // ---- floating item
        float is = c.holoItemScale;
        int icon = (int) (16 * is);
        float bob = c.holoFloat ? (float) Math.sin(now / 420.0) * 3f * (is / 4f) : 0f;
        int cy = y + icon / 2 + 4;
        int icy = (int) (cy + bob);
        if (c.holoGlow) {
            for (int k = 0; k < 5; k++)
                disk(g, 0, icy, (int) (icon * (0.55f + 0.14f * k)), Ui.alpha(accent, al * (0.10f - k * 0.016f)));
        }
        int shw = (int) (icon * (0.42f - 0.04f * (bob / 6f)));
        for (int dy = 0; dy < 4; dy++) {
            int w = (int) (shw * Math.sqrt(1 - (dy - 1.5) * (dy - 1.5) / 6.0));
            g.fill(-w, y + icon + 10 + dy, w, y + icon + 11 + dy, Ui.alpha(0xFF000000, al * 0.35f));
        }
        float sway = c.holoFloat ? (float) Math.sin(now / 700.0) * 0.07f : 0f;
        Ui.scaled(g, 0, icy, is, () -> {
            g.pose().rotate(sway);
            if (!ItemIcon.draw(g, item, -8, -8)) {
                g.fill(-8, -8, 8, 8, Ui.alpha(0xFF2A2A38, al));
                String ini = item.isEmpty() ? "?" : item.substring(0, 1).toUpperCase();
                g.text(f, ini, -f.width(ini) / 2, -4, Ui.alpha(0xFFFFFFFF, al), true);
            }
        });
        if (c.holoSparkles) {
            for (int i = 0; i < 10; i++) {
                double ang = now / 900.0 + i * 0.628;
                float r = icon * 0.72f + 5f * (float) Math.sin(now / 300.0 + i);
                int sx = (int) (Math.cos(ang) * r), sy = (int) (icy + Math.sin(ang) * r * 0.8);
                float a = (0.4f + 0.6f * (float) Math.sin(now / 180.0 + i * 1.7)) * al;
                int col = Ui.alpha(0xFFFFF2B0, Math.max(0, a));
                g.fill(sx - 1, sy, sx + 2, sy + 1, col);
                g.fill(sx, sy - 1, sx + 1, sy + 2, col);
            }
        }
        y += icon + 16;

        centered(g, f, count + "x " + item, y, Ui.alpha(0xFFFFFFFF, al), 1.3f);
        y += 16;

        // ---- timer
        if (live) {
            int secs = AuctionState.secondsLeft();
            centered(g, f, clock(secs), y, Ui.alpha(secs <= 5 ? c.snipeColor : 0xFFFFFFFF, al), 1f);
            int bw = cw - 50;
            g.fill(-bw / 2, y + 11, bw / 2, y + 15, Ui.alpha(0xFF000000, 0.5f * al));
            g.fill(-bw / 2, y + 11, -bw / 2 + (int) (bw * AuctionState.progress()), y + 15, Ui.alpha(secs <= 5 ? c.snipeColor : accent, al));
            if (System.currentTimeMillis() < AuctionState.snipeFlashUntil)
                centered(g, f, "ANTI-SNIPE +" + AuctionState.extendSeconds + "s", y + 18, Ui.alpha(c.snipeColor, al), 1f);
            y += 26;
        }

        // ---- top bid / result card
        int ch = 30;
        Ui.roundRect(g, -half, y, cw, ch, 3, Ui.alpha(pbg, c.panelOpacity * al));
        int topCol = live ? accent : (AuctionState.winner.isEmpty() ? 0xFF8888A0 : c.positive);
        g.fill(-half, y, -half + 3, y + ch, Ui.alpha(topCol, al));
        if (live && now - AuctionState.leaderChangedAt < 900 && !AuctionState.leader.isEmpty())
            Ui.outline(g, -half, y, cw, ch, Ui.alpha(accent, al * (1f - (now - AuctionState.leaderChangedAt) / 900f)));
        String who = live ? AuctionState.leader : AuctionState.winner;
        long amt = live ? AuctionState.leaderAmount : AuctionState.winAmount;
        g.text(f, live ? "TOP BID" : "SOLD TO", -half + 9, y + 4, Ui.alpha(0xFF9999B0, al), false);
        if (who.isEmpty()) {
            g.text(f, live ? "No bids yet - /pay to bid" : "No winner", -half + 9, y + 16, Ui.alpha(0xFFAAAAB8, al), false);
        } else {
            int nx = -half + 9;
            if (c.holoFaces) { Avatar.draw(g, who, nx, y + 14, 12); nx += 16; }
            g.text(f, who, nx, y + 16, Ui.alpha(0xFFFFFFFF, al), true);
            String a = "$" + Money.format(amt);
            Ui.scaled(g, half - 8 - f.width(a) * 1.4f, y + 10, 1.4f, () -> g.text(f, a, 0, 0, Ui.alpha(0xFFFFD700, al), true));
        }
        y += ch + 4;

        // ---- all bids
        if (c.holoShowAll && !bids.isEmpty()) {
            g.text(f, "ALL BIDS (" + bids.size() + ")", -half + 2, y, Ui.alpha(0xFF9999B0, al), false);
            y += 11;
            int max = Math.max(1, Math.round(c.holoMaxBids));
            for (int i = 0; i < Math.min(max, bids.size()); i++) {
                Map.Entry<String, Long> e = bids.get(i);
                int rh = 13;
                boolean lead = i == 0;
                Ui.roundRect(g, -half, y, cw, rh - 1, 2, Ui.alpha(lead ? Ui.mix(pbg, accent, 0.28f) : pbg, c.panelOpacity * al * (lead ? 1f : 0.8f)));
                boolean below = e.getValue() < AuctionState.minBid && live;
                int tc = below ? 0xFF777790 : 0xFFFFFFFF;
                g.text(f, "#" + (i + 1), -half + 4, y + 3, Ui.alpha(lead ? accent : 0xFF8888A0, al), false);
                int nx = -half + 22;
                if (c.holoFaces) { Avatar.draw(g, e.getKey(), nx, y + 1, 10); nx += 13; }
                g.text(f, e.getKey(), nx, y + 3, Ui.alpha(tc, al), false);
                String a = "$" + Money.format(e.getValue()) + (below ? " (low)" : "");
                g.text(f, a, half - 5 - f.width(a), y + 3, Ui.alpha(below ? 0xFF777790 : 0xFFFFD700, al), false);
                y += rh;
            }
            if (bids.size() > max) {
                g.text(f, "+" + (bids.size() - max) + " more", -half + 4, y + 1, Ui.alpha(0xFF8888A0, al), false);
                y += 11;
            }
        }

        // ---- refunds after the auction
        if (!live && !AuctionState.refunds.isEmpty()) {
            y += 4;
            g.text(f, "REFUND THESE", -half + 2, y, Ui.alpha(0xFFFFA8A8, al), false);
            y += 11;
            int shown = 0;
            for (String[] r : AuctionState.refunds) {
                if (shown++ >= 5) break;
                g.text(f, r[0] + "  $" + r[1], -half + 4, y, Ui.alpha(0xFFFFC8C8, al), false);
                y += 10;
            }
        }
        Fx.SIZES.put("panel", new int[]{cw, Math.max(60, y)});
    }
}
