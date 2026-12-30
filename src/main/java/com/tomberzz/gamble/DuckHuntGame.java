package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Ducks cross the sky, a hunter picks them off one by one. The chosen winner's duck is never hit. */
final class DuckHuntGame extends Minigame {
    private final int n;
    private final float[] x0, speed, base, amp, phase, hitAt;
    private final int[] order;
    private final float[] evT;
    private int shots;
    private float aimX, aimY, escapeAt = -1;
    private float lastW = 400, lastH = 200;

    DuckHuntGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        x0 = new float[n]; speed = new float[n]; base = new float[n]; amp = new float[n]; phase = new float[n]; hitAt = new float[n];
        for (int i = 0; i < n; i++) {
            x0[i] = rng.nextFloat(); speed[i] = (0.05f + rng.nextFloat() * 0.07f) * (rng.nextBoolean() ? 1 : -1);
            base[i] = 0.15f + rng.nextFloat() * 0.45f; amp[i] = 0.04f + rng.nextFloat() * 0.06f; phase[i] = rng.nextFloat() * 6.28f;
            hitAt[i] = -1;
        }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[others.size()];
        evT = new float[order.length];
        for (int k = 0; k < order.length; k++) { order[k] = others.get(k); evT[k] = 2.2f + k * 1.05f; }
        caption = "Ready... aim...";
    }

    private float duckX(int i, float time) { float v = (x0[i] + speed[i] * time) % 1f; return v < 0 ? v + 1f : v; }
    private float duckY(int i, float time) { return base[i] + amp[i] * (float) Math.sin(time * 2.2 + phase[i]); }

    @Override
    protected void step(float dt) {
        while (shots < order.length && t >= evT[shots]) {
            int v = order[shots];
            hitAt[v] = t;
            sound("entity.arrow.shoot", 0.35f, 1.4f);
            shots++;
        }
        if (shots >= order.length) {
            if (escapeAt < 0) escapeAt = t;
            caption = names.get(winner) + " escapes!";
            if (t > escapeAt + 0.8f) ending(2.6f);
        } else caption = (n - shots) + " ducks left";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        lastW = w; lastH = h;
        Ui.vgrad(g, x, y, w, h * 3 / 4, def.c1(), 0xFFD8F0FF);
        g.fill(x, y + h * 3 / 4, x + w, y + h, def.c2());
        for (int k = 0; k < 14; k++) g.fill(x + k * w / 14, y + h * 3 / 4 - 5 - (k % 3) * 3, x + k * w / 14 + 10, y + h * 3 / 4, Ui.mix(def.c2(), 0xFFFFFFFF, 0.1f));
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.3f));
        icon(g, def.item(), x + 6, y + 6, 1f);
        for (int i = 0; i < n; i++) {
            float time = t;
            float dx = x + duckX(i, time) * w, dy = y + duckY(i, time) * h;
            float since = hitAt[i] < 0 ? -1 : t - hitAt[i];
            if (since > 0.2f) { dy += (since - 0.2f) * (since - 0.2f) * 260f; if (dy > y + h) continue; }
            if (i == winner && escapeAt >= 0) { dy -= (t - escapeAt) * 90f; dx += (t - escapeAt) * 40f; }
            int av = 14;
            float flap = (float) Math.sin(t * 22 + i) * 3;
            if (since < 0 || since < 0.2f) {
                g.fill((int) dx - 10, (int) (dy + 3 - flap), (int) dx - 3, (int) (dy + 6 - flap), 0xFFFFFFFF);
                g.fill((int) dx + av + 3, (int) (dy + 3 + flap), (int) dx + av + 10, (int) (dy + 6 + flap), 0xFFFFFFFF);
            }
            Avatar.draw(g, names.get(i), (int) dx, (int) dy, av);
            g.fill((int) dx + av / 2 - 3, (int) dy + av, (int) dx + av / 2 + 3, (int) dy + av + 3, 0xFFF0A020);
            if (since > 0 && since < 0.3f) { Ui.outline(g, (int) dx - 3, (int) dy - 3, av + 6, av + 6, 0xFFFF4040); fx.add(dx + av / 2f, dy + av / 2f, 3, 0xFFFFFFFF, 60); }
            if (i == winner && endAt >= 0) tag(g, f, names.get(i), (int) dx + av / 2, (int) dy - 12, 90, 0xFFFFD700);
        }
        // crosshair follows the next target
        if (shots < order.length) {
            int v = order[shots];
            float pt = t + 0.3f;
            float tx = x + duckX(v, pt) * w + 7, ty = y + duckY(v, pt) * h + 7;
            if (aimX == 0) { aimX = x + w / 2f; aimY = y + h / 2f; }
            aimX += (tx - aimX) * 0.12f; aimY += (ty - aimY) * 0.12f;
            int ax = (int) aimX, ay = (int) aimY;
            Ui.outline(g, ax - 9, ay - 9, 18, 18, 0xFFFF2020);
            g.fill(ax - 13, ay, ax + 14, ay + 1, 0xFFFF2020);
            g.fill(ax, ay - 13, ax + 1, ay + 14, 0xFFFF2020);
        }
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 3f, x, y, w);
        fx.draw(g);
    }
}
