package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A redstone circuit with one lamp per player. Signals fizzle out on broken branches until one reaches the winner's lamp. */
final class RedstoneGame extends Minigame {
    private static final float START = 1.5f, ATTEMPT = 2.5f, TRAVEL = 1.8f;

    private final int n;
    private final int[] lamp; // lamp slot -> player
    private final int[] targets;
    private final int winSlot;
    private boolean fizzled;

    RedstoneGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> perm = new ArrayList<>();
        for (int i = 0; i < n; i++) perm.add(i);
        Collections.shuffle(perm, rng);
        lamp = new int[n];
        int ws = 0;
        for (int s = 0; s < n; s++) { lamp[s] = perm.get(s); if (lamp[s] == winner) ws = s; }
        winSlot = ws;
        List<Integer> slots = new ArrayList<>();
        for (int s = 0; s < n; s++) if (s != winSlot) slots.add(s);
        Collections.shuffle(slots, rng);
        int decoys = Math.min(3, slots.size());
        targets = new int[decoys + 1];
        for (int k = 0; k < decoys; k++) targets[k] = slots.get(k);
        targets[decoys] = winSlot;
        caption = "Power on...";
    }

    private float[][] path(int slot, int x, int y, int w, int h) {
        float sx = x + 18, sy = y + h / 2f, bx = x + w * 0.46f;
        float ly = y + 18 + (n <= 1 ? (h - 36) / 2f : slot * (h - 36f) / (n - 1)), lx = x + w - 34;
        return new float[][]{{sx, sy}, {bx, sy}, {bx, ly}, {lx - 6, ly}};
    }

    private static float plen(float[][] p) {
        float s = 0;
        for (int i = 0; i + 1 < p.length; i++) s += Math.abs(p[i + 1][0] - p[i][0]) + Math.abs(p[i + 1][1] - p[i][1]);
        return s;
    }

    private void lit(GuiGraphicsExtractor g, float[][] p, float from, float to, int col) {
        float total = plen(p), acc = 0;
        for (int i = 0; i + 1 < p.length; i++) {
            float seg = Math.abs(p[i + 1][0] - p[i][0]) + Math.abs(p[i + 1][1] - p[i][1]);
            float a = Math.max(from * total, acc), b = Math.min(to * total, acc + seg);
            if (b > a && seg > 0) {
                float u0 = (a - acc) / seg, u1 = (b - acc) / seg;
                line(g, lerp(p[i][0], p[i + 1][0], u0), lerp(p[i][1], p[i + 1][1], u0), lerp(p[i][0], p[i + 1][0], u1), lerp(p[i][1], p[i + 1][1], u1), col, 2);
            }
            acc += seg;
        }
    }

    @Override
    protected void step(float dt) {
        float end = START + targets.length * ATTEMPT;
        if (t >= end - 0.4f) { caption = names.get(winner) + "'s lamp is lit!"; ending(3f); }
        else if (t >= START) { int k = (int) ((t - START) / ATTEMPT); caption = k == targets.length - 1 ? "The signal finds its way..." : "Dead end! Trying another branch..."; }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        float[][] trunk = {{x + 18, y + h / 2f}, {x + w * 0.46f, y + h / 2f}};
        for (int s = 0; s < n; s++) {
            float[][] p = path(s, x, y, w, h);
            for (int i = 0; i + 1 < p.length; i++) line(g, p[i][0], p[i][1], p[i + 1][0], p[i + 1][1], 0xFF4A1010, 2);
            // repeaters along the branch
            float mx = (p[2][0] + p[3][0]) / 2f;
            box(g, mx - 4, p[2][1] - 3, mx + 4, p[2][1] + 3, 0xFF6A6A72);
            box(g, mx - 1, p[2][1] - 1, mx + 1, p[2][1] + 1, 0xFFC02020);
        }
        box(g, trunk[0][0] - 6, trunk[0][1] - 6, trunk[0][0] + 6, trunk[0][1] + 6, 0xFF7A7A82);
        disk(g, (int) trunk[0][0], (int) trunk[0][1], 3, 0xFFE02020);
        int k = t < START ? -1 : Math.min(targets.length - 1, (int) ((t - START) / ATTEMPT));
        for (int a = 0; a <= k; a++) {
            float lt = t - START - a * ATTEMPT;
            float[][] p = path(targets[a], x, y, w, h);
            boolean win = a == targets.length - 1;
            float u = Ui.clamp(lt / TRAVEL, 0, 1);
            if (!win) {
                float stop = 0.78f;
                float head = Math.min(u, stop);
                float fade = lt > TRAVEL ? Ui.clamp(1f - (lt - TRAVEL) / 0.6f, 0, 1) : 1f;
                lit(g, p, 0, head, Ui.alpha(0xFFFF3030, fade));
                if (u >= stop && !fizzled && a == k) { fizzled = true; }
                if (u >= stop && lt < TRAVEL + 0.4f) {
                    float px = p[2][0] + (stop * plen(p) - Math.abs(p[1][0] - p[0][0]) - Math.abs(p[2][1] - p[1][1])), py = p[2][1];
                    px = Math.min(px, p[3][0]);
                    fx.add(px, py, 1, 0xFFFFA040, 70);
                    g.text(f, "X", (int) px - 2, (int) py - 12, 0xFFFF4040, true);
                }
            } else {
                lit(g, p, 0, u, 0xFFFF4040);
                if (u > 0.05f && u < 1f) { float total = plen(p); float pos = u * total; fx.add(path(targets[a], x, y, w, h)[0][0] + pos * 0.2f, p[0][1], 0, 0xFFFF4040, 1); }
            }
        }
        // lamps
        int lamSize = Math.max(14, Math.min(22, (h - 36) / Math.max(1, n) - 2));
        for (int s = 0; s < n; s++) {
            float[][] p = path(s, x, y, w, h);
            int lx = (int) p[3][0] + 6, ly = (int) p[3][1] - lamSize / 2;
            boolean lit = endAt >= 0 && lamp[s] == winner || (t >= START + (targets.length - 1) * ATTEMPT + TRAVEL && lamp[s] == winner);
            box(g, lx, ly, lx + lamSize, ly + lamSize, lit ? 0xFFFFE070 : 0xFF3A2A18);
            if (lit) Ui.glow(g, lx, ly, lamSize, lamSize, 0xFFFFE070, 5, 1f);
            Avatar.draw(g, names.get(lamp[s]), lx + 2, ly + 2, lamSize - 4);
            Ui.textBlock(g, f, names.get(lamp[s]), lx + lamSize + 3, ly, x + w - lx - lamSize - 4, lamSize, lamp[s] == winner && lit ? 0xFFFFD700 : 0xFFE6E6F2, true, false, true);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(x + w - 40, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
