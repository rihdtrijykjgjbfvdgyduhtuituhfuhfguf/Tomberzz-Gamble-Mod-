package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Beat the Ender Dragon: shoot the end crystals, wait for it to land, then swing swords. The winner lands the final blow. */
final class EnderDragonGame extends Minigame {
    private static final int CRYSTALS = 5;
    private static final float C0 = 2.2f, CGAP = 1.15f, FLIGHT = 0.5f;

    private final int n, hits;
    private final float perch, hitStart;
    private final int[] shooter = new int[CRYSTALS];
    private final int[] attacker;
    private final long[] dmg;
    private final float[] hitT;
    private final long hpMax;
    private long hp;
    private int applied;
    private float deathAt = -1, flash;
    private final List<float[]> pops = new ArrayList<>();
    private boolean boom;

    EnderDragonGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        for (int k = 0; k < CRYSTALS; k++) shooter[k] = rng.nextInt(n);
        perch = C0 + CRYSTALS * CGAP + 0.9f;
        hits = Math.max(9, n * 2);
        hitStart = perch + 1.4f;
        attacker = new int[hits];
        dmg = new long[hits];
        hitT = new float[hits];
        hpMax = 600L * Math.max(4, n);
        hp = hpMax;
        double sum = 0;
        double[] wg = new double[hits - 1];
        for (int k = 0; k < hits - 1; k++) { wg[k] = 0.6 + rng.nextDouble(); sum += wg[k]; }
        long used = 0;
        for (int k = 0; k < hits - 1; k++) { dmg[k] = Math.max(1, (long) (hpMax * 0.93 * wg[k] / sum)); used += dmg[k]; }
        dmg[hits - 1] = hpMax - used;
        int prev = -1;
        for (int k = 0; k < hits; k++) {
            hitT[k] = hitStart + k * 0.6f + (k == hits - 1 ? 0.5f : 0f);
            if (k == hits - 1) attacker[k] = winner;
            else { int a = rng.nextInt(n); if (n > 1 && a == prev) a = (a + 1) % n; attacker[k] = a; prev = a; }
        }
        caption = "Shoot the end crystals!";
    }

    @Override
    protected void step(float dt) {
        flash = Math.max(0f, flash - dt);
        while (applied < hits && t >= hitT[applied] + 0.25f) {
            hp -= dmg[applied];
            flash = 0.15f;
            pops.add(new float[]{t, dmg[applied], rng.nextFloat()});
            sound("entity.ender_dragon.hurt", 0.25f, 1.2f);
            if (applied == hits - 1) { deathAt = t; hp = 0; boom = true; sound("entity.ender_dragon.death", 0.7f, 1f); }
            applied++;
        }
        if (deathAt >= 0) { caption = names.get(winner) + " slays the Ender Dragon!"; if (t > deathAt + 2f) ending(2.4f); }
        else if (t < perch) caption = "Shoot the end crystals!";
        else if (t < hitStart) caption = "The dragon lands! Attack!";
        else caption = "Dragon HP: " + Math.max(0, hp * 100 / hpMax) + "%";
    }

    private float[] dragonPos(float time, int x, int y, int w, int h) {
        float cx = x + w / 2f, cy = y + h * 0.28f;
        if (time >= perch) { float u = Ui.easeOut((time - perch) / 1.0f); return new float[]{cx, lerpf(cy + (float) Math.sin(perch) * 0, y + h * 0.5f, u)}; }
        return new float[]{cx + (float) Math.sin(time * 0.9) * w * 0.32f, cy + (float) Math.sin(time * 1.8 + 1) * h * 0.12f};
    }

    private static float lerpf(float a, float b, float u) { return a + (b - a) * u; }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF0A0614, 0xFF2A1A44);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.25f));
        for (int k = 0; k < 40; k++) g.fill(x + (k * 53) % w, y + (k * 31) % (h * 2 / 3), x + (k * 53) % w + 1, y + (k * 31) % (h * 2 / 3) + 1, Ui.alpha(0xFFFFFFFF, 0.3f + 0.4f * (float) Math.abs(Math.sin(t + k))));
        int ground = y + h - 20;
        box(g, x, ground, x + w, y + h, 0xFFD8D8A0);
        box(g, x, ground, x + w, ground + 3, 0xFFB8B880);
        // pillars + crystals
        float[] cx = new float[CRYSTALS], cy = new float[CRYSTALS];
        for (int k = 0; k < CRYSTALS; k++) {
            int px = x + (int) (w * (0.1f + 0.2f * k));
            int ph = 40 + (k * 37 % 40);
            box(g, px - 6, ground - ph, px + 6, ground, 0xFF14101C);
            cx[k] = px; cy[k] = ground - ph - 10;
            boolean alive = t < C0 + k * CGAP + FLIGHT;
            if (alive) {
                float bob = (float) Math.sin(t * 2 + k) * 2f;
                int cr = 7;
                for (int d = -cr; d <= cr; d++) { int ww = cr - Math.abs(d); g.fill(px - ww, (int) (cy[k] + bob) + d, px + ww + 1, (int) (cy[k] + bob) + d + 1, d % 2 == 0 ? 0xFFE060FF : 0xFFFFFFFF); }
                line(g, px, cy[k] + bob, px, ground - ph, Ui.alpha(0xFFFF80FF, 0.5f), 1);
                if (t >= perch - 0.5f) { }
            }
        }
        // players on the island
        int av = Math.max(12, Math.min(20, w / (n + 3)));
        float[] ax = new float[n], ay = new float[n];
        for (int i = 0; i < n; i++) { ax[i] = x + (i + 0.5f) * w / n; ay[i] = ground - av; }
        // dragon
        float[] dp = dragonPos(t, x, y, w, h);
        boolean dead = deathAt >= 0;
        if (!dead || t - deathAt < 0.9f) {
            float scale = t >= perch ? 1.5f : 1f;
            for (int k = 7; k >= 1; k--) {
                float[] bp = dragonPos(Math.max(0, t - k * 0.13f), x, y, w, h);
                int bs = (int) ((13 - k) * scale);
                box(g, bp[0] - bs / 2f, bp[1] - bs / 3f, bp[0] + bs / 2f, bp[1] + bs / 3f, 0xFF16121E);
            }
            int hs = (int) (16 * scale);
            float wing = (float) Math.sin(t * 7) * 8f * (t >= perch ? 0.3f : 1f);
            for (int k = 0; k < 5; k++) { box(g, dp[0] - 6 - k * 5, dp[1] - 6 - k * 4 - wing, dp[0] - 2 - k * 5, dp[1] - 4 - wing, 0xFF2A2438); box(g, dp[0] + 2 + k * 5, dp[1] - 6 - k * 4 - wing, dp[0] + 6 + k * 5, dp[1] - 4 - wing, 0xFF2A2438); }
            box(g, dp[0] - hs / 2f, dp[1] - hs / 3f, dp[0] + hs / 2f, dp[1] + hs / 3f, flash > 0 ? 0xFFFFFFFF : 0xFF22202E);
            box(g, dp[0] - hs / 3f, dp[1] - 3, dp[0] - hs / 6f, dp[1], 0xFFE060FF);
            box(g, dp[0] + hs / 6f, dp[1] - 3, dp[0] + hs / 3f, dp[1], 0xFFE060FF);
        }
        // arrows at crystals
        for (int k = 0; k < CRYSTALS; k++) {
            float lt = t - (C0 + k * CGAP);
            if (lt >= 0 && lt <= FLIGHT) {
                float u = lt / FLIGHT;
                float sx = ax[shooter[k]], sy = ay[shooter[k]];
                float px = lerp(sx, cx[k], u), py = lerp(sy, cy[k], u) - (float) Math.sin(u * Math.PI) * 24f;
                line(g, px - 8, py + 2, px, py, 0xFFCCAA66, 1);
                box(g, px - 1, py - 1, px + 2, py + 2, 0xFFFFFFFF);
            } else if (lt > FLIGHT && lt < FLIGHT + 0.08f) fx.add(cx[k], cy[k], 30, 0xFFE060FF, 150);
        }
        // sword hits
        for (int k = 0; k < hits; k++) {
            float lt = t - hitT[k];
            if (lt >= 0 && lt <= 0.5f) {
                int a = attacker[k];
                float u = lt < 0.25f ? lt / 0.25f : 1f - (lt - 0.25f) / 0.25f;
                ax[a] = lerp(ax[a], dp[0], 0.55f * u);
                ay[a] = lerp(ay[a], dp[1] + 10, 0.55f * u);
                if (lt > 0.2f && lt < 0.3f) line(g, ax[a], ay[a], dp[0] + 8, dp[1] - 2, 0xFFFFFFFF, 2);
            }
        }
        for (int i = 0; i < n; i++) Avatar.draw(g, names.get(i), (int) ax[i] - av / 2, (int) ay[i], av);
        for (float[] p : pops) { float age = t - p[0]; if (age < 1f) g.text(f, "-" + (long) p[1], (int) (dp[0] + (p[2] - 0.5f) * 40), (int) (dp[1] - 20 - age * 26), Ui.alpha(0xFFFFE066, 1f - age), true); }
        if (t >= perch - 0.2f && !dead) {
            int bw = (int) (w * 0.5f), bx = x + (w - bw) / 2;
            box(g, bx - 1, y + 8, bx + bw + 1, y + 16, Ui.alpha(0xFF000000, 0.7f));
            box(g, bx, y + 9, bx + (int) (bw * Ui.clamp(hp / (float) hpMax, 0, 1)), y + 15, 0xFFB030E0);
            center(g, f, "Ender Dragon", x + w / 2, y - 1, 0xFFFFFFFF, 1f);
        }
        if (boom) { boom = false; fx.add(dp[0], dp[1], 90, 0xFFE060FF, 190); fx.add(dp[0], dp[1], 50, 0xFFFFFFFF, 140); }
        if (dead && t - deathAt > 0.3f) { // beam of light and experience orbs flying to the winner
            float bu = Ui.clamp((t - deathAt - 0.3f) / 0.5f, 0, 1);
            box(g, dp[0] - 3, y, dp[0] + 3, y + (h * bu), Ui.alpha(0xFFE8B0FF, 0.5f));
            for (int k = 0; k < 14; k++) {
                float u = Ui.clamp((t - deathAt - 0.6f - k * 0.05f) / 0.8f, 0, 1);
                if (u <= 0 || u >= 1) continue;
                disk(g, (int) lerp(dp[0], ax[winner] + av / 2f, u * u), (int) lerp(dp[1], ay[winner], u * u), 2, 0xFF80FF40);
            }
        }
        if (endAt >= 0) { center(g, f, "LEVEL UP!", (int) ax[winner], (int) ay[winner] - 26, 0xFF80FF40, 1.5f); celebrate(ax[winner], ay[winner], x, y, w); }
        fx.draw(g);
    }
}
