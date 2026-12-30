package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Hangman where the secret word is the winner's name. Letters are guessed until the name is spelled out. */
final class HangmanGame extends Minigame {
    private static final float START = 1.4f, EVERY = 0.6f;

    private final String word;
    private final List<Character> guesses = new ArrayList<>();
    private final List<Boolean> right = new ArrayList<>();

    HangmanGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        word = names.get(winner).toUpperCase(Locale.ROOT);
        List<Character> good = new ArrayList<>();
        for (char c : word.toCharArray()) if (c >= 'A' && c <= 'Z' && !good.contains(c)) good.add(c);
        Collections.shuffle(good, rng);
        List<Character> bad = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) if (word.indexOf(c) < 0) bad.add(c);
        Collections.shuffle(bad, rng);
        int wrong = Math.min(5, 3 + rng.nextInt(3));
        List<Character> seq = new ArrayList<>();
        List<Boolean> flags = new ArrayList<>();
        int gi = 0, bi = 0;
        while (gi < good.size() || bi < wrong) {
            boolean takeGood = gi < good.size() && (bi >= wrong || rng.nextInt(100) < 65);
            if (takeGood) { seq.add(good.get(gi++)); flags.add(true); }
            else { seq.add(bad.get(bi++)); flags.add(false); }
        }
        if (!good.isEmpty() && !flags.get(flags.size() - 1)) { // make sure the last guess completes the word
            int lastGood = flags.lastIndexOf(true);
            Collections.swap(seq, lastGood, seq.size() - 1);
            Collections.swap(flags, lastGood, flags.size() - 1);
        }
        guesses.addAll(seq);
        right.addAll(flags);
        caption = "Guess the letters...";
    }

    private int shown() { return t < START ? 0 : (int) Math.min(guesses.size(), (t - START) / EVERY + 1); }

    @Override
    protected void step(float dt) {
        if (shown() >= guesses.size() && t > START + guesses.size() * EVERY + 0.3f) { caption = "The word is " + names.get(winner) + "!"; ending(3.2f); }
        else caption = "Guess the letters...";
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int s = shown();
        int wrong = 0;
        for (int k = 0; k < s; k++) if (!right.get(k)) wrong++;
        // gallows
        int gx = x + 24, gy = y + h - 26;
        box(g, gx - 8, gy, gx + 40, gy + 4, 0xFF8A5A2A);
        box(g, gx, gy - 90, gx + 4, gy, 0xFF8A5A2A);
        box(g, gx, gy - 90, gx + 44, gy - 86, 0xFF8A5A2A);
        box(g, gx + 40, gy - 86, gx + 42, gy - 74, 0xFFDDDDDD);
        if (wrong >= 1) disk(g, gx + 41, gy - 68, 6, 0xFFE8B070);
        if (wrong >= 2) box(g, gx + 40, gy - 62, gx + 42, gy - 40, 0xFFE8B070);
        if (wrong >= 3) line(g, gx + 41, gy - 58, gx + 30, gy - 48, 0xFFE8B070, 2);
        if (wrong >= 4) line(g, gx + 41, gy - 58, gx + 52, gy - 48, 0xFFE8B070, 2);
        if (wrong >= 5) line(g, gx + 41, gy - 40, gx + 32, gy - 26, 0xFFE8B070, 2);
        // the word
        int lw = Math.max(10, Math.min(18, (w - 150) / Math.max(1, word.length()) - 3));
        int wx = x + (w - word.length() * (lw + 3)) / 2 + 30, wy = y + 40;
        boolean complete = true;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            boolean shownLetter = !(c >= 'A' && c <= 'Z');
            for (int k = 0; k < s && !shownLetter; k++) if (guesses.get(k) == c) shownLetter = true;
            if (!shownLetter) complete = false;
            int px = wx + i * (lw + 3);
            g.fill(px, wy + lw + 4, px + lw, wy + lw + 6, 0xFFFFFFFF);
            if (shownLetter) g.text(f, String.valueOf(c), px + (lw - f.width(String.valueOf(c))) / 2, wy + (lw - 8) / 2 + 2, endAt >= 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
        }
        // alphabet
        int ax = x + 70, ay = y + h - 62, cell = Math.max(10, Math.min(15, (w - 110) / 13));
        for (int k = 0; k < 26; k++) {
            char c = (char) ('A' + k);
            int px = ax + (k % 13) * cell, py = ay + (k / 13) * (cell + 2);
            int col = 0xFF3A3A4A;
            for (int q = 0; q < s; q++) if (guesses.get(q) == c) col = right.get(q) ? 0xFF2E9E5B : 0xFFB5413A;
            box(g, px, py, px + cell - 1, py + cell, col);
            g.text(f, String.valueOf(c), px + (cell - 6) / 2, py + (cell - 8) / 2 + 1, 0xFFFFFFFF, false);
        }
        if (s > 0 && s <= guesses.size() && !complete) {
            char c = guesses.get(s - 1);
            boolean ok = right.get(s - 1);
            center(g, f, ok ? "Yes! " + c : "No... " + c, x + w / 2 + 30, y + 14, ok ? 0xFF60FF90 : 0xFFFF7060, 1.3f);
        }
        if (complete && endAt >= 0) {
            Avatar.draw(g, names.get(winner), x + w / 2 + 30 - 16, y + 8, 32);
        }
        crowd(g, f, x + 60, y + h - 20, w - 70, -1, winner);
        if (endAt >= 0) celebrate(x + w / 2f, y + 40, x, y, w);
        fx.draw(g);
    }
}
