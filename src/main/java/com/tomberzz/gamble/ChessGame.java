package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Every player is a chess piece on a real board. Pieces capture each other until only the chosen winner is left. */
final class ChessGame extends Minigame {
    private static final String[] TYPES = {"K", "Q", "R", "R", "B", "B", "N", "N", "P", "P", "P", "P"};
    private static final float DUR = 0.9f;

    private final int n;
    private final int[] sq, vic, cap;
    private final boolean[] out;
    private final float[] evT;
    private final List<Integer> hits = new ArrayList<>();
    private int applied;

    ChessGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        sq = new int[n];
        out = new boolean[n];
        List<Integer> squares = new ArrayList<>();
        for (int i = 0; i < 64; i++) squares.add(i);
        Collections.shuffle(squares, rng);
        for (int i = 0; i < n; i++) sq[i] = squares.get(i);
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        int m = others.size();
        vic = new int[m];
        cap = new int[m];
        evT = new float[m];
        boolean[] alive = new boolean[n];
        java.util.Arrays.fill(alive, true);
        for (int k = 0; k < m; k++) {
            vic[k] = others.get(k);
            evT[k] = 2f + k * 1.4f;
            if (k == m - 1) cap[k] = winner;
            else {
                int c;
                do { c = rng.nextInt(n); } while (!alive[c] || c == vic[k]);
                cap[k] = c;
            }
            alive[vic[k]] = false;
        }
        caption = "The game begins...";
    }

    @Override
    protected void step(float dt) {
        while (applied < vic.length && t >= evT[applied] + DUR) {
            int v = vic[applied], c = cap[applied];
            sq[c] = sq[v];
            out[v] = true;
            hits.add(sq[v]);
            sound("block.anvil.land", 0.25f, 1.5f);
            applied++;
        }
        if (applied >= vic.length) { caption = "Checkmate! " + names.get(winner) + " wins!"; ending(3f); }
        else caption = (n - applied) + " pieces left";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(12, Math.min((w - 20) / 8, (h - 16) / 8));
        int ox = x + (w - cs * 8) / 2, oy = y + (h - cs * 8) / 2;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                g.fill(ox + c * cs, oy + r * cs, ox + (c + 1) * cs, oy + (r + 1) * cs, (r + c) % 2 == 0 ? def.c1() : def.c2());
        Ui.outline(g, ox - 1, oy - 1, cs * 8 + 2, cs * 8 + 2, 0xFF000000);
        for (int s : hits) fx.add(ox + (s % 8 + 0.5f) * cs, oy + (s / 8 + 0.5f) * cs, 14, 0xFFFFD060, 100);
        hits.clear();
        int mover = applied < vic.length && t >= evT[applied] ? cap[applied] : -1;
        float u = mover >= 0 ? Ui.clamp((t - evT[applied]) / DUR, 0, 1) : 0f;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            float cxp = (sq[i] % 8 + 0.5f) * cs, cyp = (sq[i] / 8 + 0.5f) * cs;
            float lift = 0f;
            if (i == mover) {
                int to = sq[vic[applied]];
                cxp = lerp(cxp, (to % 8 + 0.5f) * cs, u);
                cyp = lerp(cyp, (to / 8 + 0.5f) * cs, u);
                lift = (float) Math.sin(u * Math.PI) * cs * 0.6f;
            }
            if (applied < vic.length && vic[applied] == i && mover >= 0 && u > 0.75f) continue;
            int av = (int) (cs * 0.72f);
            int px = ox + (int) cxp - av / 2, py = oy + (int) (cyp - lift) - av / 2;
            if (lift > 0) g.fill(ox + (int) cxp - av / 2, oy + (int) cyp + av / 3, ox + (int) cxp + av / 2, oy + (int) cyp + av / 3 + 2, Ui.alpha(0xFF000000, 0.35f));
            Ui.rrect(g, px - 1, py - 1, av + 2, av + 2, i % 2 == 0 ? 0xFFF4F0E0 : 0xFF222228);
            Avatar.draw(g, names.get(i), px, py, av);
            String tp = TYPES[i % TYPES.length];
            g.text(f, tp, px + av - 5, py + av - 7, i % 2 == 0 ? 0xFF222228 : 0xFFF4F0E0, true);
            if (i == winner && endAt >= 0) Ui.outline(g, px - 2, py - 2, av + 4, av + 4, 0xFFFFD700);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
