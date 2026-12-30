package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Five-card poker. Hands are dealt until the chosen winner holds a strictly better hand than everyone else. */
final class PokerGame extends Minigame {
    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
    private static final String[] SUITS = {"S", "H", "D", "C"};
    private static final String[] NAMES = {"High card", "Pair", "Two pair", "Three of a kind", "Straight", "Flush", "Full house", "Four of a kind", "Straight flush"};
    private static final float START = 1.6f, REVEAL = 1.1f;

    private final int n;
    private final int[][] hand;
    private final int[] rank;

    PokerGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        hand = new int[n][5];
        rank = new int[n];
        for (int attempt = 0; attempt < 20000; attempt++) {
            List<Integer> deck = new ArrayList<>();
            for (int i = 0; i < 52; i++) deck.add(i);
            Collections.shuffle(deck, rng);
            for (int p = 0; p < n; p++) { for (int c = 0; c < 5; c++) hand[p][c] = deck.get(p * 5 + c); rank[p] = eval(hand[p]); }
            boolean ok = true;
            for (int p = 0; p < n; p++) if (p != winner && rank[p] >= rank[winner]) ok = false;
            if (ok && rank[winner] >= 1) break;
        }
        caption = "Show your cards!";
    }

    private static int eval(int[] h) {
        int[] cnt = new int[13];
        int[] suit = new int[4];
        for (int c : h) { cnt[c % 13]++; suit[c / 13]++; }
        boolean flush = false;
        for (int s : suit) if (s == 5) flush = true;
        int pairs = 0, trips = 0, quads = 0;
        for (int c : cnt) { if (c == 2) pairs++; if (c == 3) trips++; if (c == 4) quads++; }
        boolean straight = false;
        for (int s = 0; s <= 8; s++) { boolean all = true; for (int k = 0; k < 5; k++) if (cnt[s + k] == 0) all = false; if (all) straight = true; }
        if (cnt[12] == 1 && cnt[0] == 1 && cnt[1] == 1 && cnt[2] == 1 && cnt[3] == 1) straight = true;
        if (straight && flush) return 8;
        if (quads == 1) return 7;
        if (trips == 1 && pairs == 1) return 6;
        if (flush) return 5;
        if (straight) return 4;
        if (trips == 1) return 3;
        if (pairs == 2) return 2;
        if (pairs == 1) return 1;
        return 0;
    }

    @Override
    protected void step(float dt) {
        float all = START + n * REVEAL + 0.6f;
        if (t >= all) { caption = names.get(winner) + " wins with " + NAMES[rank[winner]] + "!"; ending(3f); }
        else caption = t < START ? "Dealing..." : "Showdown!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int rowH = Math.max(28, (h - 10) / n);
        int cw = Math.max(14, Math.min(24, rowH - 6)), chh = (int) (cw * 1.4f);
        for (int p = 0; p < n; p++) {
            int ry = y + 5 + p * rowH;
            Avatar.draw(g, names.get(p), x + 6, ry + (rowH - 14) / 2, 14);
            g.text(f, trim(f, names.get(p), 70), x + 24, ry + (rowH - 8) / 2, 0xFFFFFFFF, true);
            float rv = t - START - p * REVEAL;
            for (int c = 0; c < 5; c++) {
                int cx = x + 100 + c * (cw + 3), cy = ry + (rowH - chh) / 2;
                float flip = Ui.clamp((rv - c * 0.12f) / 0.25f, 0, 1);
                boolean faceUp = flip > 0.5f;
                int ww = Math.max(2, (int) (cw * Math.abs(flip < 0.5f ? 1f - flip * 2f : flip * 2f - 1f)));
                if (flip > 0 && flip < 1) { cx += (cw - ww) / 2; }
                else ww = cw;
                if (!faceUp) { Ui.rrect(g, cx, cy, ww, chh, 0xFF3A5AC8); Ui.outline(g, cx, cy, ww, chh, 0xFFFFFFFF); }
                else {
                    int card = hand[p][c];
                    boolean red = card / 13 == 1 || card / 13 == 2;
                    Ui.rrect(g, cx, cy, ww, chh, 0xFFFFFFFF);
                    Ui.outline(g, cx, cy, ww, chh, 0xFF222222);
                    if (ww == cw) {
                        g.text(f, RANKS[card % 13], cx + 2, cy + 2, red ? 0xFFD02020 : 0xFF111111, false);
                        g.text(f, SUITS[card / 13], cx + cw - 8, cy + chh - 10, red ? 0xFFD02020 : 0xFF111111, false);
                    }
                }
            }
            if (rv > 0.9f) {
                String s = NAMES[rank[p]];
                g.text(f, s, x + w - 12 - f.width(s), ry + (rowH - 8) / 2, p == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFE6E6F2, true);
            }
            if (p == winner && endAt >= 0) Ui.outline(g, x + 3, ry, w - 6, rowH - 2, 0xFFFFD700);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
