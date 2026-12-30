package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Giveaway control room: Twitch connection, join command, game picker, live entries, start / test. */
public class GiveawayScreen extends Screen {
    public static GiveawayScreen last;
    private static final int HEAD = 36;

    private final Screen parent;
    private final UiKit ui = new UiKit();
    private final ThemeBg bg = new ThemeBg();
    private final long openedAt = System.nanoTime();
    private long lastFrame = System.nanoTime();
    private EditBox channelBox, wordBox, prizeBox, secondsBox, winnersBox, searchBox, addBox;
    private List<GameDef> filtered = new ArrayList<>(Games.ALL);
    private int gScroll, eScroll, leftScroll, leftContentH;
    private String selectedId = Cfg.I.gwGame;
    private String addMsg = "";
    private int x1, c1, x2, c2, x3, c3;

    public GiveawayScreen(Screen parent) {
        super(Component.literal("Giveaway"));
        this.parent = parent;
        last = this;
    }

    private int pw() { return Math.min(width - 12, 620); }
    private int ph() { return Math.min(height - 12, 350); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }
    private int gRows() { return Math.max(3, (ph() - 156) / 20); }
    private int eRows() { return Math.max(3, (ph() - 140) / 16); }
    private float open() { return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f); }

    private void calc() {
        int m = 14, gap = 10;
        int avail = pw() - 2 * m - 2 * gap;
        c1 = (int) (avail * 0.30f);
        c2 = (int) (avail * 0.36f);
        c3 = avail - c1 - c2;
        x1 = px() + m;
        x2 = x1 + c1 + gap;
        x3 = x2 + c2 + gap;
    }

    private EditBox box(int x, int y, int w, String val, int max) {
        EditBox b = new EditBox(font, x, y, w, 16, Component.literal(""));
        b.setMaxLength(max);
        b.setValue(val);
        addRenderableWidget(b);
        return b;
    }

    @Override
    protected void init() {
        calc();
        Cfg c = Cfg.I;
        channelBox = box(x1, -1000, c1, c.gwChannel, 40);
        wordBox = box(x1 + 12, -1000, c1 - 12, c.gwWord, 20);
        prizeBox = box(x1, -1000, c1, c.gwPrize, 60);
        secondsBox = box(x1, -1000, c1 / 2 - 4, Integer.toString(Math.round(c.gwSeconds)), 5);
        winnersBox = box(x1 + c1 / 2 + 4, -1000, c1 / 2 - 4, Integer.toString(Math.round(c.gwWinners)), 3);
        searchBox = box(x2, py() + 58, c2, "", 30);
        searchBox.setResponder(s -> {
            String q = s.trim().toLowerCase(Locale.ROOT);
            filtered = new ArrayList<>();
            for (GameDef d : Games.ALL)
                if (q.isEmpty() || d.name().toLowerCase(Locale.ROOT).contains(q) || d.arch().toLowerCase(Locale.ROOT).contains(q)) filtered.add(d);
            gScroll = 0;
        });
        addBox = box(x3, py() + ph() - 76, c3 - 48, "", 16);
    }

    private void apply() {
        Cfg c = Cfg.I;
        c.gwChannel = channelBox.getValue().trim();
        String w = wordBox.getValue().replaceAll("[^A-Za-z0-9_]", "").toLowerCase(Locale.ROOT);
        c.gwWord = w.isEmpty() ? "enter" : w;
        String p = prizeBox.getValue().trim();
        c.gwPrize = p.isEmpty() ? "Prize" : p;
        try { c.gwSeconds = Math.max(0, Math.min(7200, Integer.parseInt(secondsBox.getValue().trim()))); } catch (Exception ignored) { }
        try { c.gwWinners = Math.max(1, Math.min(50, Integer.parseInt(winnersBox.getValue().trim()))); } catch (Exception ignored) { }
        c.gwGame = selectedId;
        Cfg.save();
    }

    @Override
    public void onClose() {
        apply();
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
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int dir = -(int) Math.signum(sy);
        if (mx >= x3) eScroll = (int) Ui.clamp(eScroll + dir * 2, 0, Math.max(0, Giveaway.entries.size() - eRows()));
        else if (mx >= x2) gScroll = (int) Ui.clamp(gScroll + dir * 2, 0, Math.max(0, filtered.size() - gRows()));
        else leftScroll = (int) Ui.clamp(leftScroll + dir * 14, 0, Math.max(0, leftContentH - (ph() - 44 - 40)));
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float o = open();
        bg.draw(g, width, height, px(), py() + (int) ((1 - o) * 18), pw(), ph(), HEAD, o);
    }

    private static boolean vis(int y, int h, int top, int bot) { return y >= top && y + h <= bot; }

    private void place(EditBox b, int x, int y, int w, int top, int bot) {
        b.setX(x);
        b.setWidth(w);
        b.setY(vis(y, 16, top, bot) ? y : -1000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        ui.clear();
        super.extractRenderState(g, mx, my, delta);

        Font f = font;
        Cfg c = Cfg.I;
        float o = open();
        int x = px(), y = py() + (int) ((1 - o) * 18);
        int ac = ThemeBg.accent();
        int cy = y;
        int white = Ui.alpha(0xFFFFFFFF, o);
        int dim = Ui.alpha(0xFFB4B4C4, o);

        Ui.scaled(g, x + 14, y + 9, 1.7f, () -> g.text(f, "Giveaway", 0, 0, Ui.alpha(ac, o), true));
        String chip;
        int chipCol;
        switch (Giveaway.state) {
            case OPEN -> { int s = Giveaway.secondsLeft(); chip = "ENTRIES OPEN" + (s >= 0 ? "  " + (s / 60) + ":" + String.format("%02d", s % 60) : ""); chipCol = 0xFF4ADE80; }
            case PLAYING -> { chip = "PLAYING"; chipCol = 0xFFFFC400; }
            case DONE -> { chip = "FINISHED"; chipCol = 0xFF60A5FA; }
            default -> { chip = "READY"; chipCol = 0xFFB4B4C4; }
        }
        g.text(f, chip, x + pw() - 14 - f.width(chip), y + 14, Ui.alpha(chipCol, o), true);

        // ---------------- left column (scrolls when the window is small)
        int vTop = cy + 44, vBot = cy + ph() - 40;
        leftScroll = (int) Ui.clamp(leftScroll, 0, Math.max(0, leftContentH - (vBot - vTop)));
        boolean scrollable = leftContentH > vBot - vTop;
        int w1 = c1 - (scrollable ? 7 : 0);
        int yy = vTop - leftScroll;
        final int start = yy;

        int lh = Ui.textHeight(f, "TWITCH CHANNEL", w1) + 2;
        if (vis(yy, lh, vTop, vBot)) Ui.textBlock(g, f, "TWITCH CHANNEL", x1, yy, w1, lh, dim, false, false, false);
        yy += lh;
        place(channelBox, x1, yy, w1, vTop, vBot);
        yy += 19;
        TwitchChat.State ts = TwitchChat.state();
        boolean connected = ts == TwitchChat.State.CONNECTED || ts == TwitchChat.State.CONNECTING;
        if (vis(yy, 18, vTop, vBot))
            ui.button(g, f, "conn", x1, yy, w1, 18, connected ? "DISCONNECT" : "CONNECT", connected ? 0xFFB5413A : 0xFF6441A5, mx, my, dt, o, () -> {
                apply();
                if (connected) TwitchChat.disconnect(); else TwitchChat.connect(Cfg.I.gwChannel);
            });
        yy += 21;
        String status = switch (ts) {
            case OFF -> "Not connected";
            case CONNECTING -> "Connecting...";
            case CONNECTED -> "Connected to #" + TwitchChat.channel();
            case FAILED -> "Could not connect - check the channel name";
        };
        int stCol = switch (ts) { case CONNECTED -> 0xFF4ADE80; case CONNECTING -> 0xFFFFC400; case FAILED -> 0xFFFF5D5D; default -> 0xFF8C8CA0; };
        int sh = Ui.textHeight(f, status, w1);
        if (vis(yy, sh, vTop, vBot)) Ui.textBlock(g, f, status, x1, yy, w1, sh, Ui.alpha(stCol, o), true, false, false);
        yy += sh + 8;

        String jc = "JOIN COMMAND";
        lh = Ui.textHeight(f, jc, w1) + 2;
        if (vis(yy, lh, vTop, vBot)) Ui.textBlock(g, f, jc, x1, yy, w1, lh, dim, false, false, false);
        yy += lh;
        if (vis(yy, 16, vTop, vBot)) g.text(f, "!", x1 + 3, yy + 4, Ui.alpha(0xFFFFE066, o), true);
        place(wordBox, x1 + 12, yy, w1 - 12, vTop, vBot);
        yy += 19;
        String how = "Viewers type  " + Giveaway.how();
        sh = Ui.textHeight(f, how, w1);
        if (vis(yy, sh, vTop, vBot)) Ui.textBlock(g, f, how, x1, yy, w1, sh, Ui.alpha(0xFFFFE066, o), true, false, false);
        yy += sh + 8;

        lh = Ui.textHeight(f, "PRIZE", w1) + 2;
        if (vis(yy, lh, vTop, vBot)) Ui.textBlock(g, f, "PRIZE", x1, yy, w1, lh, dim, false, false, false);
        yy += lh;
        place(prizeBox, x1, yy, w1, vTop, vBot);
        yy += 25;

        int half = w1 / 2 - 4;
        String t1 = "ENTRY TIME (seconds, 0 = manual)", t2 = "WINNERS";
        lh = Math.max(Ui.textHeight(f, t1, half), Ui.textHeight(f, t2, half)) + 2;
        if (vis(yy, lh, vTop, vBot)) {
            Ui.textBlock(g, f, t1, x1, yy, half, lh, dim, false, false, false);
            Ui.textBlock(g, f, t2, x1 + half + 8, yy, half, lh, dim, false, false, false);
        }
        yy += lh;
        place(secondsBox, x1, yy, half, vTop, vBot);
        place(winnersBox, x1 + half + 8, yy, half, vTop, vBot);
        yy += 25;

        if (vis(yy, 16, vTop, vBot)) toggle(g, f, "tv", x1, yy, "Test viewers (fake joins)", c.gwTestViewers, mx, my, dt, o, w1, () -> { c.gwTestViewers = !c.gwTestViewers; Cfg.save(); });
        yy += 18;
        if (vis(yy, 16, vTop, vBot)) toggle(g, f, "ac", x1, yy, "Allow IGN change", c.gwAllowChange, mx, my, dt, o, w1, () -> { c.gwAllowChange = !c.gwAllowChange; Cfg.save(); });
        yy += 18;
        leftContentH = yy - start;
        if (scrollable) {
            int th = vBot - vTop;
            int thumbH = Math.max(12, th * th / leftContentH);
            int thumbY = vTop + (int) ((th - thumbH) * (leftScroll / (float) Math.max(1, leftContentH - th)));
            g.fill(x1 + c1 - 3, vTop, x1 + c1, vBot, Ui.alpha(0xFF22222F, 0.8f * o));
            Ui.rrect(g, x1 + c1 - 3, thumbY, 3, thumbH, Ui.alpha(0xFFFFFFFF, 0.8f * o));
        }

        // ---------------- middle column: game list
        g.text(f, "GAME  (" + filtered.size() + ")", x2, cy + 46, dim, false);
        int rows = gRows();
        gScroll = (int) Ui.clamp(gScroll, 0, Math.max(0, filtered.size() - rows));
        for (int i = 0; i < rows; i++) {
            int idx = gScroll + i;
            if (idx >= filtered.size()) break;
            GameDef d = filtered.get(idx);
            int ry = cy + 80 + i * 20;
            boolean sel = d.id().equals(selectedId);
            float hv = ui.hover("g" + i, mx, my, x2, ry, c2 - 6, 18, dt);
            int base = sel ? Ui.alpha(Ui.mix(d.c1(), ac, 0.5f), 0.9f * o) : Ui.alpha(Ui.mix(0xFF22222E, d.c1(), 0.35f + 0.25f * hv), 0.85f * o);
            Ui.rrect(g, x2, ry, c2 - 6, 18, base);
            if (sel) Ui.outline(g, x2, ry, c2 - 6, 18, Ui.alpha(0xFFFFFFFF, 0.8f * o));
            if (!ItemIcon.draw(g, d.item(), x2 + 2, ry + 1)) g.fill(x2 + 3, ry + 4, x2 + 13, ry + 14, Ui.alpha(0xFF555566, o));
            Ui.textBlock(g, f, d.name(), x2 + 22, ry + 1, c2 - 22 - 54, 16, white, true, false, true);
            Ui.textBlock(g, f, d.arch(), x2 + c2 - 6 - 50, ry + 1, 46, 16, Ui.alpha(0xFFB4B4C4, 0.85f * o), false, true, true);
            ui.zone(x2, ry, c2 - 6, 18, () -> selectedId = d.id());
        }
        if (filtered.size() > rows) {
            int trackH = rows * 20 - 2;
            int barH = Math.max(12, trackH * rows / filtered.size());
            int barY = cy + 80 + (int) ((trackH - barH) * (gScroll / (float) (filtered.size() - rows)));
            g.fill(x2 + c2 - 4, cy + 80, x2 + c2 - 2, cy + 80 + trackH, Ui.alpha(0xFF22222F, o));
            g.fill(x2 + c2 - 4, barY, x2 + c2 - 2, barY + barH, Ui.alpha(ac, o));
        }
        GameDef sel = Games.byId(selectedId);
        int blY = cy + 80 + rows * 20 + 4;
        Ui.rrect(g, x2, blY, c2 - 6, 40, Ui.alpha(Ui.mix(0xFF14141C, sel.c1(), 0.3f), 0.85f * o));
        Ui.textBlock(g, f, sel.blurb(), x2 + 5, blY + 3, c2 - 16, 34, Ui.alpha(0xFFE6E6F2, o), false, false, true);

        // ---------------- right column: entries
        int n = Giveaway.entries.size();
        g.text(f, "ENTRIES  (" + n + ")", x3, cy + 46, dim, false);
        int er = eRows();
        eScroll = (int) Ui.clamp(eScroll, 0, Math.max(0, n - er));
        List<Map.Entry<String, Giveaway.Entry>> list = new ArrayList<>(Giveaway.entries.entrySet());
        for (int i = 0; i < er; i++) {
            int idx = eScroll + i;
            if (idx >= list.size()) break;
            Giveaway.Entry e = list.get(idx).getValue();
            int ry = cy + 60 + i * 16;
            Ui.rrect(g, x3, ry, c3, 15, Ui.alpha(0xFF000000, 0.3f * o));
            Avatar.draw(g, e.ign, x3 + 2, ry + 2, 11);
            Ui.textBlock(g, f, e.ign, x3 + 17, ry + 1, c3 - 17 - 16, 13, white, false, false, true);
            boolean over = mx >= x3 + c3 - 14 && mx < x3 + c3 && my >= ry && my < ry + 15;
            g.text(f, "x", x3 + c3 - 10, ry + 4, Ui.alpha(over ? 0xFFFF6060 : 0xFF8C8CA0, o), false);
            final String who = e.ign;
            ui.zone(x3 + c3 - 14, ry, 14, 15, () -> Giveaway.remove(who));
        }
        if (n == 0) g.text(f, "Nobody yet.", x3 + 4, cy + 66, Ui.alpha(0xFF8C8CA0, o), false);
        g.text(f, "ADD BY HAND", x3, cy + ph() - 90, dim, false);
        ui.button(g, f, "add", x3 + c3 - 44, cy + ph() - 78, 44, 18, "ADD", 0xFF2E9E5B, mx, my, dt, o, () -> {
            String r = Giveaway.addManual(addBox.getValue());
            addMsg = r == null ? "Added" : r;
            if (r == null) addBox.setValue("");
        });
        if (!addMsg.isEmpty()) g.text(f, addMsg, x3, cy + ph() - 56, Ui.alpha(addMsg.equals("Added") ? 0xFF4ADE80 : 0xFFFF6060, o), false);

        // ---------------- bottom buttons (widths follow the window) and the last event line
        int avail = pw() - 28, gapB = 6;
        int bwS = (int) (avail * 0.32f), bwT = (int) (avail * 0.22f), bwR = (int) (avail * 0.17f), bwB = (int) (avail * 0.17f);
        int by = cy + ph() - 32;
        boolean open = Giveaway.state == Giveaway.State.OPEN;
        ui.button(g, f, "start", x1, by, bwS, 22, open ? "CLOSE ENTRIES & DRAW" : "START ENTRIES", open ? 0xFFD98B1F : 0xFF2E9E5B, mx, my, dt, o, () -> {
            apply();
            if (open) Giveaway.drawNow(); else Giveaway.startEntries();
        });
        ui.button(g, f, "test", x1 + bwS + gapB, by, bwT, 22, "TEST GAME", 0xFF6441A5, mx, my, dt, o, () -> {
            apply();
            Giveaway.testGame(Games.byId(selectedId));
        });
        ui.button(g, f, "reset", x1 + bwS + bwT + gapB * 2, by, bwR, 22, "RESET", 0xFF8A3A3A, mx, my, dt, o, Giveaway::reset);
        ui.button(g, f, "back", px() + pw() - 14 - bwB, by, bwB, 22, "BACK", 0xFF4A4A5A, mx, my, dt, o, this::onClose);
        if (!Giveaway.log.isEmpty())
            Ui.textBlock(g, f, Giveaway.log.get(Giveaway.log.size() - 1), x1, by - 12, avail, 10, Ui.alpha(0xFF9494AA, o), false, false, false);
    }

    private void toggle(GuiGraphicsExtractor g, Font f, String id, int x, int y, String label, boolean on, int mx, int my,
                        float dt, float o, int w, UiKit.Click click) {
        float hv = ui.hover(id, mx, my, x, y, w, 14, dt);
        Ui.rrect(g, x, y, 28, 14, Ui.alpha(Ui.mix(0xFF101014, ThemeBg.accent(), on ? 0.7f : 0), o));
        Ui.rrect(g, on ? x + 15 : x + 1, y + 1, 12, 12, Ui.alpha(0xFFFFFFFF, o));
        Ui.textBlock(g, f, label, x + 34, y, w - 34, 14, Ui.alpha(Ui.mix(0xFFCCCCDD, 0xFFFFFFFF, hv), o), false, false, true);
        ui.zone(x, y, w, 14, click);
    }
}
