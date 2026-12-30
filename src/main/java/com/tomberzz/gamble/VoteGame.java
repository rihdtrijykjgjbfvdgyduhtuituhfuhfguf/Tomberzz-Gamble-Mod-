package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** An emergency meeting. Each round everyone votes and somebody is ejected into space; the winner is never voted out. */
final class VoteGame extends Minigame {
    private static final float START = 1.5f, TALK = 1.0f, VOTES = 1.5f, EJECT = 1.1f, ROUND = TALK + VOTES + EJECT;

    private final int n;
    private final int[] victims;
    private final int[][] votes; // [round][voter] = target or -1
    private final int[] counts;
    private int lastRound = -1;

    VoteGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        victims = new int[others.size()];
        for (int i = 0; i < victims.length; i++) victims[i] = others.get(i);
        votes = new int[victims.length][n];
        counts = new int[victims.length];
        boolean[] out = new boolean[n];
        for (int r = 0; r < victims.length; r++) {
            List<Integer> alive = new ArrayList<>();
            for (int i = 0; i < n; i++) if (!out[i]) alive.add(i);
            int v = victims[r];
            int[] tally;
            do {
                tally = new int[n];
                java.util.Arrays.fill(votes[r], -1);
                for (int voter : alive) {
                    if (voter == v) continue;
                    int target = v;
                    if (alive.size() > 2 && rng.nextInt(100) < 30) { do { target = alive.get(rng.nextInt(alive.size())); } while (target == voter); }
                    votes[r][voter] = target;
                    tally[target]++;
                }
                int max = 0;
                for (int i = 0; i < n; i++) if (i != v) max = Math.max(max, tally[i]);
                if (tally[v] > max) break;
            } while (true);
            counts[r] = tally[v];
            out[v] = true;
        }
        caption = "Emergency meeting!";
    }

    @Override
    protected void step(float dt) {
        int round = t < START ? -1 : (int) ((t - START) / ROUND);
        if (round >= victims.length) { caption = names.get(winner) + " is the last crewmate!"; ending(3f); return; }
        if (round < 0) return;
        float lt = t - START - round * ROUND;
        caption = lt < TALK ? "Discussion..." : lt < TALK + VOTES ? "Voting..." : names.get(victims[round]) + " was ejected (" + counts[round] + " votes)";
        if (lt >= TALK + VOTES && round != lastRound) { lastRound = round; sound("entity.enderman.teleport", 0.4f, 0.7f); }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        for (int k = 0; k < 24; k++) g.fill(x + (k * 37) % w, y + (k * 53) % h, x + (k * 37) % w + 1, y + (k * 53) % h + 1, Ui.alpha(0xFFFFFFFF, 0.6f));
        int round = t < START ? 0 : Math.min(victims.length - 1, (int) ((t - START) / ROUND));
        boolean finished = victims.length == 0 || t - START >= victims.length * ROUND;
        float lt = t < START ? 0 : t - START - round * ROUND;
        boolean[] out = new boolean[n];
        for (int r = 0; r < round; r++) out[victims[r]] = true;
        if (finished) for (int v : victims) out[v] = true;
        int cx = x + w / 2, cy = y + h / 2 + 4;
        int R = Math.max(30, Math.min(w / 2 - 34, (h - 50) / 2));
        disk(g, cx, cy, R - 8, 0xFF3A3A4E);
        disk(g, cx, cy, R - 14, 0xFF2A2A3A);
        center(g, f, "EMERGENCY", cx, cy - 8, 0xFFFF4040, 1f);
        center(g, f, "MEETING", cx, cy + 2, 0xFFFF4040, 1f);
        int av = Math.max(14, Math.min(24, R / 2));
        float[] ax = new float[n], ay = new float[n];
        for (int i = 0; i < n; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 2 / n;
            ax[i] = cx + (float) Math.cos(a) * R; ay[i] = cy + (float) Math.sin(a) * R;
        }
        boolean voting = !finished && lt >= TALK && lt < TALK + VOTES + 0.3f;
        if (voting) {
            float shown = Ui.clamp((lt - TALK) / VOTES, 0, 1);
            for (int i = 0; i < n; i++) {
                int tgt = votes[round][i];
                if (tgt < 0 || out[i] || i > shown * n) continue;
                line(g, ax[i], ay[i], lerp(ax[i], ax[tgt], 0.85f), lerp(ay[i], ay[tgt], 0.85f), Ui.alpha(0xFFFF6060, 0.8f), 1);
                disk(g, (int) lerp(ax[i], ax[tgt], 0.85f), (int) lerp(ay[i], ay[tgt], 0.85f), 2, 0xFFFFFFFF);
            }
        }
        for (int i = 0; i < n; i++) {
            float px = ax[i], py = ay[i];
            boolean ejecting = !finished && victims[round] == i && lt >= TALK + VOTES;
            if (out[i] && !ejecting) continue;
            int size = av;
            if (ejecting) {
                float u = Ui.clamp((lt - TALK - VOTES) / EJECT, 0, 1);
                px = lerp(px, x + w + 30, u); py = lerp(py, y - 10, u * u);
                size = Math.max(4, (int) (av * (1 - u * 0.8f)));
            }
            Avatar.draw(g, names.get(i), (int) px - size / 2, (int) py - size / 2, size);
            if (!ejecting) tag(g, f, names.get(i), (int) px, (int) py + av / 2 + 1, 66, finished && i == winner ? 0xFFFFD700 : 0xFFFFFFFF);
            if (!finished && lt < TALK && !out[i]) g.text(f, ".".repeat(1 + (int) (t * 3 + i) % 3), (int) px + av / 2, (int) py - av / 2 - 8, 0xFFFFFFFF, true);
        }
        if (endAt >= 0) celebrate(cx, cy, x, y, w);
        fx.draw(g);
    }
}
