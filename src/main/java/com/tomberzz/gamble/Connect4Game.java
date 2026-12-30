package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A real Connect Four game, replayed from random play until the chosen winner connects four. */
final class Connect4Game extends Minigame {
    private static final int COLS = 7, ROWS = 6;

    private final int opp;
    private final boolean winnerFirst;
    private final List<int[]> drops = new ArrayList<>(); // {col, row, player(0/1)}
    private final List<int[]> win = new ArrayList<>();

    Connect4Game(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        opp = opponent();
        boolean wf = true;
        for (int attempt = 0; attempt < 800 && win.isEmpty(); attempt++) {
            wf = rng.nextBoolean();
            drops.clear();
            int[][] b = new int[COLS][ROWS];
            int[] h = new int[COLS];
            int turn = 1;
            List<int[]> line = null;
            for (int mvs = 0; mvs < COLS * ROWS && line == null; mvs++) {
                int c;
                do { c = rng.nextInt(COLS); } while (h[c] >= ROWS);
                int r = h[c]++;
                b[c][r] = turn;
                drops.add(new int[]{c, r, turn == 1 ? 0 : 1});
                line = check(b, c, r, turn);
                if (line == null) turn = -turn;
            }
            if (line != null && ((turn == 1) == wf)) win.addAll(line);
        }
        if (win.isEmpty()) { // fallback: four in a row on the bottom
            drops.clear(); wf = true;
            int[] cs = {0, 6, 1, 6, 2, 5, 3};
            for (int k = 0; k < cs.length; k++) { int r = 0; for (int[] dd : drops) if (dd[0] == cs[k]) r++; drops.add(new int[]{cs[k], r, k % 2}); }
            for (int c = 0; c < 4; c++) win.add(new int[]{c, 0});
        }
        winnerFirst = wf;
        caption = names.get(winner) + " vs " + names.get(opp);
    }

    private List<int[]> check(int[][] b, int c, int r, int p) {
        int[][] ds = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int[] d : ds) {
            List<int[]> cells = new ArrayList<>();
            cells.add(new int[]{c, r});
            for (int s = -1; s <= 1; s += 2) {
                int x = c + d[0] * s, y = r + d[1] * s;
                while (x >= 0 && y >= 0 && x < COLS && y < ROWS && b[x][y] == p) { cells.add(new int[]{x, y}); x += d[0] * s; y += d[1] * s; }
            }
            if (cells.size() >= 4) return cells.subList(0, 4);
        }
        return null;
    }

    @Override
    protected void step(float dt) {
        int shown = (int) Math.max(0, (t - 1.5f) / 0.6f);
        if (shown >= drops.size()) { caption = names.get(winner) + " connects four!"; ending(3f); }
        else if (t > 1.5f) caption = ((drops.get(shown)[2] == 0) == winnerFirst ? names.get(winner) : names.get(opp)) + " drops a disc";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(14, Math.min((w - 150) / COLS, (h - 56) / ROWS));
        int ox = x + (w - cs * COLS) / 2, oy = y + 14;
        Ui.rrect(g, ox - 4, oy - 4, cs * COLS + 8, cs * ROWS + 8, 0xFF1F4FA8);
        for (int c = 0; c < COLS; c++) for (int r = 0; r < ROWS; r++) disk(g, ox + c * cs + cs / 2, oy + (ROWS - 1 - r) * cs + cs / 2, cs / 2 - 2, 0xFF0A1E4A);
        for (int m = 0; m < drops.size(); m++) {
            float age = t - 1.5f - m * 0.6f;
            if (age < 0) break;
            int[] d = drops.get(m);
            float u = Ui.clamp(age / 0.5f, 0, 1);
            float fall = Ui.bounceOut(u);
            int cx = ox + d[0] * cs + cs / 2;
            int cy = (int) lerp(oy - cs, oy + (ROWS - 1 - d[1]) * cs + cs / 2, fall);
            boolean first = d[2] == 0;
            disk(g, cx, cy, cs / 2 - 2, first ? 0xFFE03030 : 0xFFF0D020);
        }
        if (endAt >= 0) for (int[] c : win) {
            int cx = ox + c[0] * cs + cs / 2, cy = oy + (ROWS - 1 - c[1]) * cs + cs / 2;
            Ui.outline(g, cx - cs / 2 + 1, cy - cs / 2 + 1, cs - 2, cs - 2, Ui.alpha(0xFFFFFFFF, 0.5f + 0.5f * (float) Math.sin(t * 12)));
        }
        int redP = winnerFirst ? winner : opp, yelP = winnerFirst ? opp : winner;
        Avatar.draw(g, names.get(redP), x + 10, y + h / 2 - 18, 24);
        disk(g, x + 22, y + h / 2 + 18, 5, 0xFFE03030);
        tag(g, f, names.get(redP), x + 22, y + h / 2 - 30, 70, 0xFFFFFFFF);
        Avatar.draw(g, names.get(yelP), x + w - 34, y + h / 2 - 18, 24);
        disk(g, x + w - 22, y + h / 2 + 18, 5, 0xFFF0D020);
        tag(g, f, names.get(yelP), x + w - 22, y + h / 2 - 30, 70, 0xFFFFFFFF);
        crowd(g, f, x, y + h - 16, w, winner, opp);
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
