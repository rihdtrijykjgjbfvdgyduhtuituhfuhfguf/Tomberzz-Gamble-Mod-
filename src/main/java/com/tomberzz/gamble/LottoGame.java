package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Balls tumble in a lottery drum. Three are drawn through the chute; the third is the chosen winner. */
final class LottoGame extends Minigame {
    private static final float DRAW_AT0 = 3.2f, GAP = 2.0f, MOVE = 0.9f;

    private final int n;
    private final float[] bx, by, vx, vy, drawnAt;
    private final int[] drawOrder;
    private final boolean[] drawn;
    private final List<Integer> tray = new ArrayList<>();

    LottoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        bx = new float[n]; by = new float[n]; vx = new float[n]; vy = new float[n]; drawnAt = new float[n];
        drawn = new boolean[n];
        for (int i = 0; i < n; i++) {
            double a = rng.nextDouble() * Math.PI * 2, r = Math.sqrt(rng.nextDouble()) * 0.6;
            bx[i] = (float) (Math.cos(a) * r); by[i] = (float) (Math.sin(a) * r);
            double va = rng.nextDouble() * Math.PI * 2;
            vx[i] = (float) Math.cos(va) * 0.9f; vy[i] = (float) Math.sin(va) * 0.9f;
            drawnAt[i] = -1;
        }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        int decoys = Math.min(2, others.size());
        drawOrder = new int[decoys + 1];
        for (int k = 0; k < decoys; k++) drawOrder[k] = others.get(k);
        drawOrder[decoys] = winner;
        caption = "Round and round...";
    }

    @Override
    protected void step(float dt) {
        for (int k = 0; k < drawOrder.length; k++) {
            int b = drawOrder[k];
            if (!drawn[b] && t >= DRAW_AT0 + k * GAP) { drawn[b] = true; drawnAt[b] = t; sound("block.note_block.chime", 0.4f, 1f + k * 0.2f); }
        }
        float rb = 0.17f;
        for (int i = 0; i < n; i++) {
            if (drawn[i]) continue;
            // keep the balls tumbling and bouncing off the drum wall
            vx[i] += (float) Math.sin(t * 3 + i) * dt * 2.5f; vy[i] += (float) Math.cos(t * 2.6 + i * 1.3) * dt * 2.5f;
            float sp = (float) Math.sqrt(vx[i] * vx[i] + vy[i] * vy[i]);
            if (sp > 1.4f) { vx[i] *= 1.4f / sp; vy[i] *= 1.4f / sp; }
            bx[i] += vx[i] * dt; by[i] += vy[i] * dt;
            float dist = (float) Math.sqrt(bx[i] * bx[i] + by[i] * by[i]);
            if (dist > 1f - rb) {
                float nx = bx[i] / dist, ny = by[i] / dist;
                float dot = vx[i] * nx + vy[i] * ny;
                vx[i] -= 2 * dot * nx; vy[i] -= 2 * dot * ny;
                bx[i] = nx * (1f - rb); by[i] = ny * (1f - rb);
            }
        }
        float lastT = DRAW_AT0 + (drawOrder.length - 1) * GAP;
        if (t > lastT + MOVE + 0.4f) { caption = names.get(winner) + " is the lucky ball!"; ending(3f); }
        else if (t > DRAW_AT0) caption = "Ball " + Math.min(drawOrder.length, (int) ((t - DRAW_AT0) / GAP) + 1) + " is out!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int R = Math.max(34, Math.min(h / 2 - 38, w / 4));
        int cx = x + w / 3, cy = y + h / 2 - 12;
        disk(g, cx, cy, R + 5, 0xFF888899);
        disk(g, cx, cy, R, Ui.alpha(0xFF101020, 0.9f));
        for (int k = 0; k < 6; k++) { double a = t * 1.4 + k * Math.PI / 3; line(g, cx, cy, cx + (float) Math.cos(a) * R, cy + (float) Math.sin(a) * R, Ui.alpha(0xFFFFFFFF, 0.12f), 1); }
        box(g, cx - 12, cy + R + 3, cx + 12, y + h - 40, 0xFF666677);
        int br = Math.max(7, (int) (R * 0.17f));
        for (int i = 0; i < n; i++) {
            float px = bx[i], py = by[i];
            float sx, sy;
            if (drawn[i]) {
                float u = Ui.clamp((t - drawnAt[i]) / MOVE, 0, 1);
                int slot = 0;
                for (int k = 0; k < drawOrder.length; k++) if (drawOrder[k] == i) slot = k;
                float tx = x + w * 0.62f + slot * (br * 2 + 16), ty = y + h - 28;
                float e = Ui.easeOut(u);
                sx = u < 0.5f ? lerp(cx + px * R, cx, u * 2) : cx + (tx - cx) * (u - 0.5f) * 2;
                sy = u < 0.5f ? lerp(cy + py * R, cy + R, u * 2) : lerp(cy + R, ty, (u - 0.5f) * 2);
                if (u >= 1f) { sx = tx; sy = ty; }
            } else { sx = cx + px * R; sy = cy + py * R; }
            int col = 0xFF000000 | java.awt.Color.HSBtoRGB((i * 0.13f) % 1f, 0.55f, 0.95f);
            int rr = drawn[i] && t - drawnAt[i] > MOVE ? (int) (br * 1.5f) : br;
            disk(g, (int) sx, (int) sy, rr, col);
            Avatar.draw(g, names.get(i), (int) sx - rr + 2, (int) sy - rr + 2, rr * 2 - 4);
            if (drawn[i] && t - drawnAt[i] > MOVE) tag(g, f, names.get(i), (int) sx, (int) sy + rr + 2, 70, i == winner && endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
        }
        Ui.glow(g, cx - R, cy - R, R * 2, R * 2, 0xFFFFFFFF, 2, 0.25f);
        center(g, f, "DRAWN", x + (int) (w * 0.78f), y + h - 52, 0xFFB4B4C4, 1f);
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(x + w * 0.7f, y + h - 28, x, y, w);
        fx.draw(g);
    }
}
