package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Two fleets, two grids. Shots are simulated until the chosen winner sinks the other fleet first. */
final class BattleshipGame extends Minigame {
    private static final int N = 6;
    private static final int[] SHIPS = {3, 2, 2};

    private final int opp;
    private final boolean[][][] ship = new boolean[2][N][N]; // [side][x][y]: side 0 = winner's fleet
    private final List<int[]> shots = new ArrayList<>(); // {shooterSide, x, y, hit}

    BattleshipGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        opp = opponent();
        for (int s = 0; s < 2; s++) place(s);
        for (int attempt = 0; attempt < 400; attempt++) {
            shots.clear();
            List<Integer> orderA = new ArrayList<>(), orderB = new ArrayList<>();
            for (int i = 0; i < N * N; i++) { orderA.add(i); orderB.add(i); }
            Collections.shuffle(orderA, rng);
            Collections.shuffle(orderB, rng);
            int hitsA = 0, hitsB = 0, ia = 0, ib = 0, side = rng.nextInt(2);
            int need = 7;
            int result = -1;
            while (result < 0 && (ia < N * N || ib < N * N)) {
                if (side == 0 && ia < N * N) {
                    int c = orderA.get(ia++); int x = c % N, y = c / N;
                    boolean hit = ship[1][x][y]; if (hit) hitsA++;
                    shots.add(new int[]{0, x, y, hit ? 1 : 0});
                    if (hitsA == need) result = 0;
                } else if (side == 1 && ib < N * N) {
                    int c = orderB.get(ib++); int x = c % N, y = c / N;
                    boolean hit = ship[0][x][y]; if (hit) hitsB++;
                    shots.add(new int[]{1, x, y, hit ? 1 : 0});
                    if (hitsB == need) result = 1;
                }
                side = 1 - side;
            }
            if (result == 0) break; // side 0 (the chosen winner) sank the fleet first
        }
        caption = names.get(winner) + " vs " + names.get(opp);
    }

    private void place(int s) {
        for (int len : SHIPS) {
            while (true) {
                boolean hor = rng.nextBoolean();
                int x = rng.nextInt(hor ? N - len + 1 : N), y = rng.nextInt(hor ? N : N - len + 1);
                boolean ok = true;
                for (int k = 0; k < len; k++) if (ship[s][hor ? x + k : x][hor ? y : y + k]) ok = false;
                if (!ok) continue;
                for (int k = 0; k < len; k++) ship[s][hor ? x + k : x][hor ? y : y + k] = true;
                break;
            }
        }
    }

    @Override
    protected void step(float dt) {
        int shown = (int) Math.max(0, (t - 1.5f) / 0.38f);
        if (shown >= shots.size()) { caption = names.get(winner) + " sank the whole fleet!"; ending(3f); }
        else if (t > 1.5f) caption = names.get(shots.get(shown)[0] == 0 ? winner : opp) + " fires!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(10, Math.min((w - 60) / (N * 2), (h - 60) / N));
        int gap = Math.max(20, (w - cs * N * 2) / 3);
        int shown = (int) Math.max(0, Math.min(shots.size(), (t - 1.5f) / 0.38f + 1));
        for (int s = 0; s < 2; s++) {
            int ox = x + gap + s * (cs * N + gap), oy = y + 26;
            int who = s == 0 ? winner : opp;
            Avatar.draw(g, names.get(who), ox, y + 6, 14);
            g.text(f, trim(f, names.get(who), cs * N - 18), ox + 17, y + 10, 0xFFFFFFFF, true);
            for (int gx = 0; gx < N; gx++) for (int gy = 0; gy < N; gy++)
                g.fill(ox + gx * cs, oy + gy * cs, ox + (gx + 1) * cs - 1, oy + (gy + 1) * cs - 1, Ui.alpha(0xFF0A2A4A, 0.9f));
            for (int k = 0; k < shown; k++) {
                int[] sh = shots.get(k);
                if (sh[0] == s) continue; // shots at THIS grid come from the other side
                int cx = ox + sh[1] * cs, cy = oy + sh[2] * cs;
                if (sh[3] == 1) { g.fill(cx, cy, cx + cs - 1, cy + cs - 1, 0xFFC03030); g.fill(cx + cs / 3, cy + cs / 3, cx + cs * 2 / 3, cy + cs * 2 / 3, 0xFFFFC060); }
                else g.fill(cx + cs / 3, cy + cs / 3, cx + cs * 2 / 3, cy + cs * 2 / 3, 0xFFDDEEFF);
                if (k == shown - 1 && t - 1.5f - k * 0.38f < 0.3f) Ui.outline(g, cx - 1, cy - 1, cs + 1, cs + 1, 0xFFFFFFFF);
                if (k == shown - 1 && sh[3] == 1 && t - 1.5f - k * 0.38f < 0.05f) fx.add(cx + cs / 2f, cy + cs / 2f, 10, 0xFFFF9040, 80);
            }
        }
        crowd(g, f, x, y + h - 16, w, winner, opp);
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
