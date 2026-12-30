package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A sumo ring. One by one players are rammed out of the circle; the chosen winner pushes the last one out. */
final class SumoGame extends Minigame {
    private static final float DASH = 0.35f, FLY = 0.7f;

    private final int n;
    private final float[] px, py, sx, sy; // positions in ring units (-1..1)
    private final boolean[] out;
    private final int[] vic, atk;
    private final float[] evT;
    private final float[][] flyDir;
    private final float[] outAt;
    private int applied;

    SumoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        px = new float[n]; py = new float[n]; sx = new float[n]; sy = new float[n]; out = new boolean[n]; outAt = new float[n];
        flyDir = new float[n][2];
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n + 0.4, r = n == 1 ? 0 : 0.55;
            px[i] = sx[i] = (float) (Math.cos(a) * r); py[i] = sy[i] = (float) (Math.sin(a) * r);
        }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        int m = others.size();
        vic = new int[m]; atk = new int[m]; evT = new float[m];
        boolean[] alive = new boolean[n];
        java.util.Arrays.fill(alive, true);
        for (int k = 0; k < m; k++) {
            vic[k] = others.get(k);
            evT[k] = 2f + k * 1.7f;
            if (k == m - 1) atk[k] = winner;
            else { int a; do { a = rng.nextInt(n); } while (!alive[a] || a == vic[k]); atk[k] = a; }
            alive[vic[k]] = false;
        }
        caption = "Hakkeyoi!";
    }

    @Override
    protected void step(float dt) {
        for (int i = 0; i < n; i++) if (!out[i]) { // idle jostling
            px[i] = sx[i] + (float) Math.sin(t * 3 + i * 1.7) * 0.03f;
            py[i] = sy[i] + (float) Math.cos(t * 2.6 + i) * 0.03f;
        }
        while (applied < vic.length && t >= evT[applied] + DASH) {
            int v = vic[applied], a = atk[applied];
            float dx = sx[v] - sx[a], dy = sy[v] - sy[a];
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len < 0.001f) { dx = 1; dy = 0; len = 1; }
            flyDir[v][0] = dx / len; flyDir[v][1] = dy / len;
            out[v] = true; outAt[v] = t;
            sx[a] = Ui.clamp(sx[v] * 0.8f, -0.8f, 0.8f); sy[a] = Ui.clamp(sy[v] * 0.8f, -0.8f, 0.8f);
            hits.add(new float[]{sx[v], sy[v]});
            sound("entity.player.attack.knockback", 0.5f, 0.8f);
            applied++;
        }
        if (applied >= vic.length) { caption = names.get(winner) + " is the grand champion!"; ending(3f); }
        else caption = (n - applied) + " wrestlers left";
    }

    private final List<float[]> hits = new ArrayList<>();

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cx = x + w / 2, cy = y + h / 2 + 6;
        int R = Math.max(36, Math.min(w / 2 - 20, (h - 30) / 2));
        disk(g, cx, cy, R + 8, 0xFF5A3A18);
        disk(g, cx, cy, R, 0xFFE8D4A0);
        disk(g, cx, cy, R - 6, 0xFFD8BC84);
        for (int k = 0; k < 90; k++) { double a = k * Math.PI * 2 / 90; g.fill(cx + (int) (Math.cos(a) * (R - 3)) - 1, cy + (int) (Math.sin(a) * (R - 3)) - 1, cx + (int) (Math.cos(a) * (R - 3)) + 1, cy + (int) (Math.sin(a) * (R - 3)) + 1, 0xFFFFFFFF); }
        for (float[] hp : hits) fx.add(cx + hp[0] * R, cy + hp[1] * R, 22, 0xFFFFE0A0, 120);
        hits.clear();
        int av = Math.max(12, Math.min(22, R / 3));
        int cur = applied < vic.length && t >= evT[applied] ? applied : -1;
        for (int i = 0; i < n; i++) {
            float ppx = px[i], ppy = py[i];
            float scale = 1f;
            if (out[i]) {
                float u = Ui.clamp((t - outAt[i]) / FLY, 0, 1);
                ppx = sx[i] + flyDir[i][0] * u * 1.8f; ppy = sy[i] + flyDir[i][1] * u * 1.8f - (float) Math.sin(u * Math.PI) * 0.2f;
                scale = 1f - u * 0.6f;
                if (u >= 1f) continue;
            } else if (cur >= 0 && atk[cur] == i) {
                float u = Ui.clamp((t - evT[cur]) / DASH, 0, 1);
                ppx = lerp(px[i], sx[vic[cur]], u); ppy = lerp(py[i], sy[vic[cur]], u);
            }
            int size = (int) (av * scale);
            Avatar.draw(g, names.get(i), cx + (int) (ppx * R) - size / 2, cy + (int) (ppy * R) - size / 2, size);
            if (!out[i] && n <= 8) tag(g, f, names.get(i), cx + (int) (ppx * R), cy + (int) (ppy * R) - av / 2 - 11, 70, i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(cx, cy, x, y, w);
        fx.draw(g);
    }
}
