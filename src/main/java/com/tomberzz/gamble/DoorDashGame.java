package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Rows of three doors, only one of them real. Players dash through; the wrong door bonks you out. */
final class DoorDashGame extends Minigame {
    private static final int ROWS = 6;
    private static final float START = 1.5f, ROW_T = 1.7f;

    private final int n;
    private final int[] real = new int[ROWS];
    private final int[] deathRow, bx;
    private final int[][] pick;

    DoorDashGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        deathRow = new int[n];
        bx = new int[n];
        pick = new int[n][ROWS];
        for (int r = 0; r < ROWS; r++) real[r] = rng.nextInt(3);
        for (int i = 0; i < n; i++) {
            deathRow[i] = i == winner ? 99 : rng.nextInt(ROWS);
            for (int r = 0; r < ROWS; r++) {
                if (r < deathRow[i] || i == winner) pick[i][r] = real[r];
                else { int p; do { p = rng.nextInt(3); } while (p == real[r]); pick[i][r] = p; }
            }
        }
        caption = "Pick a door!";
    }

    @Override
    protected void step(float dt) {
        if (t >= START + ROWS * ROW_T) { caption = names.get(winner) + " dashes through every door!"; ending(3f); return; }
        if (t >= START) {
            int r = (int) ((t - START) / ROW_T);
            int alive = 0;
            for (int i = 0; i < n; i++) if (deathRow[i] >= r) alive++;
            caption = "Row " + (r + 1) + ": " + alive + " players left";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int rowGap = (h - 36) / ROWS;
        int dw = Math.max(24, Math.min(60, w / 6)), dh = Math.max(14, rowGap - 20);
        int[] doorX = {x + w / 4, x + w / 2, x + w * 3 / 4};
        int[] doorCol = {0xFFD84A4A, 0xFF4AD86A, 0xFF4A8AD8};
        int cur = t < START ? -1 : Math.min(ROWS - 1, (int) ((t - START) / ROW_T));
        boolean finished = t >= START + ROWS * ROW_T;
        for (int r = 0; r < ROWS; r++) {
            int ry = y + h - 22 - (r + 1) * rowGap;
            float lt = t - START - r * ROW_T;
            for (int c = 0; c < 3; c++) {
                int dx = doorX[c] - dw / 2;
                boolean open = lt > 0.5f && c == real[r];
                boolean bonk = lt > 0.5f && lt < 0.9f && c != real[r];
                int col = doorCol[c];
                box(g, dx - 2, ry - 2, dx + dw + 2, ry + dh + 2, 0xFF2A1A0A);
                box(g, dx, ry, dx + dw, ry + dh, open ? 0xFF101018 : col);
                if (!open) { box(g, dx + dw - 8, ry + dh / 2, dx + dw - 4, ry + dh / 2 + 4, 0xFFFFE060); box(g, dx + 3, ry + 3, dx + dw - 3, ry + 5, Ui.alpha(0xFFFFFFFF, 0.25f)); }
                if (open && lt < 1.2f) box(g, dx, ry, dx + dw / 3, ry + dh, Ui.mix(col, 0xFF000000, 0.35f));
                if (bonk) { center(g, f, "BONK!", doorX[c], ry - 10, 0xFFFFE066, 1f); fx.add(doorX[c], ry + dh, 1, 0xFFFFFFFF, 40); }
            }
            g.text(f, "ROW " + (r + 1), x + 6, ry + dh / 2 - 4, Ui.alpha(0xFFFFFFFF, r == cur ? 1f : 0.45f), true);
        }
        int av = Math.max(10, Math.min(16, w / (n + 3)));
        for (int i = 0; i < n; i++) {
            float baseX = x + (i + 0.5f) * (w - 20) / n + 10;
            float px = baseX, py = y + h - 20;
            boolean gone = false;
            for (int r = 0; r <= ROWS - 1; r++) {
                float lt = t - START - r * ROW_T;
                if (t < START || deathRow[i] < r) break;
                int ry = y + h - 22 - (r + 1) * rowGap;
                float doorTx = doorX[pick[i][r]], doorTy = ry + dh + 2;
                float prevY = r == 0 ? y + h - 20 : y + h - 22 - r * rowGap + 6;
                if (lt < 0) break;
                if (lt < 0.5f) { px = lerp(baseX, doorTx, Ui.easeOut(lt / 0.5f)); py = lerp(prevY, doorTy, Ui.easeOut(lt / 0.5f)); }
                else if (deathRow[i] == r) {
                    float u = Ui.clamp((lt - 0.5f) / 0.7f, 0, 1);
                    float dir = pick[i][r] == 0 ? -1 : 1;
                    px = doorTx + dir * u * 40; py = doorTy + u * u * 70;
                    if (u >= 1f) gone = true;
                } else {
                    float u = Ui.clamp((lt - 0.5f) / 0.7f, 0, 1);
                    float ny = r + 1 < ROWS ? y + h - 22 - (r + 1) * rowGap + 4 : ry - 6;
                    px = lerp(doorTx, baseX, Ui.easeOut(u)); py = lerp(doorTy, ny, Ui.easeOut(u));
                }
            }
            if (gone) continue;
            Avatar.draw(g, names.get(i), (int) px - av / 2, (int) py - av / 2, av);
            if (i == winner && endAt >= 0) tag(g, f, names.get(i), (int) px, (int) py - av, 90, 0xFFFFD700);
        }
        icon(g, def.item(), x + w - 22, y + 6, 1f);
        if (endAt >= 0) celebrate(x + w / 2f, y + 20, x, y, w);
        fx.draw(g);
    }
}
