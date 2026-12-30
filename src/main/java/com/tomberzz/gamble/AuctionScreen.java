package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Auction menu: pick an item (with icons), set count / time / min bid, start or stop. */
public class AuctionScreen extends Screen {
    private interface Click { void run(); }

    private record Hit(int x, int y, int w, int h, Click c) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int PW = 470, PH = 292, ROWS = 8, ROW_H = 20;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private final Map<String, Float> togg = new HashMap<>();
    private final Map<String, Long> pressed = new HashMap<>();
    private final ThemeBg bg = new ThemeBg();
    private long openedAt = System.nanoTime(), lastFrame = System.nanoTime();
    private EditBox search, countBox, secondsBox, minBidBox, snipeBox;
    private List<String> filtered = new ArrayList<>();
    private String selected = Cfg.I.auctionItem;
    private int scroll;

    public AuctionScreen(Screen parent) {
        super(Component.literal("Auction"));
        this.parent = parent;
    }

    private int px() { return (width - PW) / 2; }
    private int py() { return (height - PH) / 2; }

    @Override
    protected void init() {
        Cfg c = Cfg.I;
        int x = px(), y = py();
        search = box(x + 16, y + 56, 204, "Search items...", "");
        search.setResponder(s -> { filtered = Items.search(s); scroll = 0; });
        filtered = Items.search("");
        int rx = x + 246;
        countBox = box(rx, y + 160, 96, "", Integer.toString(Math.round(c.auctionCount)));
        secondsBox = box(rx + 106, y + 160, 96, "", Integer.toString(Math.round(c.auctionSeconds)));
        minBidBox = box(rx, y + 196, 96, "", Money.format(c.auctionMinBid));
        snipeBox = box(rx + 106, y + 196, 96, "", Integer.toString(Math.round(c.antiSnipeSeconds)));
    }

    private EditBox box(int x, int y, int w, String hint, String val) {
        EditBox b = new EditBox(font, x, y, w, 16, Component.literal(hint));
        b.setValue(val);
        addRenderableWidget(b);
        return b;
    }

