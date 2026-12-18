package bob.donutgamble;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The Donut Gamble menu: Auction, Donations, Look and Layout tabs. */
public final class MenuScreen extends Screen {
    private enum Tab { AUCTION, DONATIONS, LOOK, LAYOUT }

    private static Tab currentTab = Tab.AUCTION;
    private static int itemPage = 0;

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int WIN_W = 390, WIN_H = 214;
    private static final int[] PALETTE = {
        0xFF101418, 0xFF14181F, 0xFF000000, 0xFFFFFFFF, 0xFFFFB347, 0xFFFACC15,
        0xFF4ADE80, 0xFF2DD4BF, 0xFF60A5FA, 0xFFC084FC, 0xFFF87171, 0xFFFF3B3B
    };

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private EditBox searchBox, minBidBox, secondsBox, countBox, extendBox;
    private int x0, y0;

    // layout drag state
    private int dragTarget = -1;
    private double dragDX, dragDY;

    public MenuScreen(Screen parent) {
        super(Component.literal("Donut Gamble"));
        this.parent = parent;
    }

    // ---------------------------------------------------------------- setup

    @Override
    protected void init() {
        applyBoxes();
        searchBox = minBidBox = secondsBox = countBox = extendBox = null;
        x0 = (this.width - WIN_W) / 2;
        y0 = (this.height - WIN_H) / 2 + 8;
        Font f = Minecraft.getInstance().font;
        Cfg c = Cfg.get();
        if (currentTab == Tab.AUCTION) {
            searchBox = new EditBox(f, x0 + 10, y0 + 22, 170, 14, Component.literal("Search"));
            searchBox.setValue("");
            addRenderableWidget(searchBox);

            int rx = x0 + 262;
            minBidBox = box(f, rx, y0 + 40, 100, Money.fmt(c.auctionMinBid));
            secondsBox = box(f, rx, y0 + 58, 100, Integer.toString(c.auctionSeconds));
            countBox = box(f, rx, y0 + 76, 100, Integer.toString(c.auctionCount));
            extendBox = box(f, rx, y0 + 112, 100, Integer.toString(c.antiSnipeSeconds));
        }
    }

    private EditBox box(Font f, int x, int y, int w, String value) {
        EditBox b = new EditBox(f, x, y, w, 14, Component.literal(""));
        b.setValue(value);
        addRenderableWidget(b);
        return b;
    }

    /** Copies the typed numbers into the config. */
    private void applyBoxes() {
        Cfg c = Cfg.get();
        if (minBidBox != null) {
            long v = Money.parseLoose(minBidBox.getValue());
            if (v >= 0) c.auctionMinBid = v;
        }
        if (secondsBox != null) {
            try { c.auctionSeconds = Math.max(5, Integer.parseInt(secondsBox.getValue().trim())); } catch (Exception ignored) {}
        }
        if (countBox != null) {
            try { c.auctionCount = Math.max(1, Integer.parseInt(countBox.getValue().trim())); } catch (Exception ignored) {}
        }
        if (extendBox != null) {
            try { c.antiSnipeSeconds = Math.max(1, Integer.parseInt(extendBox.getValue().trim())); } catch (Exception ignored) {}
        }
    }

