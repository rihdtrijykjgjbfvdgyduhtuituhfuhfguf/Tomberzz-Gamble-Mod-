package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everybody has a 3x3 card. Numbers are drawn until the chosen winner completes a line first. */
final class BingoGame extends Minigame {
    private static final int[][] LINES = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
    private static final float START = 1.5f, EVERY = 0.75f;

    private final int n;
    private final int[][] card;
    private final List<Integer> draws = new ArrayList<>();
    private int winDraw = 999;
    private int[] winLine;

    BingoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        card = new int[n][9];
        for (int attempt = 0; attempt < 4000; attempt++) {
            List<Integer> pool = new ArrayList<>();
            for (int i = 1; i <= 25; i++) pool.add(i);
            for (int p = 0; p < n; p++) {
                Collections.shuffle(pool, rng);
                for (int c = 0; c < 9; c++) card[p][c] = pool.get(c);
            }
            List<Integer> order = new ArrayList<>();
            for (int i = 1; i <= 25; i++) order.add(i);
            Collections.shuffle(order, rng);
            int[] first = new int[n];
            int[][] line = new int[n][];
            for (int p = 0; p < n; p++) {
                first[p] = 999;
                for (int[] l : LINES) {
                    int last = 0;
                    for (int c : l) last = Math.max(last, order.indexOf(card[p][c]));
                    if (last < first[p]) { first[p] = last; line[p] = l; }
                }
            }
            boolean best = true;
            for (int p = 0; p < n; p++) if (p != winner && first[p] <= first[winner]) best = false;
            if (best) { draws.clear(); draws.addAll(order); winDraw = first[winner]; winLine = line[winner]; break; }
        }
        if (winLine == null) { // fallback: draw the winner's top row first
            winLine = LINES[0];
            draws.clear();
            for (int c : new int[]{0, 1, 2}) draws.add(card[winner][c]);
            for (int i = 1; i <= 25; i++) if (!draws.contains(i)) draws.add(i);
            winDraw = 2;
        }
        caption = "Eyes down...";
    }

    private int shown() { return (int) Math.max(0, Math.min(winDraw + 1, (t - START) / EVERY + 1)); }

    @Override
    protected void step(float dt) {
        int s = shown();
        if (s > winDraw) { caption = "BINGO! " + names.get(winner); ending(3f); }
        else if (s > 0) caption = "Number " + draws.get(s - 1) + "!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int s = t < START ? 0 : shown();
        // ball + history
        int bx = x + 54, by = y + 54;
        disk(g, bx, by, 30, Ui.alpha(0xFF000000, 0.4f));
        if (s > 0) {
            float pop = Ui.easeBack(((t - START) - (s - 1) * EVERY) / 0.3f);
            int r = (int) (24 * Ui.clamp(pop, 0.2f, 1.1f));
            disk(g, bx, by, r, 0xFFFFFFFF);
            disk(g, bx, by, r - 3, 0xFFD83A3A);
            center(g, f, String.valueOf(draws.get(s - 1)), bx, by - 8, 0xFFFFFFFF, 2f);
        }
        int hx = x + 12, hy = y + 100;
        for (int k = 0; k < s; k++) {
            int col = k % 5, row = k / 5;
            g.text(f, String.format("%02d", draws.get(k)), hx + col * 16, hy + row * 11, k == s - 1 ? 0xFFFFE066 : 0xFFCCCCDD, true);
        }
        // cards
        int cols = n <= 2 ? n : 2, rows = (n + cols - 1) / cols;
        int areaX = x + 120, areaW = w - 130, areaY = y + 12, areaH = h - 24;
        int cw = Math.max(40, areaW / cols - 8), chh = Math.max(40, areaH / rows - 6);
        int cell = Math.max(8, Math.min(cw / 3, (chh - 12) / 3));
        for (int p = 0; p < n; p++) {
            int cx = areaX + (p % cols) * (cw + 8), cy = areaY + (p / cols) * (chh + 6);
            Ui.rrect(g, cx, cy, cw, chh, Ui.alpha(0xFFF8F4E8, 0.95f));
            Avatar.draw(g, names.get(p), cx + 3, cy + 2, 9);
            g.text(f, trim(f, names.get(p), cw - 16), cx + 14, cy + 3, 0xFF222222, false);
            int gx = cx + (cw - cell * 3) / 2, gy = cy + 14;
            for (int c = 0; c < 9; c++) {
                int num = card[p][c];
                boolean marked = false;
                for (int k = 0; k < s; k++) if (draws.get(k) == num) { marked = true; break; }
                int px = gx + (c % 3) * cell, py = gy + (c / 3) * cell;
                g.fill(px, py, px + cell - 1, py + cell - 1, marked ? 0xFFFFD0D0 : 0xFFFFFFFF);
                if (marked) disk(g, px + cell / 2, py + cell / 2, cell / 2 - 1, Ui.alpha(0xFFE03030, 0.7f));
                g.text(f, String.valueOf(num), px + 2, py + (cell - 8) / 2, marked ? 0xFFFFFFFF : 0xFF222222, false);
            }
            if (p == winner && s > winDraw) {
                for (int c : winLine) Ui.outline(g, gx + (c % 3) * cell, gy + (c / 3) * cell, cell - 1, cell - 1, Ui.alpha(0xFFFFD700, 0.6f + 0.4f * (float) Math.sin(t * 12)));
                Ui.glow(g, cx, cy, cw, chh, 0xFFFFD700, 4, 1f);
            }
        }
        if (endAt >= 0) celebrate(areaX + areaW / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