    private void apply() {
        Cfg c = Cfg.I;
        try { c.auctionCount = Math.max(1, Integer.parseInt(countBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.auctionSeconds = Math.max(5, Integer.parseInt(secondsBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.antiSnipeSeconds = Math.max(1, Integer.parseInt(snipeBox.getValue().trim())); } catch (Exception ignored) { }
        long mb = Money.parseLoose(minBidBox.getValue());
        if (mb >= 0) c.auctionMinBid = mb;
        c.auctionItem = selected;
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
        if (event.button() == 0) {
            for (Hit h : new ArrayList<>(hits)) if (h.in(event.x(), event.y())) { h.c.run(); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, filtered.size() - ROWS);
        scroll = (int) Ui.clamp(scroll - (float) Math.signum(sy) * 2, 0, max);
        return true;
    }

    private float open() { return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f); }
    private int accent() { return ThemeBg.accent(); }

    private static int bright(int c) {
        float b = Cfg.I.uiBrightness;
        return b >= 0 ? Ui.mix(c, 0xFFFFFFFF, b) : Ui.mix(c, 0xFF000000, -b);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float o = open();
        bg.draw(g, width, height, px(), py() + (int) ((1 - o) * 20), PW, PH, 36, o);
    }

    private float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 9f, 0, 1);
        hov.put(id, v);
        return v;
    }

    private void button(GuiGraphicsExtractor g, String id, int x, int y, int w, int h, String label, int color,
                        int mx, int my, float dt, float o, Click click) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        Long pt = pressed.get(id);
        float pr = pt == null ? 0f : Ui.clamp(1f - (System.nanoTime() - pt) / 1.4e8f, 0, 1);
        Ui.button(g, font, x, y, w, h, label, Ui.theme(color), hv, pr, o);
        hits.add(new Hit(x, y, w, h, () -> { pressed.put(id, System.nanoTime()); click.run(); }));
    }

    private static void disk(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy += 2) {
            int w = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - w, cy + dy, cx + w, cy + dy + 2, color);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        hits.clear();
        super.extractRenderState(g, mx, my, delta);

        Font f = font;
        Cfg c = Cfg.I;
        float o = open();
        int x = px(), y = py() + (int) ((1 - o) * 20);
        int ac = accent();
        float t = now / 1e9f;

        Ui.scaled(g, x + 16, y + 9, 1.7f, () -> g.text(f, "Auction", 0, 0, Ui.alpha(ac, o), true));
        button(g, "back", x + PW - 72, y + 7, 62, 20, "Back", 0xFF8A4A4A, mx, my, dt, o, this::onClose);

        // ---- item list with icons
        g.text(f, "Items  (" + filtered.size() + ")", x + 16, y + 42, Ui.alpha(0xFFB4B4C4, o), false);
        int ly = y + 78;
        for (int i = 0; i < ROWS; i++) {
            int idx = scroll + i;
            if (idx >= filtered.size()) break;
            String name = filtered.get(idx);
            int ry = ly + i * ROW_H;
            boolean sel = name.equals(selected);
            float hv = hover("item" + i, mx, my, x + 16, ry, 204, ROW_H - 2, dt);
            if (sel) Ui.rrect(g, x + 16, ry, 204, ROW_H - 2, Ui.alpha(ac, 0.8f * o));
            else Ui.rrect(g, x + 16, ry, 204, ROW_H - 2, Ui.alpha(Ui.mix(0xFF20202C, 0xFF3C3C50, hv), 0.8f * o));
            if (!ItemIcon.draw(g, name, x + 19, ry + 1)) g.fill(x + 19, ry + 3, x + 31, ry + 15, Ui.alpha(0xFF555566, o));
            g.text(f, name, x + 40, ry + 5, sel ? 0xFF14141F : Ui.alpha(0xFFE6E6F2, o), false);
            hits.add(new Hit(x + 16, ry, 204, ROW_H - 2, () -> selected = name));
        }
        if (filtered.size() > ROWS) {
            int trackH = ROWS * ROW_H - 2;
            int barH = Math.max(14, trackH * ROWS / filtered.size());
            int barY = ly + (int) ((trackH - barH) * (scroll / (float) (filtered.size() - ROWS)));
            g.fill(x + 224, ly, x + 227, ly + trackH, Ui.alpha(0xFF22222F, o));
            g.fill(x + 224, barY, x + 227, barY + barH, Ui.alpha(ac, o));
        }

        // ---- preview card with a floating item
        int rx = x + 246;
        int cardY = y + 44;
        Ui.rrect(g, rx, cardY, 206, 98, Ui.alpha(0xFF14141C, 0.75f * o));
        Ui.outline(g, rx, cardY, 206, 98, Ui.alpha(ac, 0.5f * o));
        int icx = rx + 52, icy = cardY + 48 + (int) (Math.sin(t * 2.4) * 3);
        for (int k = 0; k < 4; k++) disk(g, icx, icy, 22 + k * 6, Ui.alpha(ac, o * (0.10f - k * 0.02f)));
        Ui.scaled(g, icx, icy, 3.5f, () -> {
            g.pose().rotate((float) Math.sin(t * 1.4) * 0.07f);
            if (!ItemIcon.draw(g, selected, -8, -8)) g.fill(-8, -8, 8, 8, Ui.alpha(0xFF555566, o));
        });
        for (int i = 0; i < 6; i++) {
            double ang = t * 1.1 + i * 1.047;
            int sx = (int) (icx + Math.cos(ang) * 34), sy = (int) (icy + Math.sin(ang) * 28);
            int col = Ui.alpha(0xFFFFF2B0, (0.4f + 0.6f * (float) Math.sin(t * 5 + i)) * o);
            g.fill(sx - 1, sy, sx + 2, sy + 1, col);
            g.fill(sx, sy - 1, sx + 1, sy + 2, col);
        }
        String nm = selected;
        while (f.width(nm) * 1.2f > 118 && nm.length() > 3) nm = nm.substring(0, nm.length() - 2);
        final String shown = nm;
        Ui.scaled(g, rx + 94, cardY + 28, 1.2f, () -> g.text(f, shown, 0, 0, Ui.alpha(0xFFFFFFFF, o), true));
        g.text(f, "x" + Math.round(c.auctionCount) + "  for  $" + Money.format(c.auctionMinBid) + "+", rx + 94, cardY + 46, Ui.alpha(0xFFFFD700, o), false);
        g.text(f, Math.round(c.auctionSeconds) + "s auction", rx + 94, cardY + 58, Ui.alpha(0xFFB4B4C4, o), false);
        g.text(f, "Bids float in front of you", rx + 94, cardY + 76, Ui.alpha(0xFF8C8CA0, o), false);

        // ---- inputs
        g.text(f, "Item count", rx, y + 149, Ui.alpha(0xFFB4B4C4, o), false);
        g.text(f, "Duration (s)", rx + 106, y + 149, Ui.alpha(0xFFB4B4C4, o), false);
        g.text(f, "Min bid (1.5M, 2B)", rx, y + 185, Ui.alpha(0xFFB4B4C4, o), false);
        g.text(f, "Anti-snipe (s)", rx + 106, y + 185, Ui.alpha(0xFFB4B4C4, o), false);
        toggle(g, "addup", rx, y + 220, "Add up bids", c.addUpBids, mx, my, dt, o, () -> { c.addUpBids = !c.addUpBids; Cfg.save(); });
        toggle(g, "anti", rx + 106, y + 220, "Anti-snipe", c.antiSnipe, mx, my, dt, o, () -> { c.antiSnipe = !c.antiSnipe; Cfg.save(); });

        int by = y + PH - 34;
        button(g, "start", rx, by, 98, 22, "START", 0xFF2E9E5B, mx, my, dt, o, () -> {
            apply();
            Settings.startAuction();
            onClose();
        });
        button(g, "stop", rx + 108, by, 94, 22, "STOP", 0xFFB5413A, mx, my, dt, o, () -> { AuctionState.stop(); Fx.toast("Auction stopped"); });
    }

    private void toggle(GuiGraphicsExtractor g, String id, int x, int y, String label, boolean on, int mx, int my,
                        float dt, float o, Click flip) {
        float hv = hover(id, mx, my, x, y, 100, 14, dt);
        float tv = togg.getOrDefault(id, on ? 1f : 0f);
        tv += ((on ? 1f : 0f) - tv) * Math.min(1f, dt * 16f);
        togg.put(id, tv);
        Ui.rrect(g, x, y, 28, 14, Ui.alpha(Ui.mix(0xFF101014, Cfg.I.positive, tv * 0.9f), o));
        Ui.rrect(g, x + 1 + Math.round(14 * tv), y + 1, 12, 12, Ui.alpha(0xFFFFFFFF, o));
        g.text(font, label, x + 34, y + 3, Ui.alpha(Ui.mix(0xFFCCCCDD, 0xFFFFFFFF, hv), o), false);
        hits.add(new Hit(x, y, 34 + font.width(label), 14, flip));
    }
}
