package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Two teams pull one rope over a mud pit. The chosen winner anchors the team that wins. */
final class TugGame extends Minigame {
    private final int n;
    private final boolean[] left;
    private final boolean winnerLeft;
    private float p; // 0..1 how far the rope has been dragged towards the winner's team

    TugGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        left = new boolean[n];
        winnerLeft = rng.nextBoolean();
        for (int i = 0; i < n; i++) left[i] = i == winner ? winnerLeft : rng.nextBoolean();
        if (n > 1) {
            boolean other = false;
            for (int i = 0; i < n; i++) if (left[i] != winnerLeft) other = true;
            if (!other) { int k = winner == 0 ? 1 : 0; left[k] = !winnerLeft; }
        }
        caption = "Pull!";
    }

    @Override
    protected void step(float dt) {
        float u = Ui.clamp((t - 1.6f) / 9f, 0, 1);
        p = Ui.clamp(u * u * (3 - 2 * u) * 1.02f + 0.06f * (float) Math.sin(t * 2.6) * (1 - u), 0, 1);
        if (p >= 1f || u >= 1f) { p = 1f; caption = names.get(winner) + " anchors the winning team!"; ending(3f); }
        else caption = t < 1.6f ? "Take the rope..." : "Heave!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int ground = y + h * 2 / 3, cx = x + w / 2;
        box(g, x, ground, x + w, y + h, Ui.mix(def.c2(), 0xFF000000, 0.2f));
        box(g, cx - 26, ground, cx + 26, y + h, 0xFF4A2A10);
        for (int k = 0; k < 6; k++) g.fill(cx - 24 + k * 9, ground + 2 + (k % 2) * 3, cx - 20 + k * 9, ground + 5 + (k % 2) * 3, 0xFF6A4020);
        float dir = winnerLeft ? -1f : 1f;
        float markerX = cx + dir * p * (w * 0.3f) + (1 - p) * (float) Math.sin(t * 3) * 4f;
        int av = Math.max(12, Math.min(20, (w - 40) / Math.max(4, n) - 2));
        int lc = 0, rc = 0;
        for (int i = 0; i < n; i++) if (left[i]) lc++; else rc++;
        int li = 0, ri = 0;
        float ropeL = markerX - 24, ropeR = markerX + 24;
        for (int i = 0; i < n; i++) {
            boolean isLeft = left[i];
            int idx = isLeft ? li++ : ri++;
            float px = isLeft ? markerX - 30 - idx * (av + 3) : markerX + 30 + idx * (av + 3);
            float lean = (isLeft ? -1 : 1) * 3f * (1f + (float) Math.sin(t * 9 + i));
            float py = ground - av - 2 + (float) Math.abs(Math.sin(t * 6 + i)) * -2f;
            boolean losing = (isLeft != winnerLeft);
            if (losing && p > 0.9f) py += (p - 0.9f) * 60f;
            Avatar.draw(g, names.get(i), (int) (px + lean) - av / 2, (int) py, av);
            if (isLeft) ropeL = Math.min(ropeL, px - av); else ropeR = Math.max(ropeR, px + av);
            if (i == winner && endAt >= 0) Ui.outline(g, (int) (px + lean) - av / 2 - 1, (int) py - 1, av + 2, av + 2, 0xFFFFD700);
        }
        line(g, ropeL, ground - av / 2f, ropeR, ground - av / 2f, 0xFFC8A060, 2);
        box(g, markerX - 3, ground - av - 14, markerX + 3, ground - 2, 0xFFFF3030);
        box(g, markerX, ground - av - 14, markerX + 10, ground - av - 8, 0xFFFF3030);
        g.fill(cx - 1, ground - av - 20, cx + 1, ground + 2, Ui.alpha(0xFFFFFFFF, 0.5f));
        g.text(f, "TEAM " + (winnerLeft ? "LEFT" : "RIGHT") + " pulls " + (winnerLeft ? lc : rc), x + 8, y + 8, 0xFFFFE066, true);
        icon(g, def.item(), x + w - 22, y + 6, 1f);
        if (endAt >= 0) celebrate(markerX, ground - 30, x, y, w);
        fx.draw(g);
    }
}
