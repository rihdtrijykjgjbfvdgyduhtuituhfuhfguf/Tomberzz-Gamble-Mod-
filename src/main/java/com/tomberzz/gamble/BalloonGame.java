package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Every player is a balloon. Darts pop them one at a time; the winner's balloon floats away. */
final class BalloonGame extends Minigame {
    private final int n;
    private final float[] fx0, ph, popAt;
    private final int[] order;
    private final float[] evT;
    private int popped;
    private float floatAt = -1;
    private int lastX, lastY;

    BalloonGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        fx0 = new float[n]; ph = new float[n]; popAt = new float[n];
        for (int i = 0; i < n; i++) { fx0[i] = (i + 0.5f) / n; ph[i] = rng.nextFloat() * 6.28f; popAt[i] = -1; }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[others.size()];
        evT = new float[order.length];
        for (int k = 0; k < order.length; k++) { order[k] = others.get(k); evT[k] = 2f + k * 0.95f; }
        caption = "Pop them!";
    }

    @Override
    protected void step(float dt) {
        while (popped < order.length && t >= evT[popped]) { popAt[order[popped]] = t; sound("entity.firework_rocket.blast", 0.25f, 1.8f); popped++; }
        if (popped >= order.length) {
            if (floatAt < 0) floatAt = t;
            caption = names.get(winner) + " floats away!";
            if (t > floatAt + 0.6f) ending(2.5f);
        } else caption = (n - popped) + " balloons left";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, def.c1(), def.c2());
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.3f));
        icon(g, def.item(), x + 6, y + 6, 1f);
        int bs = Math.max(18, Math.min(34, (w - 20) / n - 2));
        for (int i = 0; i < n; i++) {
            if (popAt[i] >= 0 && t - popAt[i] > 0.05f) continue;
            float bob = (float) Math.sin(t * 1.6 + ph[i]) * 5f;
            float bx = x + fx0[i] * w + (float) Math.sin(t * 0.9 + ph[i]) * 4f;
            float by = y + h * 0.42f + bob;
            if (i == winner && floatAt >= 0) by -= (t - floatAt) * 50f;
            int col = 0xFF000000 | java.awt.Color.HSBtoRGB((i * 0.19f) % 1f, 0.6f, 0.95f);
            // string
            for (int s = 0; s < 14; s++) g.fill((int) (bx + Math.sin(s * 0.6 + t * 3) * 1.5), (int) (by + bs / 2f + s * 3), (int) (bx + 2), (int) (by + bs / 2f + s * 3 + 3), 0xFFEEEEEE);
            disk(g, (int) bx, (int) by, bs / 2 + 2, col);
            disk(g, (int) bx - 3, (int) by - 4, bs / 6, Ui.alpha(0xFFFFFFFF, 0.35f));
            Avatar.draw(g, names.get(i), (int) bx - bs / 4, (int) by - bs / 4, bs / 2);
            g.fill((int) bx - 2, (int) by + bs / 2 + 2, (int) bx + 3, (int) by + bs / 2 + 5, col);
            if (i == winner && floatAt >= 0) tag(g, f, names.get(i), (int) bx, (int) by - bs / 2 - 14, 90, 0xFFFFD700);
            lastX = (int) bx; lastY = (int) by;
        }
        // darts
        for (int k = 0; k < order.length; k++) {
            float lt = t - (evT[k] - 0.4f);
            if (lt < 0 || lt > 0.45f) continue;
            int v = order[k];
            float tx = x + fx0[v] * w + (float) Math.sin(evT[k] * 0.9 + ph[v]) * 4f;
            float ty = y + h * 0.42f + (float) Math.sin(evT[k] * 1.6 + ph[v]) * 5f;
            float u = lt / 0.4f;
            float dx = lerp(x + w / 2f, tx, u), dy = lerp(y + h - 8, ty, u);
            g.fill((int) dx - 1, (int) dy - 1, (int) dx + 2, (int) dy + 2, 0xFFFFFFFF);
            g.fill((int) (dx - (tx - x - w / 2f) * 0.04f) - 1, (int) (dy + 5), (int) (dx - (tx - x - w / 2f) * 0.04f) + 1, (int) dy + 9, 0xFFFF6060);
            if (lt > 0.37f && lt < 0.45f) fx.add(tx, ty, 18, 0xFF000000 | java.awt.Color.HSBtoRGB((v * 0.19f) % 1f, 0.6f, 0.95f), 120);
        }
        g.fill(x + w / 2 - 6, y + h - 8, x + w / 2 + 6, y + h - 2, 0xFF555566);
        if (endAt >= 0) celebrate(lastX, lastY, x, y, w);
        fx.draw(g);
    }
}
