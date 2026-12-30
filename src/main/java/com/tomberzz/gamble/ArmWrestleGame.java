package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** One-on-one arm wrestling. The hands wobble back and forth until the chosen winner slams the other arm down. */
final class ArmWrestleGame extends Minigame {
    private final int opp;
    private final boolean winnerLeft;
    private float m; // -1 = left player pinned, +1 = right player pinned

    ArmWrestleGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        opp = opponent();
        winnerLeft = rng.nextBoolean();
        caption = names.get(winner) + " vs " + names.get(opp);
    }

    @Override
    protected void step(float dt) {
        float u = Ui.clamp((t - 1.8f) / 7f, 0, 1);
        float dir = winnerLeft ? 1f : -1f; // winner pushes the marker towards the other side
        m = dir * (-0.15f + 1.2f * u * u) + 0.45f * (float) Math.sin(t * 3.2) * (1 - u) + 0.2f * (float) Math.sin(t * 7.1) * (1 - u);
        m = Ui.clamp(m, -1f, 1f);
        if (u >= 1f) { m = dir; caption = "SLAM! " + names.get(winner) + " wins!"; ending(3f); }
        else caption = t < 1.8f ? "Ready... grip..." : "Push!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        float shake = endAt >= 0 && t - endAt < 0.4f ? (float) Math.sin(t * 90) * 3f : 0f;
        int tableY = y + h * 3 / 5, cx = x + w / 2 + (int) shake;
        box(g, x + 10, tableY, x + w - 10, tableY + 10, 0xFF6A4020);
        box(g, x + 20, tableY + 10, x + 28, y + h - 8, 0xFF4A2A10);
        box(g, x + w - 28, tableY + 10, x + w - 20, y + h - 8, 0xFF4A2A10);
        int leftP = winnerLeft ? winner : opp, rightP = winnerLeft ? opp : winner;
        int elbowL = cx - (int) (w * 0.26f), elbowR = cx + (int) (w * 0.26f);
        float handX = cx + m * w * 0.09f;
        float handY = tableY - 4 - (1 - Math.abs(m)) * 26f;
        if (Math.abs(m) > 0.97f) handY = tableY - 4;
        line(g, elbowL, tableY - 3, handX - 4, handY, 0xFFE8B070, 5);
        line(g, elbowR, tableY - 3, handX + 4, handY, 0xFFD89860, 5);
        box(g, handX - 7, handY - 5, handX + 7, handY + 5, 0xFFF0C080);
        box(g, elbowL - 5, tableY - 8, elbowL + 5, tableY, 0xFF4A3A8A);
        box(g, elbowR - 5, tableY - 8, elbowR + 5, tableY, 0xFF8A3A3A);
        int av = Math.max(22, Math.min(34, h / 5));
        float lean = m * 5f;
        Avatar.draw(g, names.get(leftP), elbowL - av / 2 - 14, tableY - av - 14 + (int) (lean), av);
        Avatar.draw(g, names.get(rightP), elbowR - av / 2 + 14, tableY - av - 14 - (int) (lean), av);
        tag(g, f, names.get(leftP), elbowL - 14, tableY - av - 26, 80, 0xFFFFFFFF);
        tag(g, f, names.get(rightP), elbowR + 14, tableY - av - 26, 80, 0xFFFFFFFF);
        // strength bar
        int bw = (int) (w * 0.6f), bx = cx - bw / 2, by = y + 12;
        box(g, bx, by, bx + bw, by + 8, Ui.alpha(0xFF000000, 0.6f));
        box(g, bx, by, bx + bw / 2, by + 8, 0xFF3A8AE8);
        box(g, bx + bw / 2, by, bx + bw, by + 8, 0xFFE83A3A);
        int mk = bx + (int) ((m + 1f) / 2f * bw);
        box(g, mk - 2, by - 3, mk + 2, by + 11, 0xFFFFFFFF);
        crowd(g, f, x, y + h - 18, w, winner, opp);
        if (endAt >= 0) { center(g, f, "SLAM!", cx, tableY - 70, 0xFFFFE066, 2f); celebrate(handX, handY, x, y, w); }
        fx.draw(g);
    }
}
