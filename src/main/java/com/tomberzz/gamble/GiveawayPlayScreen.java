package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Runs the chosen minigame for each winner and shows the result. */
public class GiveawayPlayScreen extends Screen {
    private static final int HEAD = 36;

    private final Screen parent;
    private final List<String> pool;
    private final GameDef def;
    private final int wanted;
    private final boolean test;
    private final List<String> won = new ArrayList<>();
    private final UiKit ui = new UiKit();
    private final ThemeBg bg = new ThemeBg();
    private final Burst fx = new Burst();
    private final long openedAt = System.nanoTime();
    private long lastFrame = System.nanoTime(), resultAt;
    private Minigame game;
    private int round;
    private boolean result, allDone;
    private String winnerIgn = "";

    public GiveawayPlayScreen(Screen parent, List<String> pool, GameDef def, int wanted, boolean test) {
        super(Component.literal(def.name()));
        this.parent = parent;
        this.pool = new ArrayList<>(pool);
        this.def = def;
        this.wanted = Math.max(1, wanted);
        this.test = test;
        startRound();
    }

    private static int capFor(String arch) {
        return switch (arch) {
            case "RACE", "CLIMB", "METER", "CHESTS" -> 12;
            case "WHEEL", "ARENA", "STORM" -> 24;
            case "POTATO", "PLINKO" -> 14;
            default -> 16;
        };
    }

    private void startRound() {
        if (pool.isEmpty() || round >= wanted) { allDone = true; game = null; return; }
        round++;
        String w = pool.get(Giveaway.RNG.nextInt(pool.size()));
        winnerIgn = w;
        int shown = Math.min(Games.cap(def), Math.max(2, Math.round(Cfg.I.gwShown)));
        List<String> others = new ArrayList<>(pool);
        others.remove(w);
        Collections.shuffle(others, Giveaway.RNG);
        List<String> names = new ArrayList<>();
        names.add(w);
        for (int i = 0; i < Math.min(shown - 1, others.size()); i++) names.add(others.get(i));
        Collections.shuffle(names, Giveaway.RNG);
        game = Games.create(def, names, names.indexOf(w), new Random(Giveaway.RNG.nextLong()));
        result = false;
        Face.remember(w);
    }

