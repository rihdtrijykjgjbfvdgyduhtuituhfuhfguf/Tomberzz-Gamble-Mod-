package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Meteors rain down on a row of players. They are aimed so every player but the winner gets squashed. */
final class MeteorGame extends Minigame {
    private static final float FLIGHT = 0.85f;

    private final int n;
    private final float[] base, ph;
    private final boolean[] out;
    private final float[] outAt;
    private final List<float[]> metors = new ArrayList<>(); // {impactT, xFrac, victim(-1 = miss)}
    private final List<Float> craters = new ArrayList<>();
    private final int[] order;
    private final float[] evT;
    private int applied;

    MeteorGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        base = new float[n]; ph = new float[n]; out = new boolean[n]; outAt = new float[n];
        for (int i = 0; i < n; i++) { base[i] = (i + 0.5f) / n; ph[i] = rng.nextFloat() * 6.28f; }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[others.size()];
        evT = new float[order.length];
        for (int k = 0; k < order.length; k++) {
            order[k] = others.get(k);
            evT[k] = 2.4f + k * 1.5f;
            metors.add(new float[]{evT[k], xAt(order[k], evT[k]), order[k]});
        }
        float end = order.length == 0 ? 3f : evT[order.length - 1];
        for (float tm = 1.9f; tm < end + 1.0f; tm += 0.55f) {
            float fx0 = rng.nextFloat();
            boolean near = rng.nextInt(5) == 0;
            if (near) fx0 = xAt(winner, tm) + (rng.nextBoolean() ? 1 : -1) * (0.05f + rng.nextFloat() * 0.03f);
            boolean ok = true;
            for (int i = 0; i < n; i++) if (Math.abs(xAt(i, tm) - fx0) < (i == winner && near ? 0.04f : 0.075f)) ok = false;
            if (ok) metors.add(new float[]{tm, fx0, -1});
        }
        caption = "Look out above!";
    }

    private float xAt(int i, float time) { return base[i] + (float) Math.sin(time * 0.9 + ph[i]) * 0.03f; }

    @Override
    protected void step(float dt) {
        while (applied < order.length && t >= evT[applied]) {
            int v = order[applied];
            out[v] = true; outAt[v] = t;
            craters.add(xAt(v, evT[applied]));
            sound("entity.generic.explode", 0.4f, 0.9f);
            applied++;
        }
        if (applied >= order.length) { caption = names.get(winner) + " dodged them all!"; ending(3f); }
        else caption = (n - applied) + " still dodging";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF0A0A24, 0xFF3A1A1A);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.3f));
        for (int k = 0; k < 30; k++) g.fill(x + (k * 41) % w, y + (k * 29) % (h / 2), x + (k * 41) % w + 1, y + (k * 29) % (h / 2) + 1, Ui.alpha(0xFFFFFFFF, 0.3f + 0.4f * (float) Math.abs(Math.sin(t + k))));
        int ground = y + h - 26;
        box(g, x, ground, x + w, y + h, 0xFF3A2A20);
        for (float cr : craters) disk(g, x + (int) (cr * w), ground + 2, 7, 0xFF1A100C);
        for (float[] m : metors) {
            float lt = t - (m[0] - FLIGHT);
            if (lt < 0 || lt > FLIGHT + 0.4f) continue;
            float u = Ui.clamp(lt / FLIGHT, 0, 1);
            float mx = x + m[1] * w, my = lerp(y - 10, ground, u);
            float sx = mx - (1 - u) * 40;
            if (lt <= FLIGHT) {
                line(g, sx - 24 * (1 - u), my - 30 * (1 - u) - 8, mx, my, Ui.alpha(0xFFFF8030, 0.55f), 3);
                disk(g, (int) mx, (int) my, 7, 0xFFFF6020);
                disk(g, (int) mx, (int) my, 4, 0xFFFFE060);
            } else if (lt < FLIGHT + 0.1f) {
                fx.add(mx, ground, (int) m[2] >= 0 ? 24 : 12, 0xFFFF9030, 130);
            }
        }
        int av = Math.max(12, Math.min(22, w / (n + 2)));
        for (int i = 0; i < n; i++) {
            float px = x + xAt(i, t) * w;
            float py = ground - av;
            if (out[i]) { float since = t - outAt[i]; if (since > 0.6f) continue; py += (since / 0.6f) * av * 0.6f; }
            else {
                for (int k = 0; k < order.length; k++) if (order[k] == i && t > evT[k] - 0.7f && t < evT[k]) g.text(f, "!", (int) px - 2, (int) py - 12, 0xFFFF4040, true);
                if (i == winner) { float hop = (float) Math.max(0, Math.sin(t * 5)) * 3f; py -= hop; }
            }
            Avatar.draw(g, names.get(i), (int) px - av / 2, (int) py, av);
            if (!out[i] && n <= 8) tag(g, f, names.get(i), (int) px, (int) py - 10, 64, i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
        }
        if (endAt >= 0) celebrate(x + xAt(winner, t) * w, ground - av, x, y, w);
        fx.draw(g);
    }
}
