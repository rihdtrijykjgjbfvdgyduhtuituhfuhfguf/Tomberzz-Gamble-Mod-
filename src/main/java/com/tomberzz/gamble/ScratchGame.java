package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A stack of scratch cards. The last one has three matching faces: the chosen winner. */
final class ScratchGame extends Minigame {
    private static final float START = 1.4f, PER = 2.6f, COLS = 10, ROWS = 5;

    private final int n, cards;
    private final int[][] faces; // [card][3]
    private float revealAt;

    ScratchGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        cards = n >= 3 ? 3 : 2;
        faces = new int[cards][3];
        for (int c = 0; c < cards - 1; c++) {
            for (int k = 0; k < 3; k++) faces[c][k] = rng.nextInt(n);
            if (n > 1 && faces[c][0] == faces[c][1] && faces[c][1] == faces[c][2]) faces[c][2] = (faces[c][2] + 1) % n;
        }
        for (int k = 0; k < 3; k++) faces[cards - 1][k] = winner;
        revealAt = START + cards * PER;
        caption = "Scratch it!";
    }

    @Override
    protected void step(float dt) {
        int card = (int) Math.min(cards - 1, Math.max(0, (t - START) / PER));
        if (t >= revealAt) { caption = "Three " + names.get(winner) + "! A WINNER!"; ending(3f); }
        else if (t >= START) caption = card == cards - 1 ? "This one feels lucky..." : "Not a winner... next card!";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int card = t < START ? 0 : (int) Math.min(cards - 1, (t - START) / PER);
        float lt = t < START ? 0f : Math.min(PER, t - START - card * PER);
        if (t >= revealAt) { card = cards - 1; lt = PER; }
        int cw = Math.min(w - 40, 330), chh = Math.min(h - 40, 130);
        int cx = x + (w - cw) / 2, cy = y + (h - chh) / 2 - 4;
        Ui.rrect(g, cx - 4, cy - 4, cw + 8, chh + 8, 0xFFE8E8F0);
        Ui.outline(g, cx - 4, cy - 4, cw + 8, chh + 8, 0xFFFFD700);
        center(g, f, "LUCKY FACES", cx + cw / 2, cy + 2, 0xFF5A3A9A, 1.2f);
        center(g, f, "Match all 3 to win!", cx + cw / 2, cy + 16, 0xFF7A7A8A, 0.8f);
        int pw = (cw - 40) / 3, ph = chh - 46;
        for (int p = 0; p < 3; p++) {
            int px = cx + 10 + p * (pw + 10), py = cy + 30;
            Ui.rrect(g, px, py, pw, ph, 0xFFFFFFFF);
            int av = Math.min(pw - 10, ph - 6);
            Avatar.draw(g, names.get(faces[card][p]), px + (pw - av) / 2, py + (ph - av) / 2, av);
            // silver coating, scratched away along a serpentine path
            float prog = Ui.clamp(((lt - p * (PER / 3f)) / (PER / 3f)), 0, 1);
            int total = (int) (COLS * ROWS);
            int cleared = (int) (prog * total);
            int cwid = Math.max(2, pw / (int) COLS), chei = Math.max(2, ph / (int) ROWS);
            for (int cell = 0; cell < total; cell++) {
                int row = cell / (int) COLS, col = cell % (int) COLS;
                if (row % 2 == 1) col = (int) COLS - 1 - col;
                if (cell < cleared) continue;
                g.fill(px + col * cwid, py + row * chei, Math.min(px + pw, px + (col + 1) * cwid), Math.min(py + ph, py + (row + 1) * chei), (row + col) % 2 == 0 ? 0xFFC8C8D0 : 0xFFB4B4BE);
            }
            if (prog > 0 && prog < 1) {
                int cell = Math.min(total - 1, cleared);
                int row = cell / (int) COLS, col = cell % (int) COLS;
                if (row % 2 == 1) col = (int) COLS - 1 - col;
                disk(g, px + col * cwid + cwid / 2, py + row * chei + chei / 2, 5, 0xFFF0C030);
                fx.add(px + col * cwid, py + row * chei, 1, 0xFFC8C8D0, 40);
            }
        }
        g.text(f, "Card " + (card + 1) + " / " + cards, x + 8, y + 8, 0xFFFFFFFF, true);
        if (endAt >= 0) { Ui.glow(g, cx - 4, cy - 4, cw + 8, chh + 8, 0xFFFFD700, 5, 1f); celebrate(cx + cw / 2f, cy + chh / 2f, x, y, w); }
        fx.draw(g);
    }
}