    private int pw() { return Math.min(width - 12, 660); }
    private int ph() { return Math.min(height - 12, 380); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }
    private float open() { return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f); }

    private void skip() {
        if (game == null || result) return;
        Minigame.muted = true;
        for (int i = 0; i < 2500 && !game.isDone(); i++) game.update(0.05f);
        Minigame.muted = false;
    }

    private void next() { startRound(); }

    private void redraw() {
        if (won.isEmpty() || pool.isEmpty()) return;
        won.remove(won.size() - 1);
        round--;
        startRound();
    }

    @Override
    public void onClose() {
        Giveaway.finished(won, test);
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && ui.click(event.x(), event.y())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float o = open();
        bg.draw(g, width, height, px(), py() + (int) ((1 - o) * 18), pw(), ph(), HEAD, o);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        ui.clear();
        super.extractRenderState(g, mx, my, delta);

        Font f = font;
        float o = open();
        int x = px(), y = py() + (int) ((1 - o) * 18), w = pw(), h = ph();
        int ac = ThemeBg.accent();

        if (game != null) {
            game.update(dt * Cfg.I.gwAnimSpeed);
            if (!result && game.isDone()) {
                result = true;
                resultAt = System.currentTimeMillis();
                won.add(winnerIgn);
                pool.remove(winnerIgn);
                if (Cfg.I.gwSounds) Sounds.play("ui.toast.challenge_complete", 1f, 1f);
            }
        }
        fx.update(dt);

        Ui.scaled(g, x + 14, y + 9, 1.5f, () -> g.text(f, def.name(), 0, 0, Ui.alpha(ac, o), true));
        String right = test ? "TEST" : "Round " + Math.min(round, wanted) + "/" + wanted;
        g.text(f, right + "   Prize: " + Cfg.I.gwPrize, x + w - 14 - f.width(right + "   Prize: " + Cfg.I.gwPrize), y + 14, Ui.alpha(0xFFB4B4C4, o), true);

        int sx = x + 14, sy = y + HEAD + 8, sw = w - 28, sh = h - HEAD - 8 - 76;
        if (game != null) {
            game.draw(g, f, sx, sy, sw, sh);
            Ui.fitText(g, f, game.caption(), sx, sy + sh + 8, sw, Ui.alpha(0xFFFFFFFF, o), true, true);
        } else {
            Ui.rrect(g, sx, sy, sw, sh, Ui.alpha(0xFF000000, 0.35f));
            Ui.scaled(g, x + w / 2f - f.width("GIVEAWAY COMPLETE") * 1.8f / 2f, sy + 14, 1.8f, () -> g.text(f, "GIVEAWAY COMPLETE", 0, 0, 0xFFFFD700, true));
            int rowH = Math.max(16, Math.min(30, (sh - 50) / Math.max(1, Math.min(won.size(), 6))));
            for (int i = 0; i < Math.min(won.size(), 6); i++) {
                int ry = sy + 44 + i * rowH;
                int av = Math.min(rowH - 2, 26);
                Avatar.draw(g, won.get(i), x + w / 2 - 100, ry, av);
                Ui.fitText(g, f, "#" + (i + 1) + "  " + won.get(i), x + w / 2 - 100 + av + 8, ry + (av - 8) / 2, 190, 0xFFFFFFFF, true, false);
            }
            if (won.size() > 6) g.text(f, "+" + (won.size() - 6) + " more", x + w / 2 - 100, sy + 44 + 6 * rowH, 0xFFB4B4C4, false);
            if (fx.busy() == false && (System.currentTimeMillis() / 1500) % 2 == 0) fx.confetti(sx, sy, sw, 20);
            Ui.fitText(g, f, "Congratulations!", sx, sy + sh + 8, sw, Ui.alpha(0xFFFFE066, o), true, true);
        }

        // winner banner over the stage
        if (result && game != null) {
            float a = Ui.easeOut((System.currentTimeMillis() - resultAt) / 500f);
            int bw = Math.min(sw - 40, 300), bh = 84;
            int bx = sx + (sw - bw) / 2, by = sy + sh - bh - 10;
            Ui.rrect(g, bx, by, bw, bh, Ui.alpha(0xFF000000, 0.78f * a));
            Ui.outline(g, bx, by, bw, bh, Ui.alpha(0xFFFFD700, a));
            Ui.glow(g, bx, by, bw, bh, 0xFFFFD700, 3, a * 0.8f);
            g.text(f, "WINNER " + won.size() + " OF " + wanted, bx + 58, by + 8, Ui.alpha(0xFFFFD700, a), true);
            if (a > 0.4f) Avatar.draw(g, winnerIgn, bx + 10, by + 10, 40);
            Ui.fitText(g, f, winnerIgn, bx + 58, by + 24, bw - 66, Ui.alpha(0xFFFFFFFF, a), true, false);
            Ui.fitText(g, f, "wins  " + Cfg.I.gwPrize, bx + 58, by + 40, bw - 66, Ui.alpha(0xFFFFE066, a), true, false);
            if (a > 0.99f && fx.busy() == false) fx.confetti(sx, sy, sw, 40);
        }
        fx.draw(g);

        // buttons
        int by2 = y + h - 32;
        if (!allDone && !result) {
            ui.button(g, f, "skip", x + 14, by2, 100, 22, "SKIP", 0xFFD98B1F, mx, my, dt, o, this::skip);
        } else if (!allDone) {
            boolean more = round < wanted && !pool.isEmpty();
            ui.button(g, f, "next", x + 14, by2, 150, 22, more ? "NEXT WINNER" : "FINISH", 0xFF2E9E5B, mx, my, dt, o, more ? this::next : () -> { allDone = true; game = null; });
            if (!pool.isEmpty()) ui.button(g, f, "redo", x + 172, by2, 130, 22, "REDRAW (skip)", 0xFF6441A5, mx, my, dt, o, this::redraw);
        }
        ui.button(g, f, "close", x + w - 14 - 90, by2, 90, 22, "CLOSE", 0xFF8A3A3A, mx, my, dt, o, this::onClose);
    }
}
