package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Run on green, freeze on red. Players who move on red are eliminated; the chosen winner crosses the line first. */
final class RedLightGame extends Minigame {
    private static final float[] PHASES = {1.8f, 1.3f, 1.7f, 1.3f, 1.6f, 1.3f, 1.5f, 1.3f, 1.4f}; // green, red, green, ...
    private final int n;
    private final float[] speed, deathAt, edges = new float[PHASES.length + 1];
    private final float greenTotal;
    private float startT = 1.5f;
    private final boolean[] dead;
    private final List<Integer> shot = new ArrayList<>();

    RedLightGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        speed = new float[n]; deathAt = new float[n]; dead = new boolean[n];
        float g = 0;
        for (int i = 0; i < PHASES.length; i++) { edges[i + 1] = edges[i] + PHASES[i]; if (i % 2 == 0) g += PHASES[i]; }
        greenTotal = g;
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        for (int i = 0; i < n; i++) { speed[i] = i == winner ? 1f / greenTotal : (0.45f + rng.nextFloat() * 0.4f) / greenTotal; deathAt[i] = -1; }
        int victims = Math.max(others.isEmpty() ? 0 : 1, others.size() / 2 + (others.size() > 2 ? 1 : 0));
        for (int k = 0; k < victims && k < others.size(); k++) {
            int red = 1 + (k % 4) * 2; // phase index of a red light
            deathAt[others.get(k)] = edges[red] + 0.3f + rng.nextFloat() * 0.3f;
        }
        caption = "Get ready...";
    }

    private float greenElapsed(float lt) {
        float acc = 0;
        for (int i = 0; i < PHASES.length; i += 2) acc += Ui.clamp(lt - edges[i], 0, PHASES[i]);
        return acc;
    }

    private boolean isGreen(float lt) {
        for (int i = 0; i < PHASES.length; i++) if (lt >= edges[i] && lt < edges[i + 1]) return i % 2 == 0;
        return false;
    }

    @Override
    protected void step(float dt) {
        float lt = t - startT;
        for (int i = 0; i < n; i++) if (!dead[i] && deathAt[i] >= 0 && lt >= deathAt[i]) { dead[i] = true; shot.add(i); sound("entity.arrow.shoot", 0.4f, 0.8f); }
        if (lt >= edges[PHASES.length]) { caption = names.get(winner) + " reaches the line!"; ending(3f); }
        else if (lt < 0) caption = "Get ready...";
        else caption = isGreen(lt) ? "GREEN LIGHT - run!" : "RED LIGHT - freeze!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        float lt = t - startT;
        boolean green = lt >= 0 && isGreen(lt);
        int laneH = Math.max(11, Math.min(24, (h - 50) / n));
        int top = y + (h - laneH * n) / 2 + 10, x0 = x + 10, xf = x + w - 54;
        for (int i = 0; i < n; i++) g.fill(x + 2, top + i * laneH, x + w - 52, top + (i + 1) * laneH - 1, Ui.alpha(0xFF000000, i % 2 == 0 ? 0.16f : 0.08f));
        for (int yy = top; yy < top + laneH * n; yy += 4) { g.fill(xf, yy, xf + 3, yy + 4, (yy / 4) % 2 == 0 ? 0xFFFFFFFF : 0xFF111111); }
        // doll
        int dx = x + w - 28, dy = y + h / 2;
        disk(g, dx, dy - 10, 14, 0xFFE8B070);
        if (green) { disk(g, dx, dy - 10, 14, 0xFF4A2A10); }
        else { box(g, dx - 8, dy - 14, dx - 3, dy - 9, 0xFFFF2020); box(g, dx + 3, dy - 14, dx + 8, dy - 9, 0xFFFF2020); }
        box(g, dx - 10, dy + 4, dx + 10, dy + 26, 0xFFE87020);
        disk(g, x + w - 14, y + 14, 8, green ? 0xFF30E060 : 0xFFFF3030);
        for (int i = 0; i < n; i++) {
            float ge = Math.max(0, greenElapsed(lt));
            float limit = i == winner ? 1f : 0.92f;
            float tt = (deathAt[i] >= 0 && lt >= deathAt[i]) ? greenElapsed(deathAt[i]) : ge;
            float prog = Ui.clamp(speed[i] * tt, 0, limit);
            int av = Math.min(laneH - 2, 14);
            float rx = x0 + prog * (xf - x0 - av);
            int ry = top + i * laneH + (laneH - av) / 2;
            if (dead[i]) {
                float since = lt - deathAt[i];
                if (since > 1.2f) { g.fill((int) rx + 2, ry + av - 2, (int) rx + av - 2, ry + av, Ui.alpha(0xFFFF3030, 0.6f)); continue; }
                ry += (int) Math.min(6, since * 14);
            }
            Avatar.draw(g, names.get(i), (int) rx, ry, av);
            if (dead[i]) g.text(f, "X", (int) rx + av / 2 - 2, ry, 0xFFFF3030, true);
            else if (laneH >= 10) g.text(f, trim(f, names.get(i), 70), (int) rx + av + 3, top + i * laneH + (laneH - 8) / 2, i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
            if (i == winner && endAt >= 0) fx.add(rx, ry, 1, 0xFFFFD700, 60);
        }
        for (int v : shot) { fx.add(x0 + 60, top + v * laneH + laneH / 2f, 8, 0xFFFF4040, 80); }
        shot.clear();
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(xf, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
