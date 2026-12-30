package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A casino roulette wheel with a pocket for every player. The ball spirals in and drops into the winner's pocket. */
final class RouletteGame extends Minigame {
    private static final float START = 1.2f, SPIN = 8f;

    private final int seg;
    private final float segA, w0, spinK;
    private int lastPocket = -1;

    RouletteGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        seg = names.size();
        segA = 360f / seg;
        w0 = rng.nextFloat() * 360f;
        spinK = 5 + rng.nextInt(3);
        caption = "No more bets!";
    }

    private float wheelAngle(float time) { return w0 + time * 34f; }

    private float ballAngle(float time) {
        float u = Ui.clamp((time - START) / SPIN, 0, 1);
        float e = 1f - (float) Math.pow(1f - u, 3);
        float phiF = (winner + 0.5f) * segA;
        return wheelAngle(START + SPIN) + phiF + 360f * spinK * (1f - e);
    }

    @Override
    protected void step(float dt) {
        float u = (t - START) / SPIN;
        if (t >= START && u < 1f) {
            float rel = (((ballAngle(t) - wheelAngle(t)) % 360f) + 360f) % 360f;
            int pocket = Math.min(seg - 1, (int) (rel / segA));
            if (pocket != lastPocket) { lastPocket = pocket; if (u > 0.3f) sound("block.note_block.hat", 0.2f, 1.4f); }
            caption = u < 0.7f ? "Rien ne va plus..." : "The ball is slowing down...";
        } else if (u >= 1f) { caption = "The ball lands on " + names.get(winner) + "!"; ending(3f); }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cx = x + w / 2, cy = y + h / 2 + 6;
        int R = Math.max(36, Math.min(w / 2 - 12, (h - 24) / 2));
        disk(g, cx, cy, R + 6, 0xFF4A2A10);
        disk(g, cx, cy, R, 0xFF1A1A22);
        float wa = wheelAngle(Math.max(0, t));
        int r0 = (int) (R * 0.5f), r1 = (int) (R * 0.82f);
        float stepDeg = Math.max(1.5f, (float) Math.toDegrees(3.4f / R));
        for (int s = 0; s < seg; s++) {
            int col = s % 2 == 0 ? 0xFFC82828 : 0xFF202024;
            if (seg > 4 && s == 0) col = 0xFF1A8A3A;
            float a0 = s * segA + wa;
            for (float a = a0 + 0.5f; a < a0 + segA - 0.5f; a += stepDeg) {
                double rad = Math.toRadians(a);
                float sn = (float) Math.sin(rad), cs = (float) Math.cos(rad);
                for (int r = r0; r < r1; r += 4) g.fill((int) (cx + sn * r) - 2, (int) (cy - cs * r) - 2, (int) (cx + sn * r) + 2, (int) (cy - cs * r) + 2, col);
            }
            double rm = Math.toRadians(a0 + segA / 2f);
            int av = Math.max(8, Math.min(14, (int) (2 * Math.PI * (r0 + r1) / 2 / seg) - 2));
            Avatar.draw(g, names.get(s), (int) (cx + Math.sin(rm) * (r0 + r1) / 2) - av / 2, (int) (cy - Math.cos(rm) * (r0 + r1) / 2) - av / 2, av);
        }
        disk(g, cx, cy, (int) (R * 0.34f), 0xFF8A6A2A);
        disk(g, cx, cy, (int) (R * 0.22f), 0xFFD8B050);
        for (int k = 0; k < 4; k++) { double a = Math.toRadians(wa * 1.3 + k * 90); line(g, cx, cy, cx + (float) Math.sin(a) * R * 0.32f, cy - (float) Math.cos(a) * R * 0.32f, 0xFFD8B050, 2); }
        // the ball
        if (t >= START - 0.3f) {
            float u = Ui.clamp((t - START) / SPIN, 0, 1);
            float ba = (float) Math.toRadians(ballAngle(Math.max(START, Math.min(t, START + SPIN + 5f))));
            if (t > START + SPIN) ba = (float) Math.toRadians(wheelAngle(t) + (winner + 0.5f) * segA);
            float rr = lerp(R * 0.92f, (r0 + r1) / 2f, Ui.clamp((u - 0.7f) / 0.3f, 0, 1) * Ui.clamp((u - 0.7f) / 0.3f, 0, 1));
            float bx = cx + (float) Math.sin(ba) * rr, by = cy - (float) Math.cos(ba) * rr;
            disk(g, (int) bx, (int) by, 3, 0xFFFFFFFF);
            if (u >= 1f) Ui.glow(g, (int) bx - 4, (int) by - 4, 8, 8, 0xFFFFD700, 4, 1f);
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) { tag(g, f, names.get(winner), cx, y + 8, 120, 0xFFFFD700); celebrate(cx, cy, x, y, w); }
        fx.draw(g);
    }
}
