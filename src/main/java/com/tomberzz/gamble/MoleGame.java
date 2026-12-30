package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Moles pop out of nine holes and a mallet whacks them. The winner's mole always ducks in time. */
final class MoleGame extends Minigame {
    private static final float UP = 0.95f;

    private final int n;
    private final List<float[]> pops = new ArrayList<>(); // {mole, hole, start, whacked(1/0)}
    private float finalAt;
    private int lastWhack = -1;

    MoleGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        float clock = 1.8f;
        int tease = 0;
        for (int k = 0; k < others.size(); k++) {
            pops.add(new float[]{others.get(k), rng.nextInt(9), clock, 1});
            clock += 0.85f;
            if (k % 3 == 2 && tease < 3) { pops.add(new float[]{winner, rng.nextInt(9), clock, 0}); clock += 0.9f; tease++; }
        }
        finalAt = clock + 0.4f;
        pops.add(new float[]{winner, 4, finalAt, 0});
        caption = "Whack them all!";
    }

    @Override
    protected void step(float dt) {
        int whacked = 0;
        for (float[] p : pops) if (p[3] == 1 && t > p[2] + 0.6f) whacked++;
        if (whacked != lastWhack) { lastWhack = whacked; if (whacked > 0) sound("entity.player.attack.knockback", 0.4f, 0.9f); }
        if (t > finalAt + 0.6f) { caption = names.get(winner) + " cannot be whacked!"; ending(3f); }
        else caption = whacked + " whacked";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(30, Math.min((w - 20) / 3, (h - 30) / 3));
        int ox = x + (w - cs * 3) / 2, oy = y + (h - cs * 3) / 2 + 6;
        int av = Math.max(14, (int) (cs * 0.55f));
        for (int hole = 0; hole < 9; hole++) {
            int hx = ox + (hole % 3) * cs + cs / 2, hy = oy + (hole / 3) * cs + cs * 2 / 3;
            disk(g, hx, hy, cs / 3, 0xFF2A1A0A);
            for (float[] p : pops) {
                if ((int) p[1] != hole || t < p[2] || t > p[2] + 1.3f) continue;
                float age = t - p[2];
                float rise = age < 0.25f ? age / 0.25f : age < UP ? 1f : Math.max(0f, 1f - (age - UP) / 0.3f);
                boolean smashed = p[3] == 1 && age > 0.6f;
                if (smashed) rise = Math.max(0f, 1f - (age - 0.6f) / 0.35f);
                int mole = (int) p[0];
                int ay = hy - (int) (rise * av) + 2;
                Avatar.draw(g, names.get(mole), hx - av / 2, ay - av / 4, av);
                if (smashed && age < 1.1f) for (int k = 0; k < 3; k++) {
                    double a = t * 8 + k * 2.1;
                    g.text(f, "*", hx + (int) (Math.cos(a) * 12), ay - av / 2 + (int) (Math.sin(a) * 4), 0xFFFFE066, true);
                }
                if (mole == winner && endAt >= 0) { g.fill(hx - 5, ay - av / 4 - 5, hx + 5, ay - av / 4 - 2, 0xFFFFD700); }
                // mallet
                if (p[3] == 1 && age > 0.3f && age < 0.95f) {
                    float swing = age < 0.55f ? (age - 0.3f) / 0.25f : 1f;
                    int my = (int) lerp(hy - av - 26, hy - av / 2, swing);
                    box(g, hx + 4, my - 6, hx + 8, my + 14, 0xFF8A5A2A);
                    box(g, hx - 10, my - 10, hx + 14, my + 2, 0xFFB0763A);
                } else if (p[3] == 0 && age > 0.55f && age < 0.9f) {
                    int my = (int) lerp(hy - av - 26, hy + 6, (age - 0.55f) / 0.35f);
                    box(g, hx + 14, my - 6, hx + 18, my + 14, 0xFF8A5A2A);
                    box(g, hx, my - 10, hx + 24, my + 2, 0xFFB0763A);
                    if (age > 0.82f) center(g, f, "MISS!", hx, hy - av - 14, 0xFFFFFFFF, 1f);
                }
            }
            box(g, hx - cs / 3 - 2, hy + 2, hx + cs / 3 + 2, hy + cs / 2 + 2, def.c2()); // dirt mound hides the lower part of the mole
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        if (endAt >= 0) celebrate(ox + cs * 1.5f, oy + cs * 1.7f, x, y, w);
        fx.draw(g);
    }
}
