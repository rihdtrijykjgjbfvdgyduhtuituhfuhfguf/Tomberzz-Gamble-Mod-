package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A table of blackjack hands. The deck is shuffled until the chosen winner has the best hand that did not bust. */
final class BlackjackGame extends Minigame {
    private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    private static final String[] SUITS = {"S", "H", "D", "C"};
    private static final float START = 1.4f, DEAL = 0.55f;

    private final int n;
    private final List<List<Integer>> hands = new ArrayList<>();
    private final int[] totals;
    private final List<int[]> dealOrder = new ArrayList<>(); // {player, cardIndexInHand}

    BlackjackGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        totals = new int[n];
        for (int attempt = 0; attempt < 4000; attempt++) {
            List<Integer> deck = new ArrayList<>();
            for (int i = 0; i < 52; i++) deck.add(i);
            Collections.shuffle(deck, rng);
            hands.clear();
            int di = 0;
            for (int p = 0; p < n; p++) hands.add(new ArrayList<>());
            for (int r = 0; r < 2; r++) for (int p = 0; p < n; p++) hands.get(p).add(deck.get(di++));
            for (int p = 0; p < n; p++) while (value(hands.get(p)) < 17 && di < 52) hands.get(p).add(deck.get(di++));
            boolean ok = value(hands.get(winner)) <= 21;
            for (int p = 0; p < n && ok; p++) {
                totals[p] = value(hands.get(p));
                if (p != winner && totals[p] <= 21 && totals[p] >= value(hands.get(winner))) ok = false;
            }
            if (ok) break;
        }
        for (int p = 0; p < n; p++) totals[p] = value(hands.get(p));
        int maxCards = 0;
        for (List<Integer> hnd : hands) maxCards = Math.max(maxCards, hnd.size());
        for (int c = 0; c < maxCards; c++) for (int p = 0; p < n; p++) if (c < hands.get(p).size()) dealOrder.add(new int[]{p, c});
        caption = "Place your bets...";
    }

    private static int value(List<Integer> hand) {
        int sum = 0, aces = 0;
        for (int c : hand) {
            int r = c % 13;
            if (r == 0) { aces++; sum += 11; } else sum += Math.min(10, r + 1);
        }
        while (sum > 21 && aces-- > 0) sum -= 10;
        return sum;
    }

    @Override
    protected void step(float dt) {
        float done = START + dealOrder.size() * DEAL + 0.6f;
        if (t >= done) { caption = names.get(winner) + " wins with " + totals[winner] + "!"; ending(3f); }
        else caption = t < START ? "Place your bets..." : "Dealing...";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int rowH = Math.max(26, (h - 12) / n);
        int cw = Math.max(14, Math.min(24, rowH - 4)), chh = (int) (cw * 1.4f);
        int dealt = t < START ? 0 : (int) ((t - START) / DEAL);
        for (int p = 0; p < n; p++) {
            int ry = y + 6 + p * rowH;
            Avatar.draw(g, names.get(p), x + 6, ry + (rowH - 14) / 2, 14);
            g.text(f, trim(f, names.get(p), 70), x + 24, ry + (rowH - 8) / 2, 0xFFFFFFFF, true);
            int shown = 0;
            for (int k = 0; k < Math.min(dealt, dealOrder.size()); k++) if (dealOrder.get(k)[0] == p) shown++;
            List<Integer> hand = hands.get(p);
            List<Integer> vis = hand.subList(0, Math.min(shown, hand.size()));
            for (int c = 0; c < vis.size(); c++) {
                int card = vis.get(c);
                int cx = x + 100 + c * (cw + 3), cy = ry + (rowH - chh) / 2;
                boolean red = card / 13 == 1 || card / 13 == 2;
                float slide = Ui.easeOut((t - START - (dealIndex(p, c)) * DEAL) / 0.3f);
                Ui.rrect(g, cx, cy - (int) ((1 - slide) * 12), cw, chh, 0xFFFFFFFF);
                Ui.outline(g, cx, cy - (int) ((1 - slide) * 12), cw, chh, 0xFF222222);
                g.text(f, RANKS[card % 13], cx + 2, cy + 2 - (int) ((1 - slide) * 12), red ? 0xFFD02020 : 0xFF111111, false);
                g.text(f, SUITS[card / 13], cx + cw - 8, cy + chh - 10 - (int) ((1 - slide) * 12), red ? 0xFFD02020 : 0xFF111111, false);
            }
            if (shown >= hand.size() && t >= START) {
                int tot = value(hand);
                String s = tot > 21 ? "BUST " + tot : String.valueOf(tot);
                int col = tot > 21 ? 0xFFFF5050 : p == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF;
                g.text(f, s, x + w - 14 - f.width(s), ry + (rowH - 8) / 2, col, true);
            }
            if (p == winner && endAt >= 0) Ui.outline(g, x + 3, ry, w - 6, rowH - 2, 0xFFFFD700);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }

    private int dealIndex(int p, int c) {
        for (int k = 0; k < dealOrder.size(); k++) if (dealOrder.get(k)[0] == p && dealOrder.get(k)[1] == c) return k;
        return 0;
    }
}
