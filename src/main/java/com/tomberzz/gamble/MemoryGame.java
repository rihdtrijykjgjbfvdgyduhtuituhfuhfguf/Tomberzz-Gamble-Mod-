package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Players take turns flipping two cards. Each pair that is found belongs to its finder; the winner finds the most. */
final class MemoryGame extends Minigame {
    private static final String[] SYM = {"diamond", "emerald", "gold_ingot", "redstone", "lapis_lazuli", "apple", "cookie", "bone"};
    private static final float START = 1.4f, TURN = 1.5f;

    private final int n, pairs;
    private final int[] cardSym; // symbol of each card slot
    private final List<int[]> turns = new ArrayList<>(); // {player, slotA, slotB, matched(1/0), pairIndex}
    private final int[] owner;
    private final int[] counts;

    MemoryGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        pairs = 6;
        cardSym = new int[pairs * 2];
        owner = new int[pairs];
        counts = new int[n];
        // who finds which pair: the winner gets the most
        int[] share = new int[n];
        share[winner] = n == 1 ? pairs : Math.min(pairs - 1, (pairs + 1) / 2 + 1);
        int left = pairs - share[winner];
        int guard = 0;
        while (left > 0 && n > 1 && guard++ < 100) {
            int p = rng.nextInt(n);
            if (p == winner) continue;
            if (share[p] < share[winner] - 1 || (share[p] < share[winner] && left == 1 && false)) { share[p]++; left--; }
        }
        if (left > 0) share[winner] += left;
        List<Integer> own = new ArrayList<>();
        for (int p = 0; p < n; p++) for (int k = 0; k < share[p]; k++) own.add(p);
        Collections.shuffle(own, rng);
        for (int i = 0; i < pairs; i++) owner[i] = own.get(i);
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < pairs * 2; i++) slots.add(i);
        Collections.shuffle(slots, rng);
        int[] slotA = new int[pairs], slotB = new int[pairs];
        for (int i = 0; i < pairs; i++) { slotA[i] = slots.get(i * 2); slotB[i] = slots.get(i * 2 + 1); cardSym[slotA[i]] = i % SYM.length; cardSym[slotB[i]] = i % SYM.length; }
        // build turns: players rotate; a player with a pair left claims it, otherwise flips two different cards
        boolean[] claimed = new boolean[pairs];
        int[] remaining = share.clone();
        int cur = 0, found = 0, guardT = 0;
        while (found < pairs && guardT++ < 200) {
            int p = cur % n;
            int pair = -1;
            if (remaining[p] > 0) for (int i = 0; i < pairs; i++) if (!claimed[i] && owner[i] == p) { pair = i; break; }
            if (pair >= 0) {
                turns.add(new int[]{p, slotA[pair], slotB[pair], 1, pair});
                claimed[pair] = true; remaining[p]--; found++;
            } else {
                List<Integer> open = new ArrayList<>();
                for (int i = 0; i < pairs; i++) if (!claimed[i]) open.add(i);
                if (open.size() >= 2) {
                    Collections.shuffle(open, rng);
                    turns.add(new int[]{p, slotA[open.get(0)], slotA[open.get(1)], 0, -1});
                }
            }
            cur++;
        }
        caption = "Remember where they are!";
    }

    @Override
    protected void step(float dt) {
        int turn = t < START ? -1 : (int) ((t - START) / TURN);
        int done_ = 0;
        java.util.Arrays.fill(counts, 0);
        for (int k = 0; k < Math.min(turns.size(), turn + 1); k++) {
            if (turns.get(k)[3] == 1 && t - START - k * TURN > 0.9f) counts[turns.get(k)[0]]++;
        }
        if (turn >= turns.size()) { caption = names.get(winner) + " found the most pairs!"; ending(3f); }
        else if (turn >= 0) caption = names.get(turns.get(turn)[0]) + "'s turn";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cols = 4, rows = 3;
        int cw = Math.max(26, Math.min(48, (w - 170) / cols - 6)), ch = (int) (cw * 1.2f);
        int ox = x + 14, oy = y + (h - rows * (ch + 6)) / 2;
        int turn = t < START ? -1 : Math.min(turns.size() - 1, (int) ((t - START) / TURN));
        float lt = turn < 0 ? 0 : t - START - turn * TURN;
        boolean[] matched = new boolean[pairs * 2];
        int[] matchOwner = new int[pairs * 2];
        for (int k = 0; k < (turn < 0 ? 0 : turn + (lt > 0.9f ? 1 : 0)); k++) {
            int[] tr = turns.get(Math.min(k, turns.size() - 1));
            if (tr[3] == 1) { matched[tr[1]] = true; matched[tr[2]] = true; matchOwner[tr[1]] = tr[0]; matchOwner[tr[2]] = tr[0]; }
        }
        if (turn >= turns.size() - 1 && t - START >= turns.size() * TURN) for (int[] tr : turns) if (tr[3] == 1) { matched[tr[1]] = true; matched[tr[2]] = true; matchOwner[tr[1]] = tr[0]; matchOwner[tr[2]] = tr[0]; }
        for (int s = 0; s < pairs * 2; s++) {
            int cx = ox + (s % cols) * (cw + 6), cy = oy + (s / cols) * (ch + 6);
            boolean flipped = turn >= 0 && t - START < turns.size() * TURN && (turns.get(turn)[1] == s || turns.get(turn)[2] == s) && lt > 0.25f && lt < 1.2f;
            boolean up = matched[s] || flipped;
            Ui.rrect(g, cx, cy, cw, ch, up ? 0xFFF4F0E8 : 0xFF4A3AA8);
            Ui.outline(g, cx, cy, cw, ch, matched[s] ? Ui.mix(0xFF000000 | java.awt.Color.HSBtoRGB((matchOwner[s] * 0.2f) % 1f, 0.6f, 0.95f), 0xFFFFFFFF, 0.1f) : 0xFFFFFFFF);
            if (up) icon(g, SYM[cardSym[s]], cx + (cw - 16 * Math.min(2f, cw / 16f)) / 2f, cy + (ch - 16 * Math.min(2f, cw / 16f)) / 2f, Math.min(2f, cw / 16f));
            else g.text(f, "?", cx + cw / 2 - 2, cy + ch / 2 - 4, 0xFFFFFFFF, true);
            if (matched[s]) Avatar.draw(g, names.get(matchOwner[s]), cx + cw - 11, cy + 1, 10);
        }
        // scoreboard
        int sx = x + w - 150;
        g.text(f, "PAIRS FOUND", sx, y + 12, 0xFFFFFFFF, true);
        for (int p = 0; p < n; p++) {
            int ry = y + 28 + p * 16;
            Avatar.draw(g, names.get(p), sx, ry, 12);
            g.text(f, trim(f, names.get(p), 80), sx + 16, ry + 2, p == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFE6E6F2, true);
            g.text(f, String.valueOf(counts[p]), sx + 135, ry + 2, 0xFFFFE066, true);
            if (turn >= 0 && turn < turns.size() && turns.get(turn)[0] == p && endAt < 0) Ui.outline(g, sx - 2, ry - 2, 144, 16, 0xFFFFFFFF);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
