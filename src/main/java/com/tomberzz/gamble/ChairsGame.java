package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Musical chairs. Each round the music stops, everybody dives for a chair and one player is left standing. */
final class ChairsGame extends Minigame {
    private static final float START = 1.5f, MUSIC = 1.7f, SCRAMBLE = 0.7f, SHOW = 0.8f, ROUND = MUSIC + SCRAMBLE + SHOW;

    private final int n;
    private final int[] victims;
    private final float[] base, spd;
    private final int[][] chairOf; // [round][player] = chair index or -1
    private int lastRound = -1;
    private final List<Integer> boom = new ArrayList<>();

    ChairsGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        victims = new int[others.size()];
        for (int i = 0; i < victims.length; i++) victims[i] = others.get(i);
        base = new float[n]; spd = new float[n];
        for (int i = 0; i < n; i++) { base[i] = (float) (i * Math.PI * 2 / n); spd[i] = 1.1f + rng.nextFloat() * 0.3f; }
        chairOf = new int[victims.length][n];
        boolean[] out = new boolean[n];
        for (int r = 0; r < victims.length; r++) {
            List<Integer> alive = new ArrayList<>();
            for (int i = 0; i < n; i++) if (!out[i]) alive.add(i);
            List<Integer> seated = new ArrayList<>(alive);
            seated.remove((Integer) victims[r]);
            Collections.shuffle(seated, rng);
            java.util.Arrays.fill(chairOf[r], -1);
            for (int c = 0; c < seated.size(); c++) chairOf[r][seated.get(c)] = c;
            out[victims[r]] = true;
        }
        caption = "Dance!";
    }

    @Override
    protected void step(float dt) {
        int round = t < START ? -1 : (int) ((t - START) / ROUND);
        if (round >= victims.length) { caption = names.get(winner) + " gets the last chair!"; ending(3f); return; }
        if (round >= 0) {
            float lt = t - START - round * ROUND;
            caption = lt < MUSIC ? "Music is playing..." : lt < MUSIC + SCRAMBLE ? "STOP! Grab a chair!" : names.get(victims[round]) + " is out!";
            if (lt >= MUSIC && round != lastRound) { lastRound = round; boom.add(round); sound("block.note_block.bass", 0.6f, 0.6f); }
            if (lt < MUSIC && lt < 0.05f) sound("block.note_block.harp", 0.3f, 1f + round * 0.05f);
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int round = t < START ? 0 : Math.min(victims.length - 1, (int) ((t - START) / ROUND));
        if (victims.length == 0) round = 0;
        float lt = t < START ? 0f : t - START - round * ROUND;
        boolean finished = victims.length == 0 || t - START >= victims.length * ROUND;
        int cx = x + w / 2, cy = y + h / 2 + 4;
        int rp = Math.max(30, Math.min(w / 2 - 24, (h - 40) / 2)), rc = (int) (rp * 0.55f);
        boolean[] out = new boolean[n];
        for (int r = 0; r < round; r++) out[victims[r]] = true;
        if (finished) for (int v : victims) out[v] = true;
        int alive = 0;
        for (int i = 0; i < n; i++) if (!out[i]) alive++;
        int chairs = finished ? 1 : Math.max(1, alive - 1);
        disk(g, cx, cy, rc + 14, Ui.alpha(0xFF000000, 0.25f));
        for (int c = 0; c < chairs; c++) {
            double a = -Math.PI / 2 + c * Math.PI * 2 / chairs;
            int chx = cx + (int) (Math.cos(a) * rc), chy = cy + (int) (Math.sin(a) * rc);
            box(g, chx - 5, chy - 4, chx + 5, chy + 4, 0xFF8A5A2A);
            box(g, chx - 5, chy - 8, chx + 5, chy - 5, 0xFF6A3A1A);
        }
        boolean music = !finished && lt < MUSIC;
        for (int i = 0; i < n; i++) {
            if (out[i] && !(round < victims.length && victims[round] == i && lt < MUSIC + SCRAMBLE + SHOW && !finished)) continue;
            float px, py;
            double orbit = base[i] + spd[i] * t;
            float ox = cx + (float) Math.cos(orbit) * rp, oy = cy + (float) Math.sin(orbit) * rp;
            int ci = finished ? (i == winner ? 0 : -1) : chairOf[round][i];
            if (music || t < START) { px = ox; py = oy; }
            else {
                double ca = -Math.PI / 2 + Math.max(0, ci) * Math.PI * 2 / chairs;
                float tx = cx + (float) Math.cos(ca) * rc, ty = cy + (float) Math.sin(ca) * rc - 6;
                if (ci < 0) { tx = cx + (i % 3 - 1) * 18; ty = cy; }
                float u = Ui.easeOut((lt - MUSIC) / SCRAMBLE);
                double stopOrbit = base[i] + spd[i] * (START + round * ROUND + MUSIC);
                float sx = cx + (float) Math.cos(stopOrbit) * rp, sy = cy + (float) Math.sin(stopOrbit) * rp;
                px = lerp(sx, tx, u); py = lerp(sy, ty, u);
            }
            int av = Math.max(10, Math.min(16, rp / 3));
            Avatar.draw(g, names.get(i), (int) px - av / 2, (int) py - av / 2, av);
            if (!music && !finished && round < victims.length && victims[round] == i && lt > MUSIC + SCRAMBLE)
                g.text(f, "OUT!", (int) px - 10, (int) py - av, 0xFFFF4040, true);
            if (finished && i == winner) tag(g, f, names.get(i), (int) px, (int) py - av, 90, 0xFFFFD700);
        }
        for (int r : boom) fx.add(cx, cy, 14, 0xFFFFE066, 90);
        boom.clear();
        g.text(f, music ? "MUSIC" : "STOP", x + 8, y + 8, music ? 0xFF60FF90 : 0xFFFF6060, true);
        if (endAt >= 0) celebrate(cx, cy, x, y, w);
        fx.draw(g);
    }
}
