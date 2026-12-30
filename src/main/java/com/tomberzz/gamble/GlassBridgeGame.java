package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A bridge of paired glass panels, one safe and one fragile per pair. Everyone before the winner finds the path the hard way. */
final class GlassBridgeGame extends Minigame {
    private static final int ROWS = 9;
    private static final float HOP = 0.32f;

    private final int n;
    private final int[] real = new int[ROWS];
    private final float[] shatterAt = new float[ROWS];
    private final List<float[]> steps = new ArrayList<>(); // {player, row, lane, t0, falls}
    private final int[] orderIdx;
    private final float[] startAt;
    private final boolean[] gone;
    private float finishAt = -1;

    GlassBridgeGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        gone = new boolean[n];
        java.util.Arrays.fill(shatterAt, -1f);
        for (int r = 0; r < ROWS; r++) real[r] = rng.nextInt(2);
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) order.add(i);
        Collections.shuffle(order, rng);
        orderIdx = new int[n];
        startAt = new float[n];
        int revealed = 0;
        float clock = 1.6f;
        for (int k = 0; k < n; k++) {
            int p = order.get(k);
            orderIdx[p] = k;
            startAt[p] = clock;
            if (p == winner) {
                for (int r = 0; r < ROWS; r++) { steps.add(new float[]{p, r, real[r], clock, 0}); clock += HOP + 0.1f; }
                finishAt = clock + 0.3f;
                clock += 1.2f;
            } else {
                for (int r = 0; r < revealed; r++) { steps.add(new float[]{p, r, real[r], clock, 0}); clock += HOP + 0.1f; }
                steps.add(new float[]{p, revealed, 1 - real[revealed], clock, 1});
                clock += HOP + 0.75f;
                revealed++;
            }
        }
        caption = "Pick the strong glass!";
    }

    @Override
    protected void step(float dt) {
        for (float[] s : steps) {
            if (s[4] == 1 && t >= s[3] + HOP && shatterAt[(int) s[1]] < 0) {
                shatterAt[(int) s[1]] = t;
                gone[(int) s[0]] = true;
                shardsPending.add(new float[]{s[1], s[2]});
                sound("block.glass.break", 0.5f, 1f);
            }
        }
        if (t > finishAt && finishAt > 0) { caption = names.get(winner) + " crosses the bridge!"; ending(3f); }
        else {
            int alive = 0;
            for (int i = 0; i < n; i++) if (!gone[i]) alive++;
            caption = alive + " still in the game";
        }
    }

    private final List<float[]> shardsPending = new ArrayList<>();

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int pw = Math.max(18, (w - 90) / ROWS), ph = Math.max(14, Math.min(34, (h - 70) / 2));
        int bx = x + 54, by = y + h / 2 - ph - 4;
        box(g, x + 4, by - 10, x + 50, by + ph * 2 + 14, 0xFF4A4A5A);
        box(g, bx + ROWS * pw + 6, by - 10, x + w - 4, by + ph * 2 + 14, 0xFF4A4A5A);
        for (int r = 0; r < ROWS; r++) for (int lane = 0; lane < 2; lane++) {
            int px = bx + r * pw, py = by + lane * (ph + 8);
            boolean broken = shatterAt[r] >= 0 && lane != real[r];
            if (broken && t - shatterAt[r] > 0.15f) { g.fill(px, py + ph - 2, px + pw - 3, py + ph, Ui.alpha(0xFF000000, 0.2f)); continue; }
            Ui.rrect(g, px, py, pw - 3, ph, Ui.alpha(0xFF9AD8FF, 0.45f));
            Ui.outline(g, px, py, pw - 3, ph, Ui.alpha(0xFFFFFFFF, 0.7f));
            g.fill(px + 3, py + 2, px + pw / 2, py + 3, Ui.alpha(0xFFFFFFFF, 0.5f));
        }
        for (float[] sp : shardsPending) {
            int px = bx + (int) sp[0] * pw + pw / 2, py = by + (sp[1] == real[(int) sp[0]] ? 1 - (int) sp[1] : (int) sp[1]) * (ph + 8) + ph / 2;
            fx.add(px, by + (1 - real[(int) sp[0]]) * (ph + 8) + ph / 2, 24, 0xFF9AD8FF, 110);
        }
        shardsPending.clear();
        int av = Math.max(10, Math.min(16, ph - 2));
        for (int i = 0; i < n; i++) {
            float ax, ay;
            float lastT = -1;
            float[] cur = null, prev = null;
            for (float[] s : steps) {
                if ((int) s[0] != i) continue;
                if (s[3] <= t) { prev = cur; cur = s; }
            }
            int q = orderIdx[i];
            if (cur == null) { // waiting on the start platform
                ax = x + 8 + (q % 2) * (av + 2); ay = by - 4 + (q / 2) * (av + 2);
            } else {
                float u = Ui.clamp((t - cur[3]) / HOP, 0, 1);
                float tx = bx + cur[1] * pw + pw / 2f - av / 2f, ty = by + cur[2] * (ph + 8) + ph / 2f - av / 2f;
                float fxp = prev == null ? x + 20 : bx + prev[1] * pw + pw / 2f - av / 2f, fyp = prev == null ? by + ph / 2f : by + prev[2] * (ph + 8) + ph / 2f - av / 2f;
                ax = lerp(fxp, tx, u); ay = lerp(fyp, ty, u) - (float) Math.sin(u * Math.PI) * 8f;
                if (cur[4] == 1 && t > cur[3] + HOP + 0.1f) { float fall = t - cur[3] - HOP - 0.1f; ay += fall * fall * 260f; if (ay > y + h) continue; }
                if (i == winner && cur[1] == ROWS - 1 && t > cur[3] + HOP) ax = lerp(ax, bx + ROWS * pw + 14, Ui.clamp((t - cur[3] - HOP) / 0.3f, 0, 1));
            }
            Avatar.draw(g, names.get(i), (int) ax, (int) ay, av);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(bx + ROWS * pw + 20, by + ph, x, y, w);
        fx.draw(g);
    }
}
