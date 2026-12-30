package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Tomberzz's Burp: contestants chug a soda and burp into a decibel meter. The winner burps loudest. */
final class BurpGame extends Minigame {
    private static final float START = 1.3f, SLOT = 2.3f, WALK = 0.35f, DRINK = 0.85f, BURP = 0.7f;

    private final int n;
    private final float[] loud;
    private final int[] order;
    private int lastSlot = -1;
    private float shake;

    BurpGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        loud = new float[n];
        float max = 0;
        for (int i = 0; i < n; i++) if (i != winner) { loud[i] = 52f + rng.nextFloat() * 50f; max = Math.max(max, loud[i]); }
        loud[winner] = Math.min(124f, max + 5f + rng.nextFloat() * 8f);
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[n];
        for (int k = 0; k < others.size(); k++) order[k] = others.get(k);
        order[n - 1] = winner;
        caption = "Chug, chug, chug!";
    }

    @Override
    protected void step(float dt) {
        shake = Math.max(0, shake - dt * 2.5f);
        int slot = t < START ? -1 : (int) ((t - START) / SLOT);
        if (slot >= n) { caption = names.get(winner) + " wins with a " + Math.round(loud[winner]) + " dB burp!"; ending(3.2f); return; }
        if (slot >= 0) {
            float lt = t - START - slot * SLOT;
            caption = lt < WALK + DRINK ? names.get(order[slot]) + " is chugging..." : "BUUURP!";
            if (lt >= WALK + DRINK && slot != lastSlot) {
                lastSlot = slot;
                shake = loud[order[slot]] / 130f;
                sound("entity.player.burp", 0.9f, Math.max(0.5f, 1.5f - loud[order[slot]] / 100f));
            }
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int slot = t < START ? -1 : Math.min(n - 1, (int) ((t - START) / SLOT));
        boolean finished = t - START >= n * SLOT;
        float lt = slot < 0 ? 0 : t - START - slot * SLOT;
        int sx = (int) (Math.sin(t * 70) * shake * 5f);
        int cx = x + (int) (w * 0.33f) + sx, cy = y + h / 2 - 4;
        // contestants waiting on the left
        int av0 = Math.max(10, Math.min(16, (h - 20) / Math.max(1, n) - 2));
        for (int k = 0; k < n; k++) {
            if (!finished && slot >= 0 && order[k] == order[slot]) continue;
            boolean done_ = slot >= 0 && !finished && k < slot || finished;
            int i = order[k];
            Avatar.draw(g, names.get(i), x + 6, y + 8 + k * (av0 + 2), av0);
            if (done_) g.text(f, Math.round(loud[i]) + "", x + 8 + av0, y + 8 + k * (av0 + 2) + (av0 - 8) / 2, 0xFFFFE066, true);
        }
        if (slot >= 0 && !finished) {
            int who = order[slot];
            float walk = Ui.easeOut(lt / WALK);
            int av = 40;
            int px = (int) lerp(x + 30, cx - av / 2, walk), py = cy - av / 2;
            Avatar.draw(g, names.get(who), px, py, av);
            tag(g, f, names.get(who), px + av / 2, py - 14, 110, 0xFFFFFFFF);
            // soda can
            float tilt = lt > WALK && lt < WALK + DRINK ? Ui.clamp((lt - WALK) / 0.2f, 0, 1) : 0f;
            int canX = px + av - 4, canY = py + av / 2 - (int) (tilt * 16);
            box(g, canX, canY, canX + 8, canY + 14, 0xFFE02A2A);
            box(g, canX, canY + 4, canX + 8, canY + 8, 0xFFFFFFFF);
            if (lt > WALK && lt < WALK + DRINK) for (int b = 0; b < 4; b++) { float bu = ((lt * 3 + b * 0.25f) % 1f); disk(g, canX + 4 + (int) (Math.sin(b * 2 + lt * 9) * 4), canY - (int) (bu * 22), 1 + b % 2, Ui.alpha(0xFFFFFFFF, 1f - bu)); }
            // the burp itself
            if (lt >= WALK + DRINK) {
                float bu = Ui.clamp((lt - WALK - DRINK) / BURP, 0, 1);
                float power = loud[who] / 130f;
                for (int r = 0; r < 4; r++) {
                    float ru = Ui.clamp(bu * 1.4f - r * 0.18f, 0, 1);
                    int rad = (int) (ru * (30 + power * 80));
                    Ui.outline(g, px + av - rad, py + av / 2 - rad, rad * 2, rad * 2, Ui.alpha(0xFFB8E860, (1f - ru) * 0.8f));
                }
                center(g, f, "BUUURP!", px + av + 40, py - 30 + (int) (Math.sin(t * 30) * 2), 0xFFB8E860, 1f + power * 1.8f);
            }
        }
        // decibel dial
        int dx = x + (int) (w * 0.72f), dy = y + h / 2 + 22, R = Math.max(30, Math.min(54, h / 3));
        for (int k = 0; k <= 36; k++) {
            double a = Math.PI + k * Math.PI / 36;
            int col = k > 26 ? 0xFFFF4040 : k > 16 ? 0xFFFFC030 : 0xFF40E070;
            g.fill(dx + (int) (Math.cos(a) * R), dy + (int) (Math.sin(a) * R), dx + (int) (Math.cos(a) * R) + 3, dy + (int) (Math.sin(a) * R) + 3, col);
            if (k % 6 == 0) g.text(f, String.valueOf(k * 130 / 36), dx + (int) (Math.cos(a) * (R + 10)) - 6, dy + (int) (Math.sin(a) * (R + 10)) - 4, 0xFFCCCCDD, false);
        }
        float val = 0f;
        if (slot >= 0 && !finished) { float lu = Ui.clamp((lt - WALK - DRINK) / BURP, 0, 1); val = lt >= WALK + DRINK ? loud[order[slot]] * Ui.easeOut(lu) : 0f; }
        else if (finished) val = loud[winner];
        double na = Math.PI + Ui.clamp(val / 130f, 0, 1) * Math.PI;
        line(g, dx, dy, dx + (float) Math.cos(na) * (R - 4), dy + (float) Math.sin(na) * (R - 4), 0xFFFFFFFF, 2);
        disk(g, dx, dy, 4, 0xFFFFFFFF);
        center(g, f, Math.round(val) + " dB", dx, dy + 8, 0xFFFFE066, 1.5f);
        icon(g, def.item(), x + w - 22, y + 6, 1f);
        if (endAt >= 0) { center(g, f, "CHAMPION BURP", cx, y + 12, 0xFFFFD700, 1.6f); Avatar.draw(g, names.get(winner), cx - 22, y + 34, 44); celebrate(cx, cy, x, y, w); }
        fx.draw(g);
    }
}
