package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The chosen winner is the chomper. The maze is real: the chomper finds its way to each ghost and eats it. */
final class PacmanGame extends Minigame {
    private static final int COLS = 15, ROWS = 9;

    private final int n;
    private final int[] gx, gy, gtx, gty;
    private final float[] gp;
    private final boolean[] eaten;
    private final boolean[][] dot = new boolean[COLS][ROWS];
    private float pxc = 0, pyc = 0, ghostClock;
    private int pcx = 0, pcy = 0, tcx = 0, tcy = 0, dirX = 1;
    private boolean moving;

    PacmanGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        gx = new int[n]; gy = new int[n]; gtx = new int[n]; gty = new int[n]; gp = new float[n]; eaten = new boolean[n];
        List<int[]> free = new ArrayList<>();
        for (int c = 0; c < COLS; c++) for (int r = 0; r < ROWS; r++) { dot[c][r] = !wall(c, r); if (!wall(c, r) && (c + r) > 6) free.add(new int[]{c, r}); }
        Collections.shuffle(free, rng);
        int k = 0;
        for (int i = 0; i < n; i++) {
            if (i == winner) continue;
            gx[i] = free.get(k)[0]; gy[i] = free.get(k)[1]; gtx[i] = gx[i]; gty[i] = gy[i]; k++;
        }
        caption = "Waka waka waka!";
    }

    private static boolean wall(int c, int r) { return c % 2 == 1 && r % 2 == 1; }
    private static boolean ok(int c, int r) { return c >= 0 && r >= 0 && c < COLS && r < ROWS && !wall(c, r); }

    private int[] nextStep() {
        int best = -1, bd = 999;
        int[][] dist = new int[COLS][ROWS];
        for (int[] row : dist) java.util.Arrays.fill(row, -1);
        // BFS from pac
        List<int[]> q = new ArrayList<>();
        q.add(new int[]{pcx, pcy, -1, -1});
        dist[pcx][pcy] = 0;
        int[][] firstX = new int[COLS][ROWS], firstY = new int[COLS][ROWS];
        int head = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (head < q.size()) {
            int[] cur = q.get(head++);
            for (int[] d : dirs) {
                int nx = cur[0] + d[0], ny = cur[1] + d[1];
                if (!ok(nx, ny) || dist[nx][ny] >= 0) continue;
                dist[nx][ny] = dist[cur[0]][cur[1]] + 1;
                firstX[nx][ny] = cur[2] < 0 ? nx : firstX[cur[0]][cur[1]];
                firstY[nx][ny] = cur[2] < 0 ? ny : firstY[cur[0]][cur[1]];
                q.add(new int[]{nx, ny, 0, 0});
            }
        }
        for (int i = 0; i < n; i++) {
            if (i == winner || eaten[i]) continue;
            int d = dist[gx[i]][gy[i]];
            if (d > 0 && d < bd) { bd = d; best = i; }
        }
        if (best < 0) return null;
        return new int[]{firstX[gx[best]][gy[best]], firstY[gx[best]][gy[best]]};
    }

    @Override
    protected void step(float dt) {
        // ghosts wander
        ghostClock += dt;
        for (int i = 0; i < n; i++) {
            if (i == winner || eaten[i]) continue;
            gp[i] = Math.min(1f, gp[i] + dt * 2.5f);
            if (gp[i] >= 1f) { gx[i] = gtx[i]; gy[i] = gty[i]; }
        }
        if (ghostClock > 0.5f) {
            ghostClock = 0;
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int i = 0; i < n; i++) {
                if (i == winner || eaten[i]) continue;
                int[] d = dirs[rng.nextInt(4)];
                if (ok(gx[i] + d[0], gy[i] + d[1])) { gtx[i] = gx[i] + d[0]; gty[i] = gy[i] + d[1]; gp[i] = 0; }
            }
        }
        if (t < 1.2f) return;
        float speed = 8f;
        if (!moving) {
            int[] nx = nextStep();
            if (nx != null) { tcx = nx[0]; tcy = nx[1]; dirX = tcx >= pcx ? 1 : -1; moving = true; }
        }
        if (moving) {
            float dx = tcx - pxc, dy = tcy - pyc, dist = (float) Math.sqrt(dx * dx + dy * dy);
            float stepLen = speed * dt;
            if (dist <= stepLen) { pxc = tcx; pyc = tcy; pcx = tcx; pcy = tcy; moving = false; dot[pcx][pcy] = false; }
            else { pxc += dx / dist * stepLen; pyc += dy / dist * stepLen; }
        }
        int left = 0;
        for (int i = 0; i < n; i++) {
            if (i == winner || eaten[i]) continue;
            float gxx = lerp(gx[i], gtx[i], gp[i]), gyy = lerp(gy[i], gty[i], gp[i]);
            if (Math.abs(gxx - pxc) < 0.55f && Math.abs(gyy - pyc) < 0.55f) { eaten[i] = true; eatenPending.add(i); sound("entity.generic.eat", 0.5f, 1.3f); }
            else left++;
        }
        if (left == 0) { caption = names.get(winner) + " ate everyone!"; ending(3f); }
        else caption = left + " ghosts left";
    }

    private final List<Integer> eatenPending = new ArrayList<>();

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, 0xFF05052A, 0xFF000010);
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFF3A3AFF, 0.7f));
        int cs = Math.max(10, Math.min((w - 12) / COLS, (h - 12) / ROWS));
        int ox = x + (w - cs * COLS) / 2, oy = y + (h - cs * ROWS) / 2;
        for (int c = 0; c < COLS; c++)
            for (int r = 0; r < ROWS; r++) {
                if (wall(c, r)) Ui.rrect(g, ox + c * cs + 1, oy + r * cs + 1, cs - 2, cs - 2, 0xFF2A2AD8);
                else if (dot[c][r]) g.fill(ox + c * cs + cs / 2 - 1, oy + r * cs + cs / 2 - 1, ox + c * cs + cs / 2 + 1, oy + r * cs + cs / 2 + 1, 0xFFFFE0A0);
            }
        for (int i = 0; i < n; i++) {
            if (i == winner || eaten[i]) continue;
            float gxx = lerp(gx[i], gtx[i], gp[i]), gyy = lerp(gy[i], gty[i], gp[i]);
            int av = (int) (cs * 0.8f);
            int px = ox + (int) ((gxx + 0.5f) * cs) - av / 2, py = oy + (int) ((gyy + 0.5f) * cs) - av / 2;
            Ui.outline(g, px - 1, py - 1, av + 2, av + 2, 0xFF5080FF);
            Avatar.draw(g, names.get(i), px, py, av);
        }
        for (int i : eatenPending) fx.add(ox + (pxc + 0.5f) * cs, oy + (pyc + 0.5f) * cs, 16, 0xFFFFE040, 90);
        eatenPending.clear();
        int pr = (int) (cs * 0.48f);
        int pcX = ox + (int) ((pxc + 0.5f) * cs), pcY = oy + (int) ((pyc + 0.5f) * cs);
        disk(g, pcX, pcY, pr, 0xFFFFE020);
        float mouth = Math.abs((float) Math.sin(t * 14)) * pr;
        for (int k = 0; k < (int) mouth; k++) g.fill(dirX > 0 ? pcX : pcX - pr, pcY - k / 2, dirX > 0 ? pcX + pr : pcX, pcY + k / 2 + 1, 0xFF05052A);
        Avatar.draw(g, names.get(winner), pcX - 4, pcY - pr - 8, 8);
        if (endAt >= 0) celebrate(pcX, pcY, x, y, w);
        fx.draw(g);
    }
}
