package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A winding chain of dominoes, each with a player on top. They topple one after another; the last one stays standing. */
final class DominoGame extends Minigame {
    private static final float FALL = 0.38f, GAP = 0.42f, START = 1.8f;

    private final int n;
    private final int[] chain;

    DominoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        chain = new int[n];
        for (int k = 0; k < others.size(); k++) chain[k] = others.get(k);
        chain[n - 1] = winner;
        caption = "One push is all it takes...";
    }

    private float fallStart(int k) { return START + k * GAP; }

    @Override
    protected void step(float dt) {
        float lastFall = fallStart(Math.max(0, n - 2)) + FALL;
        if (n == 1 || t > lastFall + 1.1f) { caption = names.get(winner) + " is still standing!"; ending(3f); }
        else if (t > START) caption = "Down they go...";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int rows = n > 6 ? 2 : 1;
        int perRow = (int) Math.ceil(n / (double) rows);
        int dw = Math.max(8, Math.min(14, (w - 30) / Math.max(1, perRow) / 2)), dh = Math.max(26, Math.min(46, (h - 50) / (rows + 1)));
        int av = Math.max(10, Math.min(18, dw + 6));
        float[] px = new float[n], py = new float[n];
        for (int k = 0; k < n; k++) {
            int row = k / perRow, col = k % perRow;
            int c = row % 2 == 0 ? col : perRow - 1 - col;
            px[k] = x + 18 + (perRow <= 1 ? (w - 36) / 2f : c * (w - 36f - dw) / (perRow - 1));
            py[k] = y + h * 0.35f + dh + row * (dh + av + 14);
        }
        for (int k = 0; k < n; k++) {
            float dir = k + 1 < n ? (px[k + 1] >= px[k] ? 1f : -1f) : (k > 0 ? (px[k] - px[k - 1] >= 0 ? 1f : -1f) : 1f);
            float u = Ui.clamp((t - fallStart(k)) / FALL, 0, 1);
            boolean isWinner = k == n - 1;
            float wob = 0f;
            if (isWinner && n > 1) {
                float since = t - (fallStart(n - 2) + FALL * 0.7f);
                if (since > 0 && since < 0.9f) wob = (float) Math.sin(since * 40) * 2.2f * (1 - since / 0.9f);
                u = 0f;
            }
            int col = Ui.mix(0xFFF4F4F4, def.c1(), 0.15f);
            for (int yy = 0; yy < dh; yy++) {
                float off = u * (dh - yy) * dir * 0.95f + wob * (dh - yy) / dh;
                float shrink = 1f - 0.8f * u;
                int ry = (int) (py[k] - yy * shrink);
                g.fill((int) (px[k] + off), ry, (int) (px[k] + off) + dw, ry + 1, yy % 8 == 0 ? 0xFF222222 : col);
            }
            float topOff = u * dh * dir * 0.95f + wob;
            float topY = py[k] - dh * (1f - 0.8f * u);
            Avatar.draw(g, names.get(chain[k]), (int) (px[k] + topOff + dw / 2f - av / 2f), (int) (topY - av - 1), av);
            if (isWinner && endAt >= 0) { g.fill((int) px[k] - 2, (int) topY - av - 7, (int) px[k] + dw + 2, (int) topY - av - 4, 0xFFFFD700); tag(g, f, names.get(winner), (int) px[k] + dw / 2, (int) topY - av - 20, 90, 0xFFFFD700); }
            if (u > 0.95f && u < 1f) fx.add(px[k] + dir * dh * 0.8f, py[k] - 2, 4, 0xFFDDDDDD, 50);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(px[n - 1], py[n - 1] - dh, x, y, w);
        fx.draw(g);
    }
}
