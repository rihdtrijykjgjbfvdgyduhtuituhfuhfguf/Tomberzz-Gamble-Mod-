package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A real tic-tac-toe game between the winner and one other player, replayed until the chosen winner wins it. */
final class TttGame extends Minigame {
    private static final int[][] LINES = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};

    private final int opp;
    private final boolean winnerIsX;
    private final List<Integer> moves = new ArrayList<>();
    private int[] winLine;

    TttGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        opp = opponent();
        boolean wx = true;
        for (int attempt = 0; attempt < 600; attempt++) {
            wx = rng.nextBoolean();
            List<Integer> mv = new ArrayList<>();
            int[] board = new int[9];
            List<Integer> free = new ArrayList<>();
            for (int i = 0; i < 9; i++) free.add(i);
            int turn = 1; // 1 = X
            int[] line = null;
            while (!free.isEmpty() && line == null) {
                int c = free.remove(rng.nextInt(free.size()));
                board[c] = turn;
                mv.add(c);
                for (int[] l : LINES) if (board[l[0]] == turn && board[l[1]] == turn && board[l[2]] == turn) line = l;
                turn = -turn;
            }
            if (line != null) {
                int lastMover = board[line[0]];
                if ((lastMover == 1) == wx) { moves.addAll(mv); winLine = line; break; }
            }
        }
        if (winLine == null) { winLine = LINES[0]; moves.clear(); for (int c : new int[]{0, 3, 1, 4, 2}) moves.add(c); wx = true; }
        winnerIsX = wx;
        caption = names.get(winner) + " vs " + names.get(opp);
    }

    @Override
    protected void step(float dt) {
        int shown = (int) Math.max(0, (t - 1.5f) / 0.85f);
        if (shown >= moves.size()) { caption = names.get(winner) + " wins!"; ending(3f); }
        else if (t > 1.5f) caption = ((shown % 2 == 0) == winnerIsX ? names.get(winner) : names.get(opp)) + " to move";
    }

    private void xMark(GuiGraphicsExtractor g, int cx, int cy, int r, int col) {
        for (int i = -r; i <= r; i++) {
            g.fill(cx + i - 1, cy + i - 1, cx + i + 2, cy + i + 2, col);
            g.fill(cx + i - 1, cy - i - 1, cx + i + 2, cy - i + 2, col);
        }
    }

    private void oMark(GuiGraphicsExtractor g, int cx, int cy, int r, int col) {
        for (int k = 0; k < 64; k++) {
            double a = k * Math.PI * 2 / 64;
            int px = cx + (int) (Math.cos(a) * r), py = cy + (int) (Math.sin(a) * r);
            g.fill(px - 1, py - 1, px + 2, py + 2, col);
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(20, Math.min((w - 160) / 3, (h - 60) / 3));
        int ox = x + (w - cs * 3) / 2, oy = y + 16;
        for (int k = 1; k < 3; k++) {
            g.fill(ox + k * cs - 1, oy + 4, ox + k * cs + 1, oy + 3 * cs - 4, 0xFFFFFFFF);
            g.fill(ox + 4, oy + k * cs - 1, ox + 3 * cs - 4, oy + k * cs + 1, 0xFFFFFFFF);
        }
        int shown = (int) Math.max(0, Math.min(moves.size(), (t - 1.5f) / 0.85f + 1));
        for (int m = 0; m < shown; m++) {
            int cell = moves.get(m);
            float pop = Ui.easeBack(((t - 1.5f) - m * 0.85f) / 0.3f);
            int cx = ox + (cell % 3) * cs + cs / 2, cy = oy + (cell / 3) * cs + cs / 2;
            int r = (int) (cs * 0.3f * Ui.clamp(pop, 0, 1.1f));
            if (m % 2 == 0) xMark(g, cx, cy, r, 0xFFFF5A5A); else oMark(g, cx, cy, r, 0xFF5AB4FF);
        }
        if (endAt >= 0 && winLine != null) {
            for (int k = 0; k < 3; k++) {
                int c = winLine[k];
                Ui.outline(g, ox + (c % 3) * cs + 3, oy + (c / 3) * cs + 3, cs - 6, cs - 6, Ui.alpha(0xFFFFD700, 0.6f + 0.4f * (float) Math.sin(t * 10)));
            }
        }
        int xp = winnerIsX ? winner : opp, op = winnerIsX ? opp : winner;
        int sideY = y + h / 2 - 30;
        Avatar.draw(g, names.get(xp), x + 14, sideY, 26);
        g.text(f, "X", x + 22, sideY + 30, 0xFFFF5A5A, true);
        tag(g, f, names.get(xp), x + 27, sideY - 12, 80, 0xFFFFFFFF);
        Avatar.draw(g, names.get(op), x + w - 40, sideY, 26);
        g.text(f, "O", x + w - 32, sideY + 30, 0xFF5AB4FF, true);
        tag(g, f, names.get(op), x + w - 27, sideY - 12, 80, 0xFFFFFFFF);
        crowd(g, f, x, y + h - 18, w, winner, opp);
        if (endAt >= 0) celebrate(x + w / 2f, y + h / 2f, x, y, w);
        fx.draw(g);
    }
}
