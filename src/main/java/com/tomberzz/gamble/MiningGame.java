package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everybody digs a shaft towards the diamonds. Hard ore slows you down; the chosen winner strikes diamond first. */
final class MiningGame extends Minigame {
    private static final int ROWS = 12;
    private static final float START = 1.5f;
    private static final int[] TILE = {0xFF8A5A2A, 0xFF7A7A82, 0xFF2A2A30, 0xFFD8B090, 0xFFE8C030, 0xFFD02020};
    private static final int[] HARD = {0, 1, 3, 3, 3, 3};

    private final int n;
    private final int[][] kind;
    private final float[][] cum;
    private final boolean[][] popped;

    MiningGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        kind = new int[n][ROWS];
        cum = new float[n][ROWS];
        popped = new boolean[n][ROWS];
        float minOther = 999f;
        float[] raw = new float[n], factor = new float[n];
        for (int i = 0; i < n; i++) {
            float acc = 0;
            for (int r = 0; r < ROWS; r++) {
                kind[i][r] = r == ROWS - 1 ? 6 : rng.nextInt(100) < 65 ? rng.nextInt(2) : 2 + rng.nextInt(4);
                float mult = kind[i][r] == 0 ? 0.7f : kind[i][r] == 1 ? 1f : 1.5f;
                acc += 0.62f * mult * (0.85f + rng.nextFloat() * 0.3f);
                cum[i][r] = acc;
            }
            raw[i] = acc;
            factor[i] = 1f + rng.nextFloat() * 0.25f;
            if (i != winner) minOther = Math.min(minOther, raw[i] * factor[i]);
        }
        factor[winner] = n == 1 ? 1f : Math.max(0.5f, (minOther - 1.1f) / raw[winner]);
        for (int i = 0; i < n; i++) for (int r = 0; r < ROWS; r++) cum[i][r] = START + cum[i][r] * factor[i];
        caption = "Dig, dig, dig!";
    }

    private int rowsDone(int i) {
        int c = 0;
        for (int r = 0; r < ROWS; r++) if (t >= cum[i][r]) c++;
        return c;
    }

    @Override
    protected void step(float dt) {
        if (t >= cum[winner][ROWS - 1]) { caption = names.get(winner) + " strikes diamonds!"; ending(3f); }
        else caption = t < START ? "Grab your pickaxes!" : "Dig, dig, dig!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cw = Math.max(18, Math.min(52, (w - 20) / n - 4));
        int th = Math.max(8, (h - 46) / ROWS);
        int ox = x + (w - n * (cw + 4)) / 2, top = y + 26;
        box(g, x + 4, top - 6, x + w - 4, top, 0xFF4AA83A);
        int av = Math.max(10, Math.min(cw - 2, 16));
        for (int i = 0; i < n; i++) {
            int cx = ox + i * (cw + 4);
            int done_ = t < START ? 0 : rowsDone(i);
            for (int r = 0; r < ROWS; r++) {
                int ty = top + r * th;
                if (r < done_) {
                    box(g, cx, ty, cx + cw, ty + th - 1, 0xFF0C0806);
                    if (!popped[i][r]) {
                        popped[i][r] = true;
                        if (kind[i][r] >= 2) fx.add(cx + cw / 2f, ty + th / 2f, kind[i][r] == 6 ? 40 : 8, kind[i][r] == 6 ? 0xFF60F0F0 : TILE[kind[i][r]], 80);
                    }
                    continue;
                }
                int col = kind[i][r] == 6 ? 0xFF60E8E8 : TILE[kind[i][r]];
                box(g, cx, ty, cx + cw, ty + th - 1, kind[i][r] >= 2 && kind[i][r] != 6 ? TILE[1] : col);
                if (kind[i][r] >= 2) for (int k = 0; k < 5; k++) box(g, cx + 2 + (k * 7) % (cw - 4), ty + 1 + (k * 5) % Math.max(1, th - 3), cx + 5 + (k * 7) % (cw - 4), ty + 3 + (k * 5) % Math.max(1, th - 3), col);
                if (kind[i][r] == 6) Ui.outline(g, cx, ty, cw, th - 1, Ui.alpha(0xFFFFFFFF, 0.6f + 0.4f * (float) Math.sin(t * 8)));
            }
            int depth = Math.min(ROWS, done_);
            int ay = top + depth * th - av - 1;
            if (depth == 0) ay = top - av - 2;
            Avatar.draw(g, names.get(i), cx + (cw - av) / 2, ay + (th > av ? 0 : th - av / 2), av);
            if (t >= START && done_ < ROWS) { float sw = (float) Math.sin(t * 16 + i) * 3f; icon(g, "iron_pickaxe", cx + cw - 8 + sw, ay + av - 8, 0.6f); }
            tag(g, f, names.get(i), cx + cw / 2, y + 6, cw + 4, i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
            if (done_ >= ROWS) g.text(f, "DIAMOND!", cx + cw / 2 - 20, ay - 10, 0xFF60F0F0, true);
        }
        icon(g, def.item(), x + w - 22, y + 4, 1f);
        if (endAt >= 0) celebrate(ox + winner * (cw + 4) + cw / 2f, top + ROWS * th, x, y, w);
        fx.draw(g);
    }
}
