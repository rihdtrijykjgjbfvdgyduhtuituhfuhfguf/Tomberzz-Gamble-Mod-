package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A small Snakes & Ladders board. Dice are simulated until the chosen winner reaches the top first. */
final class SnakesGame extends Minigame {
    private static final int N = 5, END = N * N;
    private static final int[][] JUMPS = {{2, 9}, {7, 16}, {12, 20}, {15, 4}, {19, 8}, {23, 13}};
    private static final float START = 1.4f;

    private final int n;
    private final List<int[]> turns = new ArrayList<>(); // {player, roll, from, landed, finalPos}
    private final List<Float> starts = new ArrayList<>();
    private final List<Float> lens = new ArrayList<>();

    SnakesGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<int[]> best = null;
        for (int attempt = 0; attempt < 5000; attempt++) {
            List<int[]> mv = new ArrayList<>();
            int[] pos = new int[n];
            int turn = 0, win = -1;
            while (win < 0 && mv.size() < 200) {
                int p = turn % n;
                int roll = 1 + rng.nextInt(6);
                int from = pos[p], landed = from + roll;
                if (landed > END) landed = from;
                int fin = landed;
                for (int[] j : JUMPS) if (j[0] == landed) fin = j[1];
                pos[p] = fin;
                mv.add(new int[]{p, roll, from, landed, fin});
                if (fin == END) win = p;
                turn++;
            }
            if (win == winner && (best == null || mv.size() < best.size())) { best = mv; if (mv.size() <= 22) break; }
        }
        if (best == null) { best = new ArrayList<>(); for (int s = 0; s < 5; s++) best.add(new int[]{winner, 6, s * 5, Math.min(END, s * 5 + 5), Math.min(END, s * 5 + 5)}); }
        turns.addAll(best);
        float clock = START;
        for (int[] tr : turns) {
            float len = 0.45f + 0.09f * tr[1] + (tr[4] != tr[3] ? 0.5f : 0f) + 0.15f;
            starts.add(clock); lens.add(len); clock += len;
        }
        caption = "Roll the dice!";
    }

    private int[] cellXY(int pos) { // pos 1..25, serpentine from the bottom-left
        int idx = pos - 1, row = idx / N, col = idx % N;
        if (row % 2 == 1) col = N - 1 - col;
        return new int[]{col, N - 1 - row};
    }

    @Override
    protected void step(float dt) {
        float end = starts.get(starts.size() - 1) + lens.get(lens.size() - 1);
        if (t >= end) { caption = names.get(winner) + " reaches the top!"; ending(3f); }
        else if (t >= START) {
            int k = cur();
            caption = names.get(turns.get(k)[0]) + " rolls a " + turns.get(k)[1];
        }
    }

    private int cur() {
        int k = 0;
        for (int i = 0; i < turns.size(); i++) if (t >= starts.get(i)) k = i;
        return k;
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(20, Math.min((h - 24) / N, (w - 130) / N));
        int ox = x + 14, oy = y + (h - cs * N) / 2;
        for (int pos = 1; pos <= END; pos++) {
            int[] c = cellXY(pos);
            int col = (c[0] + c[1]) % 2 == 0 ? Ui.mix(def.c1(), 0xFFFFFFFF, 0.1f) : Ui.mix(def.c1(), 0xFF000000, 0.12f);
            g.fill(ox + c[0] * cs, oy + c[1] * cs, ox + (c[0] + 1) * cs - 1, oy + (c[1] + 1) * cs - 1, col);
            g.text(f, String.valueOf(pos), ox + c[0] * cs + 2, oy + c[1] * cs + 2, 0xFFFFFFFF, false);
        }
        for (int[] j : JUMPS) {
            int[] a = cellXY(j[0]), b = cellXY(j[1]);
            float ax = ox + (a[0] + 0.5f) * cs, ay = oy + (a[1] + 0.5f) * cs, bx = ox + (b[0] + 0.5f) * cs, by = oy + (b[1] + 0.5f) * cs;
            boolean ladder = j[1] > j[0];
            if (ladder) { line(g, ax - 3, ay, bx - 3, by, 0xFFB0763A, 2); line(g, ax + 3, ay, bx + 3, by, 0xFFB0763A, 2); for (int k = 1; k < 5; k++) line(g, lerp(ax - 3, bx - 3, k / 5f), lerp(ay, by, k / 5f), lerp(ax + 3, bx + 3, k / 5f), lerp(ay, by, k / 5f), 0xFFD8A060, 1); }
            else {
                int steps = 14;
                float px = ax, py = ay;
                for (int k = 1; k <= steps; k++) {
                    float u = k / (float) steps;
                    float nx = lerp(ax, bx, u) + (float) Math.sin(u * 12) * 4f, ny = lerp(ay, by, u);
                    line(g, px, py, nx, ny, 0xFF3AB84A, 3);
                    px = nx; py = ny;
                }
                disk(g, (int) ax, (int) ay, 4, 0xFFE03030);
            }
        }
        int k = t < START ? -1 : cur();
        for (int p = 0; p < n; p++) {
            int pos = 0;
            float anim = 0f;
            int from = 0;
            for (int i = 0; i <= (k < 0 ? -1 : k); i++) {
                int[] tr = turns.get(i);
                if (tr[0] != p) continue;
                if (i < k) pos = tr[4]; else { from = tr[2]; pos = tr[4]; }
            }
            float px, py;
            int av = Math.max(8, cs / 2 - 1);
            if (k >= 0 && turns.get(k)[0] == p) {
                int[] tr = turns.get(k);
                float lt = t - starts.get(k);
                float hopT = 0.45f, hopLen = 0.09f * tr[1];
                int showPos;
                if (lt < hopT) showPos = tr[2];
                else if (lt < hopT + hopLen) showPos = tr[2] + Math.min(tr[1], 1 + (int) ((lt - hopT) / 0.09f));
                else showPos = lt < hopT + hopLen + (tr[4] != tr[3] ? 0.5f : 0f) * 0.4f ? tr[3] : tr[4];
                if (showPos > END) showPos = tr[2];
                int[] c = showPos == 0 ? new int[]{-1, N - 1} : cellXY(showPos);
                px = ox + (c[0] + 0.5f) * cs + (p % 2 == 0 ? -5 : 5); py = oy + (c[1] + 0.5f) * cs + (p / 2 == 0 ? -4 : 5);
                if (lt < hopT) { // dice
                    int face = 1 + (int) (t * 20) % 6;
                    int dx = x + w - 70, dy = y + h / 2 - 12;
                    Ui.rrect(g, dx, dy, 24, 24, 0xFFFFFFFF);
                    g.text(f, String.valueOf(face), dx + 9, dy + 8, 0xFF222222, false);
                } else {
                    int dx = x + w - 70, dy = y + h / 2 - 12;
                    Ui.rrect(g, dx, dy, 24, 24, 0xFFFFFFFF);
                    g.text(f, String.valueOf(tr[1]), dx + 9, dy + 8, 0xFFD02020, false);
                }
            } else {
                int[] c = pos == 0 ? new int[]{-1, N - 1} : cellXY(pos);
                px = ox + (c[0] + 0.5f) * cs + (p % 2 == 0 ? -5 : 5); py = oy + (c[1] + 0.5f) * cs + (p / 2 == 0 ? -4 : 5);
            }
            Avatar.draw(g, names.get(p), (int) px - av / 2, (int) py - av / 2, av);
        }
        int lx = x + w - 120;
        for (int p = 0; p < n; p++) {
            Avatar.draw(g, names.get(p), lx, y + 10 + p * 16, 12);
            g.text(f, trim(f, names.get(p), 90), lx + 16, y + 12 + p * 16, p == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(ox + cs * 2.5f, oy + cs * 0.5f, x, y, w);
        fx.draw(g);
    }
}
