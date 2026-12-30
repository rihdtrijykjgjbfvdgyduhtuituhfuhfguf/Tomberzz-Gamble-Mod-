package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everybody parachutes towards a target. The chosen winner lands closest to the bullseye. */
final class SkydiveGame extends Minigame {
    private final int n;
    private final float[] off, startX, land, begin, drift;
    private final boolean[] landedFx;

    SkydiveGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        off = new float[n]; startX = new float[n]; land = new float[n]; begin = new float[n]; drift = new float[n];
        landedFx = new boolean[n];
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        int m = others.size();
        for (int k = 0; k < m; k++) {
            int i = others.get(k);
            float dist = 0.12f + 0.8f * (k + rng.nextFloat() * 0.6f) / Math.max(1, m);
            off[i] = (rng.nextBoolean() ? 1 : -1) * dist;
            land[i] = 5.0f + k * (3.2f / Math.max(1, m)) + rng.nextFloat() * 0.5f;
        }
        off[winner] = (rng.nextFloat() - 0.5f) * 0.03f;
        land[winner] = 9.0f;
        for (int i = 0; i < n; i++) { begin[i] = 1.2f + rng.nextFloat() * 1.2f; startX[i] = rng.nextFloat() * 1.6f - 0.8f; drift[i] = rng.nextFloat() * 6.28f; }
        caption = "Everybody out!";
    }

    @Override
    protected void step(float dt) {
        int landed = 0;
        for (int i = 0; i < n; i++) if (t >= land[i]) landed++;
        if (t >= land[winner] + 0.2f) { caption = names.get(winner) + " nails the bullseye!"; ending(3f); }
        else caption = landed + " landed";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF4A8AE0, 0xFFC8E8FF);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.3f));
        for (int k = 0; k < 5; k++) { int cxp = x + (int) (((k * 61 + t * 6) % (w + 80)) - 40), cyp = y + 20 + k * 22; disk(g, cxp, cyp, 10, Ui.alpha(0xFFFFFFFF, 0.7f)); disk(g, cxp + 12, cyp + 3, 8, Ui.alpha(0xFFFFFFFF, 0.7f)); }
        int ground = y + h - 22, cx = x + w / 2;
        box(g, x, ground, x + w, y + h, 0xFF4AA83A);
        int tr = Math.min(w / 8, 40);
        disk(g, cx, ground + 2, tr, 0xFFFFFFFF); disk(g, cx, ground + 2, tr * 3 / 4, 0xFFE03030); disk(g, cx, ground + 2, tr / 2, 0xFFFFFFFF); disk(g, cx, ground + 2, tr / 4, 0xFFE03030);
        box(g, x, ground - 2, x + w, ground + 4, Ui.alpha(0xFF3A8A2A, 0.0f));
        int av = Math.max(10, Math.min(16, w / (n + 4)));
        for (int i = 0; i < n; i++) {
            if (t < begin[i]) continue;
            float u = Ui.clamp((t - begin[i]) / (land[i] - begin[i]), 0, 1);
            float e = 1f - (1f - u) * (1f - u) * 0.35f * (1f - u) - (1f - u) * 0f;
            float px = x + w / 2f + lerp(startX[i], off[i], Ui.easeOut(u * 0.9f + 0.1f * u)) * w * 0.45f + (float) Math.sin(t * 1.6 + drift[i]) * 8f * (1 - u);
            float py = lerp(y - 12, ground - av, u * (0.55f + 0.45f * u));
            boolean down = t >= land[i];
            int col = 0xFF000000 | java.awt.Color.HSBtoRGB((i * 0.21f) % 1f, 0.65f, 0.95f);
            if (!down) {
                int cr = av;
                for (int dy = 0; dy <= cr * 2 / 3; dy += 1) { int ww = (int) (cr * Math.sqrt(Math.max(0, 1.0 - (double) (cr * 2 / 3 - dy) * (cr * 2 / 3 - dy) / ((cr * 2 / 3.0) * (cr * 2 / 3.0))))); g.fill((int) px - ww, (int) py - cr - 4 + dy, (int) px + ww, (int) py - cr - 3 + dy, col); }
                line(g, px - cr, py - cr + 2, px, py, Ui.alpha(0xFFFFFFFF, 0.8f), 1);
                line(g, px + cr, py - cr + 2, px, py, Ui.alpha(0xFFFFFFFF, 0.8f), 1);
            } else {
                box(g, px - av, py + av - 3, px + av, py + av, col);
                if (!landedFx[i]) { landedFx[i] = true; fx.add(px, py + av, 10, 0xFFC8E8A0, 70); sound("block.grass.step", 0.3f, 1f); }
            }
            Avatar.draw(g, names.get(i), (int) px - av / 2, (int) py, av);
            if (down) {
                String d = String.format("%.1fm", Math.abs(off[i]) * 60);
                g.text(f, d, (int) px - f.width(d) / 2, (int) py - 12, i == winner ? 0xFFFFD700 : 0xFFFFFFFF, true);
            }
            if (i == winner && endAt >= 0) tag(g, f, names.get(i), (int) px, (int) py - 24, 90, 0xFFFFD700);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(cx, ground - 20, x, y, w);
        fx.draw(g);
    }
}
