package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A slot machine whose reels show the players' faces. All three stop on the winner for the jackpot. */
final class SlotGame extends Minigame {
    private static final float LEVER = 1.5f;

    private final int n;
    private final float[] stopAt = {4.2f, 5.5f, 6.8f};
    private final int[] p0 = new int[3], kk = new int[3];
    private final float[] pos = new float[3];
    private boolean[] stopped = new boolean[3];

    SlotGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = Math.max(1, names.size());
        for (int r = 0; r < 3; r++) {
            p0[r] = rng.nextInt(n);
            int base = 26 + r * 12;
            int k = base;
            while (((p0[r] + k) % n) != winner) k++;
            kk[r] = k;
        }
        caption = "Pull the lever!";
    }

    @Override
    protected void step(float dt) {
        int done3 = 0;
        for (int r = 0; r < 3; r++) {
            float u = Ui.clamp((t - LEVER - 0.3f) / (stopAt[r] - LEVER - 0.3f), 0, 1);
            float e = 1f - (float) Math.pow(1f - u, 3);
            float np = p0[r] + kk[r] * e;
            if ((int) np != (int) pos[r] && u < 1f) sound("block.note_block.hat", 0.15f, 1.5f);
            pos[r] = np;
            if (u >= 1f) { done3++; if (!stopped[r]) { stopped[r] = true; sound("block.anvil.land", 0.3f, 1.6f); } }
        }
        if (done3 == 3) { caption = "JACKPOT! " + names.get(winner); ending(3.2f); }
        else caption = t < LEVER ? "Pull the lever!" : "Spinning...";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cell = Math.max(24, Math.min(46, (h - 60) / 3));
        int reelW = cell + 8, total = reelW * 3 + 20;
        int bx = x + (w - total) / 2 - 12, by = y + (h - cell * 3) / 2 - 2;
        Ui.rrect(g, bx - 10, by - 18, total + 20, cell * 3 + 36, 0xFFB02020);
        Ui.outline(g, bx - 10, by - 18, total + 20, cell * 3 + 36, 0xFFFFD700);
        center(g, f, "JACKPOT", bx + total / 2, by - 14, 0xFFFFE066, 1.2f);
        for (int r = 0; r < 3; r++) {
            int rx = bx + r * (reelW + 6);
            box(g, rx, by, rx + reelW, by + cell * 3, 0xFFF4F0E0);
            float p = pos[r];
            int base = (int) Math.floor(p);
            for (int d = -2; d <= 2; d++) {
                int idx = base + d;
                float off = (idx - p) + 1f; // 0..2 inside the window
                int sy = by + (int) (off * cell);
                int sym = ((idx % n) + n) % n;
                Avatar.draw(g, names.get(sym), rx + (reelW - (cell - 8)) / 2, sy + 4, cell - 8);
            }
            box(g, rx, by - 20, rx + reelW, by, 0xFFB02020); // hide anything above the window
            box(g, rx, by + cell * 3, rx + reelW, by + cell * 3 + 20, 0xFFB02020);
        }
        Ui.outline(g, bx - 2, by + cell - 1, total - 6, cell + 2, Ui.alpha(0xFFFF2020, 0.8f));
        // lever
        int lx = bx + total + 14;
        float pull = Ui.clamp((t - LEVER + 0.2f) / 0.45f, 0, 1) * (t < LEVER + 0.5f ? 1f : Ui.clamp(1f - (t - LEVER - 0.5f) / 0.4f, 0, 1));
        box(g, lx, by + 6, lx + 4, by + 6 + cell, 0xFFCCCCCC);
        disk(g, lx + 2, by + 6 + (int) (pull * cell * 0.9f), 6, 0xFFE02020);
        if (endAt >= 0) {
            float blink = 0.5f + 0.5f * (float) Math.sin(t * 14);
            Ui.glow(g, bx - 10, by - 18, total + 20, cell * 3 + 36, 0xFFFFD700, 5, blink);
            celebrate(bx + total / 2f, by + cell * 1.5f, x, y, w);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        fx.draw(g);
    }
}