    @Override
    public void onClose() {
        applyBoxes();
        Cfg.save();
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    private void switchTab(Tab t) {
        applyBoxes();
        Cfg.save();
        currentTab = t;
        rebuildWidgets();
    }

    // ---------------------------------------------------------------- small draw helpers

    private void button(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, int mx, int my, boolean selected, Runnable action) {
        Font f = Minecraft.getInstance().font;
        boolean over = mx >= x && mx < x + w && my >= y && my < y + h;
        int bg = selected ? 0xFF3B4A63 : (over ? 0xFF2A3342 : 0xFF1E2531);
        g.fill(x, y, x + w, y + h, bg);
        if (selected) g.fill(x, y + h - 1, x + w, y + h, Cfg.get().panelAccent);
        g.text(f, label, x + (w - f.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
        hits.add(new Hit(x, y, w, h, action));
    }

    private void label(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(Minecraft.getInstance().font, s, x, y, color, false);
    }

    private void toggle(GuiGraphicsExtractor g, int x, int y, String name, boolean on, int mx, int my, Runnable flip) {
        button(g, x, y, 14, 14, on ? "x" : "", mx, my, on, flip);
        label(g, name, x + 20, y + 3, 0xFFDDDDDD);
    }

    private void stepper(GuiGraphicsExtractor g, int x, int y, String name, String value, int mx, int my, Runnable minus, Runnable plus) {
        label(g, name, x, y + 3, 0xFFDDDDDD);
        button(g, x + 130, y, 14, 14, "-", mx, my, false, minus);
        label(g, value, x + 150, y + 3, 0xFFFFFFFF);
        button(g, x + 190, y, 14, 14, "+", mx, my, false, plus);
    }

    private void colorRow(GuiGraphicsExtractor g, int x, int y, String name, IntSupplier get, IntConsumer set, int mx, int my) {
        label(g, name, x, y + 2, 0xFFDDDDDD);
        int sx = x + 90;
        for (int col : PALETTE) {
            boolean sel = get.getAsInt() == col;
            g.fill(sx - 1, y - 1, sx + 11, y + 11, sel ? 0xFFFFFFFF : 0xFF444B58);
            g.fill(sx, y, sx + 10, y + 10, col);
            final int chosen = col;
            hits.add(new Hit(sx, y, 10, 10, () -> { set.accept(chosen); Cfg.save(); }));
            sx += 14;
        }
    }

    // ---------------------------------------------------------------- render

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        hits.clear();
        Cfg c = Cfg.get();
        Font f = Minecraft.getInstance().font;

        // tab bar
        int tabY = currentTab == Tab.LAYOUT ? 6 : y0 - 22;
        int tabX = (this.width - 4 * 88 + 4) / 2;
        Tab[] tabs = Tab.values();
        String[] names = { "Auction", "Donations", "Look", "Layout" };
        if (currentTab == Tab.LAYOUT) g.fill(0, 0, this.width, this.height, 0x66000000);
        for (int i = 0; i < tabs.length; i++) {
            final Tab t = tabs[i];
            button(g, tabX + i * 88, tabY, 84, 16, names[i], mx, my, t == currentTab, () -> switchTab(t));
        }

        if (currentTab != Tab.LAYOUT) {
            g.fill(x0, y0, x0 + WIN_W, y0 + WIN_H, 0xF0141A24);
            g.fill(x0, y0, x0 + WIN_W, y0 + 1, c.panelAccent);
        }

        switch (currentTab) {
            case AUCTION -> drawAuction(g, mx, my);
            case DONATIONS -> drawDonations(g, mx, my);
            case LOOK -> drawLook(g, mx, my);
            case LAYOUT -> drawLayout(g, mx, my);
        }
        super.extractRenderState(g, mx, my, delta);
    }

    // ---- auction tab

    private void drawAuction(GuiGraphicsExtractor g, int mx, int my) {
        Cfg c = Cfg.get();
        label(g, "Item (search all items)", x0 + 10, y0 + 8, c.panelAccent);
        String q = searchBox != null ? searchBox.getValue() : "";
        List<String> results = Items.search(q);
        int perPage = 8;
        int pages = Math.max(1, (results.size() + perPage - 1) / perPage);
        if (itemPage >= pages) itemPage = pages - 1;
        if (itemPage < 0) itemPage = 0;
        int ry = y0 + 40;
        for (int i = 0; i < perPage; i++) {
            int idx = itemPage * perPage + i;
            if (idx >= results.size()) break;
            final String name = results.get(idx);
            button(g, x0 + 10, ry, 170, 14, name, mx, my, name.equals(c.auctionItem), () -> { c.auctionItem = name; Cfg.save(); });
            ry += 15;
        }
        button(g, x0 + 10, y0 + 164, 40, 14, "Prev", mx, my, false, () -> itemPage = Math.max(0, itemPage - 1));
        button(g, x0 + 140, y0 + 164, 40, 14, "Next", mx, my, false, () -> itemPage = Math.min(pages - 1, itemPage + 1));
        label(g, (itemPage + 1) + "/" + pages + "  (" + results.size() + ")", x0 + 62, y0 + 167, 0xFFAAAAAA);
        label(g, "Selected: " + c.auctionItem, x0 + 10, y0 + 186, 0xFFFFFFFF);

        int lx = x0 + 195;
        label(g, "Settings", lx, y0 + 8, c.panelAccent);
        label(g, "Min bid", lx, y0 + 43, 0xFFDDDDDD);
        label(g, "Time (sec)", lx, y0 + 61, 0xFFDDDDDD);
        label(g, "Count", lx, y0 + 79, 0xFFDDDDDD);
        toggle(g, lx, y0 + 94, "Add up bids", c.addUpBids, mx, my, () -> { c.addUpBids = !c.addUpBids; Cfg.save(); });
        label(g, "Extend (sec)", lx, y0 + 115, 0xFFDDDDDD);
        toggle(g, lx, y0 + 130, "Anti-snipe", c.antiSnipe, mx, my, () -> { c.antiSnipe = !c.antiSnipe; Cfg.save(); });

        button(g, lx, y0 + 152, 80, 16, "Start", mx, my, false, this::startAuction);
        button(g, lx + 86, y0 + 152, 80, 16, "Stop", mx, my, false, AuctionState::stop);
        String status = AuctionState.active
            ? "Running: " + (int) Math.ceil(AuctionState.secondsLeft()) + "s left"
            : "No auction running";
        label(g, status, lx, y0 + 176, AuctionState.active ? c.positive : 0xFFAAAAAA);
        if (AuctionState.leader != null && AuctionState.active) {
            label(g, "Leader: " + AuctionState.leader + " $" + Money.fmt(AuctionState.leaderAmount), lx, y0 + 188, 0xFFFFFFFF);
        }
    }

    private void startAuction() {
        applyBoxes();
        Cfg c = Cfg.get();
        Cfg.save();
        AuctionState.start(c.auctionItem, c.auctionCount, c.auctionMinBid, c.auctionSeconds,
            c.addUpBids, c.antiSnipe, c.antiSnipeSeconds);
        Fx.toast("Auction started: " + c.auctionItem);
    }

    // ---- donations tab

    private void drawDonations(GuiGraphicsExtractor g, int mx, int my) {
        Cfg c = Cfg.get();
        label(g, "Donations: payments received while no auction is running", x0 + 12, y0 + 12, c.panelAccent);
        label(g, "Below $50m: a toast only", x0 + 12, y0 + 30, 0xFFDDDDDD);
        String[] tiers = { "$50m", "$250m", "$1b", "$10b", "$100b" };
        for (int i = 0; i < tiers.length; i++) {
            label(g, "Tier " + (i + 1) + ": " + tiers[i] + " and up, nuke animation", x0 + 12, y0 + 44 + i * 12, 0xFFDDDDDD);
        }
        label(g, "Preview an animation", x0 + 12, y0 + 118, c.panelAccent);
        for (int i = 0; i < 5; i++) {
            final int tier = i + 1;
            button(g, x0 + 12 + i * 72, y0 + 134, 66, 16, "Tier " + tier, mx, my, false, () -> {
                Fx.nuke(tier, "TestPlayer", Fx.TIER_MIN[tier - 1]);
                Minecraft.getInstance().setScreenAndShow(parent);
            });
        }
        button(g, x0 + 12, y0 + 158, 110, 16, "Preview toast", mx, my, false, () -> Fx.toast("TestPlayer paid $5m"));
        button(g, x0 + 128, y0 + 158, 110, 16, "Preview confetti", mx, my, false, () -> {
            Fx.confetti();
            Minecraft.getInstance().setScreenAndShow(parent);
        });
        label(g, "Tip: /dg testpay <name> <amount> sends a fake payment", x0 + 12, y0 + 188, 0xFFAAAAAA);
    }

    // ---- look tab

    private void drawLook(GuiGraphicsExtractor g, int mx, int my) {
        Cfg c = Cfg.get();
        int x = x0 + 12;
        int y = y0 + 12;
        label(g, "Colours", x, y, c.panelAccent);
        y += 14;
        colorRow(g, x, y, "Pill background", () -> c.pillBg, v -> c.pillBg = v, mx, my); y += 15;
        colorRow(g, x, y, "Pill text", () -> c.pillText, v -> c.pillText = v, mx, my); y += 15;
        colorRow(g, x, y, "Earned (+)", () -> c.positive, v -> c.positive = v, mx, my); y += 15;
        colorRow(g, x, y, "Lost (-)", () -> c.negative, v -> c.negative = v, mx, my); y += 15;
        colorRow(g, x, y, "Panel background", () -> c.panelBg, v -> c.panelBg = v, mx, my); y += 15;
        colorRow(g, x, y, "Panel accent", () -> c.panelAccent, v -> c.panelAccent = v, mx, my); y += 15;
        colorRow(g, x, y, "Snipe warning", () -> c.snipeColor, v -> c.snipeColor = v, mx, my); y += 20;
        stepper(g, x, y, "Pill opacity", Math.round(c.pillOpacity * 100) + "%", mx, my,
            () -> { c.pillOpacity = Math.max(0.1f, c.pillOpacity - 0.05f); Cfg.save(); },
            () -> { c.pillOpacity = Math.min(1f, c.pillOpacity + 0.05f); Cfg.save(); });
        stepper(g, x + 210, y, "Panel opacity", Math.round(c.panelOpacity * 100) + "%", mx, my,
            () -> { c.panelOpacity = Math.max(0.1f, c.panelOpacity - 0.05f); Cfg.save(); },
            () -> { c.panelOpacity = Math.min(1f, c.panelOpacity + 0.05f); Cfg.save(); });
        y += 20;
        toggle(g, x, y, "Always show the earnings pill", c.pillAlwaysOn, mx, my, () -> { c.pillAlwaysOn = !c.pillAlwaysOn; Cfg.save(); });
    }

    // ---- layout tab

    private int[] previewRect(int which) {
        Cfg c = Cfg.get();
        Font f = Minecraft.getInstance().font;
        int[] s;
        float px, py, sc;
        if (which == 0) { s = Fx.pillSize(f); px = c.pillX; py = c.pillY; sc = c.pillScale; }
        else if (which == 1) { s = Fx.panelSize(); px = c.panelX; py = c.panelY; sc = c.panelScale; }
        else { s = Fx.toastSize(); px = c.toastX; py = c.toastY; sc = c.toastScale; }
        if (which == 1 && !(AuctionState.active || AuctionState.resultShown)) s = new int[] { 170, 100 };
        return new int[] { (int) (px * this.width), (int) (py * this.height), (int) (s[0] * sc), (int) (s[1] * sc) };
    }

    private void drawLayout(GuiGraphicsExtractor g, int mx, int my) {
        Cfg c = Cfg.get();
        String[] names = { "Earnings pill", "Auction panel", "Toast" };
        for (int i = 0; i < 3; i++) {
            int[] r = previewRect(i);
            int col = i == dragTarget ? 0xAA3B82F6 : 0x88222B3A;
            g.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], col);
            g.fill(r[0], r[1], r[0] + r[2], r[1] + 1, c.panelAccent);
            label(g, names[i], r[0] + 4, r[1] + 4, 0xFFFFFFFF);
        }
        int bx = (this.width - 220) / 2;
        int by = this.height - 66;
        g.fill(bx - 8, by - 8, bx + 228, by + 58, 0xE0141A24);
        stepper(g, bx, by, "Pill size", String.format("%.2f", c.pillScale), mx, my,
            () -> { c.pillScale = Math.max(0.5f, c.pillScale - 0.1f); Cfg.save(); },
            () -> { c.pillScale = Math.min(3f, c.pillScale + 0.1f); Cfg.save(); });
        stepper(g, bx, by + 18, "Panel size", String.format("%.2f", c.panelScale), mx, my,
            () -> { c.panelScale = Math.max(0.5f, c.panelScale - 0.1f); Cfg.save(); },
            () -> { c.panelScale = Math.min(3f, c.panelScale + 0.1f); Cfg.save(); });
        stepper(g, bx, by + 36, "Toast size", String.format("%.2f", c.toastScale), mx, my,
            () -> { c.toastScale = Math.max(0.5f, c.toastScale - 0.1f); Cfg.save(); },
            () -> { c.toastScale = Math.min(3f, c.toastScale + 0.1f); Cfg.save(); });
        label(g, "Drag the boxes to move them", bx + 20, by - 20, 0xFFFFFFFF);
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x(), my = event.y();
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (h.in(mx, my)) {
                    h.action().run();
                    return true;
                }
            }
            if (currentTab == Tab.LAYOUT) {
                for (int i = 2; i >= 0; i--) {
                    int[] r = previewRect(i);
                    if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) {
                        dragTarget = i;
                        dragDX = mx - r[0];
                        dragDY = my - r[1];
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragTarget >= 0) {
            Cfg c = Cfg.get();
            float fx = (float) Math.max(0.0, Math.min(0.98, (event.x() - dragDX) / this.width));
            float fy = (float) Math.max(0.0, Math.min(0.98, (event.y() - dragDY) / this.height));
            if (dragTarget == 0) { c.pillX = fx; c.pillY = fy; }
            else if (dragTarget == 1) { c.panelX = fx; c.panelY = fy; }
            else { c.toastX = fx; c.toastY = fy; }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragTarget >= 0) {
            dragTarget = -1;
            Cfg.save();
            return true;
        }
        return super.mouseReleased(event);
    }
}
