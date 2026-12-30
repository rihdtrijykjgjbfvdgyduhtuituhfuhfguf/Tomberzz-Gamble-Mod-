package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Two-column card settings screen: scrollable coloured page buttons on the left, paged option cards on the right. */
public class SettingsScreen extends Screen {
    public static SettingsScreen last;

    private interface Click { void run(int button, double mx); }

    private record Hit(int x, int y, int w, int h, Click c) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private record Cell(Opt o, int col, int row, boolean full) {}

    private static final class Pt { float x, y, vx, vy, ph, size; }

    private static final int SIDE = 126, HEAD = 36, CH = 26, GAP = 4;
    private static final int[] PALETTE = {0xFFFFC400, 0xFFFFA500, 0xFFFF6B6B, 0xFFFF4DA6, 0xFFFF4DFF, 0xFFB46BFF,
            0xFF7C6BFF, 0xFF4D8CFF, 0xFF4DD2FF, 0xFF2DD4BF, 0xFF4ADE80, 0xFF7CFF3A, 0xFFFACC15, 0xFFFFD700,
            0xFFFFFFFF, 0xFFAAAAAA, 0xFF555566, 0xFF14141F, 0xFF000000, 0xFF2ECC71, 0xFFE74C3C, 0xFFFF9F43};

    private final Screen parent;
    private final List<Settings.Page> pages = Settings.pages();
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private final Map<String, Float> togg = new HashMap<>();
    private final Map<String, Long> pressed = new HashMap<>();
    private final List<Pt> pts = new ArrayList<>();
    private final Random rnd = new Random();
    private int page, sub, sideOff, fitRows = 8;
    private float sideAnim, selY = -1;
    private boolean resetArmed;
    private long openedAt = System.nanoTime(), lastFrame = System.nanoTime(), contentAt = System.nanoTime();
    private String ptStyle = "";
    private int ptCount = -1;
    private EditBox edit;
    private Opt editing;

    public SettingsScreen(Screen parent) {
        super(Component.literal(TomberzzGamble.NAME));
        this.parent = parent;
        last = this;
    }

    /** Closes the menu, runs a test (e.g. a popup) and reopens the menu when the effects have finished. */
    public static void testAndReturn(Runnable r) {
        Minecraft mc = Minecraft.getInstance();
        SettingsScreen s = last;
        if (s != null) s.commitEdit();
        mc.setScreenAndShow(null);
        r.run();
        TomberzzGamble.reopenWhenIdle(s);
    }

    // ------------------------------------------------------------ geometry + theme
    private int pw() { return Math.min(width - 12, 720); }
    private int ph() { return Math.min(height - 12, 400); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }

    private float open() {
        if (Cfg.I.uiIntro.equals("none")) return 1f;
        return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f * Cfg.I.uiSpeed);
    }

    private int oy() {
        float o = open();
        return switch (Cfg.I.uiIntro) {
            case "pop" -> (int) ((1 - o) * 18);
            case "slide" -> (int) ((1 - o) * 60);
            default -> 0;
        };
    }

    private int accent() { return Cfg.I.uiRainbow ? Ui.rainbow(System.nanoTime() / 4.0e9f) : Cfg.I.uiAccent; }

    private static int bright(int c) {
        float b = Cfg.I.uiBrightness;
        return b >= 0 ? Ui.mix(c, 0xFFFFFFFF, b) : Ui.mix(c, 0xFF000000, -b);
    }

    private int rowsPerPage() { return Math.max(1, (ph() - HEAD - 44 - 34) / (CH + GAP)); }

    private List<Cell> layout(Opt[] opts) {
        List<Cell> cells = new ArrayList<>();
        int col = 0, row = 0;
        for (Opt o : opts) {
            if (o.kind == Opt.Kind.HEADER) {
                if (col != 0) { row++; col = 0; }
                cells.add(new Cell(o, 0, row, true));
                row++;
                continue;
            }
            cells.add(new Cell(o, col, row, false));
            if (++col == 2) { col = 0; row++; }
        }
        return cells;
    }

    private int totalPages(List<Cell> cells) {
        int maxRow = 0;
        for (Cell c : cells) maxRow = Math.max(maxRow, c.row);
        return Math.max(1, (maxRow + rowsPerPage()) / rowsPerPage());
    }

    // ------------------------------------------------------------ editing
    private void commitEdit() {
        if (edit == null) return;
        String v = edit.getValue().trim();
        switch (editing.kind) {
            case AMOUNT -> { long m = Money.parseLoose(v); if (m >= 0) editing.setAmount(m); }
            case COLOR -> {
                String h = v.startsWith("#") ? v.substring(1) : v;
                try {
                    if (h.length() == 6) editing.setColor(0xFF000000 | Integer.parseInt(h, 16));
                    else if (h.length() == 8) editing.setColor((int) Long.parseLong(h, 16));
                } catch (NumberFormatException ignored) { }
            }
            default -> editing.setS(edit.getValue());
        }
        removeWidget(edit);
        edit = null;
        editing = null;
        Cfg.save();
    }

    private void beginEdit(Opt o, int x, int y, int w) {
        commitEdit();
        edit = new EditBox(font, x, y, w, 16, Component.literal(o.label));
        edit.setMaxLength(512);
        String init = switch (o.kind) {
            case AMOUNT -> Money.format(o.amount());
            case COLOR -> Ui.hex(o.color());
            default -> o.s();
        };
        edit.setValue(init);
        addRenderableWidget(edit);
        setFocused(edit);
        edit.setFocused(true);
        editing = o;
    }

    private void selectPage(int i) {
        if (i == page) return;
        commitEdit();
        page = i;
        if (i < sideOff) sideOff = i;
        else if (i >= sideOff + fitRows) sideOff = i - fitRows + 1;
        sub = 0;
        resetArmed = false;
        contentAt = System.nanoTime();
    }

    private void setSub(int n, int total) {
        int v = (int) Ui.clamp(n, 0, total - 1);
        if (v != sub) { commitEdit(); sub = v; contentAt = System.nanoTime(); }
    }

    private void cycleColor(Opt o, int dir) {
        int cur = o.color(), idx = -1;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == cur) { idx = i; break; }
        int n = PALETTE.length;
        o.setColor(PALETTE[((idx + dir) % n + n) % n]);
        o.changed();
        Cfg.save();
    }

    @Override
    public void onClose() {
        commitEdit();
        Cfg.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (edit != null) {
            boolean inside = mx >= edit.getX() && mx < edit.getX() + edit.getWidth() && my >= edit.getY() && my < edit.getY() + edit.getHeight();
            if (inside) return super.mouseClicked(event, doubleClick);
            commitEdit();
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(mx, my)) { h.c.run(event.button(), mx); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int dir = -(int) Math.signum(sy);
        if (mx < px() + SIDE) { // wheel over the page list scrolls the list
            sideOff = Math.max(0, sideOff + dir);
            return true;
        }
        int total = totalPages(layout(pages.get(page).opts()));
        setSub(sub + dir, total);
        return true;
    }

    // ------------------------------------------------------------ background + panel
    private void ensureParticles(int W, int H) {
        Cfg c = Cfg.I;
        int want = Math.round(c.uiParticleCount);
        if (!ptStyle.equals(c.uiParticleStyle) || ptCount != want) {
            ptStyle = c.uiParticleStyle;
            ptCount = want;
            pts.clear();
            if (!ptStyle.equals("none")) {
                for (int i = 0; i < want; i++) {
                    Pt p = new Pt();
                    p.x = rnd.nextFloat() * W; p.y = rnd.nextFloat() * H; p.ph = rnd.nextFloat() * 6.28f;
                    p.size = 1 + rnd.nextInt(2);
                    p.vx = (rnd.nextFloat() - 0.5f) * 10;
                    p.vy = switch (ptStyle) { case "snow" -> 15 + rnd.nextFloat() * 25; case "embers" -> -(20 + rnd.nextFloat() * 40); case "dots" -> -(5 + rnd.nextFloat() * 12); default -> 0; };
                    pts.add(p);
                }
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Cfg c = Cfg.I;
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        float t = nowN / 1e9f;
        float o = open();
        int top = bright(c.uiBgTop), bot = bright(c.uiBgBottom);
        if (c.uiBgStyle.equals("aurora")) {
            top = Ui.mix(top, accent(), 0.14f + 0.1f * (float) Math.sin(t * 0.7));
            bot = Ui.mix(bot, 0xFF2D6BFF, 0.16f + 0.1f * (float) Math.cos(t * 0.5));
        }
        if (c.uiDim > 0) g.fill(0, 0, width, height, Ui.alpha(0xFF000000, c.uiDim * o));

        int x = px(), y = py() + oy(), w = pw(), h = ph();
        int ac = accent();
        float bo = c.uiBgOpacity * o;
        if (c.uiGlowBorder) Ui.glow(g, x, y, w, h, c.uiBorderRainbow ? Ui.rainbow(t * 0.25f) : ac, 4, o * 0.8f);
        switch (c.uiBgStyle) {
            case "solid" -> g.fill(x, y, x + w, y + h, Ui.alpha(top, Math.min(1f, bo + 0.15f * o)));
            case "gradient" -> Ui.vgrad(g, x, y, w, h, Ui.alpha(top, Math.min(1f, bo + 0.2f * o)), Ui.alpha(bot, Math.min(1f, bo + 0.2f * o)));
            default -> { // glass and aurora: translucent gradient between the two colours
                Ui.vgrad(g, x, y, w, h, Ui.alpha(top, bo), Ui.alpha(bot, bo));
                Ui.vgrad(g, x, y, w, h / 3, Ui.alpha(0xFFFFFFFF, 0.06f * o), Ui.alpha(0xFFFFFFFF, 0f));
            }
        }
        Ui.vgrad(g, x, y, w, HEAD - 3, Ui.alpha(Ui.mix(top, ac, 0.22f), 0.55f * o), Ui.alpha(Ui.mix(top, ac, 0.05f), 0.25f * o));
        g.fill(x, y + HEAD, x + SIDE, y + h, Ui.alpha(Ui.mix(bot, 0xFF000000, 0.5f), 0.55f * o));
        ensureParticles(width, height);
        for (Pt p : pts) {
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (p.y < -4) p.y = height + 4;
            if (p.y > height + 4) p.y = -4;
            if (p.x < -4) p.x = width + 4;
            if (p.x > width + 4) p.x = -4;
            int sx = (int) p.x, sy = (int) p.y, s = (int) p.size;
            switch (ptStyle) {
                case "stars" -> {
                    float a = (0.3f + 0.7f * (0.5f + 0.5f * (float) Math.sin(t * 2 + p.ph))) * o;
                    int col = Ui.alpha(0xFFFFF2B0, a);
                    g.fill(sx - 1, sy, sx + 2, sy + 1, col);
                    g.fill(sx, sy - 1, sx + 1, sy + 2, col);
                }
                case "snow" -> g.fill(sx + (int) (Math.sin(t + p.ph) * 3), sy, sx + (int) (Math.sin(t + p.ph) * 3) + s, sy + s, Ui.alpha(0xFFFFFFFF, 0.6f * o));
                case "embers" -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(0xFFFF9F43, (0.4f + 0.4f * (float) Math.sin(t * 3 + p.ph)) * o));
                default -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(accent(), 0.35f * o));
            }
        }

        if (c.uiRainbowLine) {
            for (int i = 0; i < w; i += 2)
                g.fill(x + i, y + HEAD - 3, x + i + 2, y + HEAD - 1, Ui.alpha(Ui.rainbow(t * 0.2f + i / (float) w), 0.95f * o));
        }
        if (c.uiScanlines) for (int i = 0; i < h; i += 3) g.fill(x, y + i, x + w, y + i + 1, Ui.alpha(0xFF000000, 0.12f * o));
    }

    // ------------------------------------------------------------ foreground
    private float press(String id) {
        Long t = pressed.get(id);
        return t == null ? 0f : Ui.clamp(1f - (System.nanoTime() - t) / 1.4e8f, 0, 1);
    }

    private float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 9f, 0, 1);
        hov.put(id, v);
        return v;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        hits.clear();
        super.extractRenderState(g, mx, my, delta);

        Cfg c = Cfg.I;
        Font f = font;
        float t = nowN / 1e9f;
        float o = open();
        int x = px(), y = py() + oy(), w = pw(), h = ph();
        int ac = accent();

        drawHeader(g, f, c, x, y, t, o, ac);
        button(g, f, "close", x + w - 72, y + 7, 62, 20, "Close", 0xFF8A4A4A, mx, my, dt, o, (b, m) -> onClose());
        drawSidebar(g, f, c, mx, my, dt, x, y, h, o, ac);

        Settings.Page pg = pages.get(page);
        int cx = x + SIDE + 14, cw = w - SIDE - 28;
        int ty = y + HEAD + 8;
        float te = Ui.easeOut((nowN - contentAt) / 3.0e8f * c.uiSpeed);
        int slide = (int) ((1 - te) * 10);
        Ui.scaled(g, cx + slide, ty, 1.4f, () -> g.text(f, pg.name(), 0, 0, Ui.alpha(0xFFFFFFFF, o * te), true));
        g.text(f, pg.subtitle(), cx + (int) (f.width(pg.name()) * 1.4f) + 12 + slide, ty + 4, Ui.alpha(0xFFB4B4C4, o * te), false);
        g.fill(cx, ty + 17, cx + (int) (cw * te), ty + 18, Ui.alpha(Ui.mix(0xFF8888A0, ac, 0.5f), 0.7f * o));

        List<Cell> cells = layout(pg.opts());
        int total = totalPages(cells);
        sub = (int) Ui.clamp(sub, 0, total - 1);
        int rpp = rowsPerPage();
        int gridY = ty + 26;
        int colW = (cw - 8) / 2;
        int cardBase = Ui.mix(Ui.mix(bright(c.uiBgTop), bright(c.uiBgBottom), 0.5f), 0xFFFFFFFF, 0.13f);
        cardBase = Ui.mix(cardBase, ac, 0.06f);
        int shown = 0;
        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            if (cell.row / rpp != sub) continue;
            int cy2 = gridY + (cell.row % rpp) * (CH + GAP);
            float e = Ui.easeOut(((nowN - contentAt) / 1e9f * 3.4f * c.uiSpeed) - shown * 0.05f);
            shown++;
            int cardX = cx + (cell.full ? 0 : cell.col * (colW + 8)) + (int) ((1 - e) * 18);
            int cardW = cell.full ? cw : colW;
            drawCard(g, f, c, cell.o, "c" + page + "_" + i, cardX, cy2, cardW, mx, my, dt, o * e, pg.color(), cardBase, ac);
        }

        // footer: reset page, tip and pagination
        int fy = y + h - 26;
        button(g, f, "reset", cx, fy, 88, 18, resetArmed ? "CLICK AGAIN" : "Reset page", 0xFF8A3A3A, mx, my, dt, o, (b, m) -> {
            if (!resetArmed) { resetArmed = true; return; }
            for (Opt op : pages.get(page).opts()) op.reset();
            Settings.applyTheme();
            Cfg.save();
            resetArmed = false;
        });
        int pgx = x + w - 120;
        String tip = "Tip: click a color square for presets, or type a hex code like #FF0000";
        int space = pgx - 10 - (cx + 98);
        while (f.width(tip) > space && tip.length() > 4) tip = tip.substring(0, tip.length() - 4) + "...";
        if (space > 30) g.text(f, tip, cx + 98, fy + 5, Ui.alpha(0xFF9494AA, o), false);
        final int ftotal = total;
        String pn = (sub + 1) + " / " + total;
        miniArrow(g, f, "pg<", pgx, fy, "<", mx, my, dt, o, () -> setSub(sub - 1, ftotal));
        g.text(f, pn, pgx + 22 + (60 - f.width(pn)) / 2, fy + 5, Ui.alpha(0xFFFFFFFF, o), false);
        miniArrow(g, f, "pg>", pgx + 86, fy, ">", mx, my, dt, o, () -> setSub(sub + 1, ftotal));
    }

    private void button(GuiGraphicsExtractor g, Font f, String id, int x, int y, int w, int h, String label,
                        int color, int mx, int my, float dt, float o, Click click) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        Ui.button(g, f, x, y, w, h, label, Ui.theme(color), hv, press(id), o);
        hits.add(new Hit(x, y, w, h, (b, m) -> { pressed.put(id, System.nanoTime()); click.run(b, m); }));
    }

    private void miniArrow(GuiGraphicsExtractor g, Font f, String id, int x, int y, String label, int mx, int my,
                           float dt, float o, Runnable r) {
        float hv = hover(id, mx, my, x, y, 20, 18, dt);
        Ui.button(g, f, x, y, 20, 18, label, Ui.theme(0xFF50507A), hv, press(id), o);
        hits.add(new Hit(x, y, 20, 18, (b, m) -> { pressed.put(id, System.nanoTime()); r.run(); }));
    }

    private void drawHeader(GuiGraphicsExtractor g, Font f, Cfg c, int x, int y, float t, float o, int ac) {
        String title = TomberzzGamble.NAME;
        Ui.scaled(g, x + 14, y + 8, 1.7f, () -> {
            int cx = 0;
            for (int i = 0; i < title.length(); i++) {
                String ch = title.substring(i, i + 1);
                int col = ac, dy = 0;
                switch (c.uiHeaderStyle) {
                    case "rainbow" -> col = Ui.rainbow(t * 0.3f + i * 0.06f);
                    case "wave" -> { dy = (int) Math.round(Math.sin(t * 3 + i * 0.5) * 1.5); col = Ui.mix(0xFFFFFFFF, ac, 0.5f + 0.5f * (float) Math.sin(t * 3 + i * 0.5)); }
                    default -> { }
                }
                g.text(f, ch, cx, dy, Ui.alpha(col, o), true);
                cx += f.width(ch);
            }
        });
    }

    private void drawSidebar(GuiGraphicsExtractor g, Font f, Cfg c, int mx, int my, float dt, int x, int y, int h, float o, int ac) {
        int top = y + HEAD + 6;
        int avail = h - HEAD - 6 - 42;
        int tabH = Math.max(14, Math.min(20, avail / pages.size() - 2));
        int step = tabH + 2;
        int fit = Math.max(1, avail / step);
        fitRows = fit;
        int maxOff = Math.max(0, pages.size() - fit);
        sideOff = Math.max(0, Math.min(maxOff, sideOff));
        sideAnim += (sideOff - sideAnim) * Math.min(1f, dt * 12f);

        float targetSel = top + (page - sideAnim) * step;
        if (selY < 0) selY = targetSel;
        selY += (targetSel - selY) * Math.min(1f, dt * 14f);
        int tabW = SIDE - (maxOff > 0 ? 22 : 16);

        for (int i = 0; i < pages.size(); i++) {
            Settings.Page pg = pages.get(i);
            float yy = top + (i - sideAnim) * step;
            if (yy < top - 0.5f || yy + tabH > top + avail + 0.5f) continue; // never draw a tab that is not fully inside the list
            int by = Math.round(yy);
            boolean sel = i == page;
            float hv = hover("tab" + i, mx, my, x + 8, by, tabW, tabH, dt);
            int base = Ui.mix(0xFF1A1A22, pg.color(), sel ? 0.8f : 0.45f + 0.25f * hv);
            Ui.rrect(g, x + 8, by, tabW, tabH, Ui.alpha(base, (sel ? 1f : 0.9f) * o));
            if (!sel && hv > 0.01f) Ui.outline(g, x + 8, by, tabW, tabH, Ui.alpha(0xFFFFFFFF, 0.35f * hv * o));
            Ui.fitText(g, f, pg.name(), x + 11, by + (tabH - 8) / 2, tabW - 6, Ui.alpha(0xFFFFFFFF, o), true, true);
            final int fi = i;
            hits.add(new Hit(x + 8, by, tabW, tabH, (b, m) -> selectPage(fi)));
        }
        if (selY >= top - 0.5f && selY + tabH <= top + avail + 0.5f)
            Ui.outline(g, x + 8, Math.round(selY), tabW, tabH, Ui.alpha(0xFFFFFFFF, 0.9f * o));

        if (maxOff > 0) { // scrollbar: click above / below the thumb to page, or use the mouse wheel
            int bx = x + SIDE - 9, th = avail;
            int thumbH = Math.max(14, th * fit / pages.size());
            int thumbY = top + (int) ((th - thumbH) * (sideAnim / (float) maxOff));
            g.fill(bx, top, bx + 4, top + th, Ui.alpha(0xFF22222F, 0.85f * o));
            Ui.rrect(g, bx, thumbY, 4, thumbH, Ui.alpha(0xFFFFFFFF, 0.85f * o));
            hits.add(new Hit(bx - 3, top, 10, Math.max(0, thumbY - top), (b, m) -> sideOff = Math.max(0, sideOff - fitRows)));
            hits.add(new Hit(bx - 3, thumbY + thumbH, 10, Math.max(0, top + th - thumbY - thumbH), (b, m) -> sideOff = Math.min(Math.max(0, pages.size() - fitRows), sideOff + fitRows)));
        }
        button(g, f, "huds", x + 8, y + h - 30, SIDE - 16, 20, "Move HUDs", 0xFF2A2A38, mx, my, dt, o, (b, m) -> {
            commitEdit();
            minecraft.setScreenAndShow(new HudEditorScreen(this));
        });
    }

    private void drawCard(GuiGraphicsExtractor g, Font f, Cfg c, Opt o2, String id, int rx, int ry, int rw,
                          int mx, int my, float dt, float o, int pageColor, int cardBase, int ac) {
        if (o2.kind == Opt.Kind.HEADER) {
            String s = o2.label.toUpperCase();
            g.text(f, s, rx + 2, ry + 9, Ui.alpha(0xFFFFFFFF, o), true);
            g.fill(rx + f.width(s) + 8, ry + 13, rx + rw, ry + 14, Ui.alpha(Ui.mix(0xFF8888A0, ac, 0.5f), 0.55f * o));
            return;
        }
        float hv = hover(id, mx, my, rx, ry, rw, CH, dt);
        if (o2.kind == Opt.Kind.BUTTON) {
            Ui.button(g, f, rx, ry, rw, CH, o2.label, Ui.theme(pageColor), hv, press(id), o);
            hits.add(new Hit(rx, ry, rw, CH, (b, m) -> { pressed.put(id, System.nanoTime()); if (o2.action != null) o2.action.run(); }));
            return;
        }
        boolean isEditing = editing == o2 && edit != null;
        int card = Ui.mix(cardBase, Ui.mix(cardBase, 0xFFFFFFFF, 0.14f), hv);
        Ui.rrect(g, rx, ry, rw, CH, Ui.alpha(card, Math.min(1f, c.uiCardOpacity) * o));
        if (c.uiHoverGlow && hv > 0.01f) Ui.outline(g, rx, ry, rw, CH, Ui.alpha(0xFFFFFFFF, 0.55f * hv * o));
        if (c.uiShine && hv > 0.01f && !isEditing) Ui.shine(g, rx + 1, ry + 1, rw - 2, CH - 2, (System.currentTimeMillis() % 1100) / 1100f, 0.12f * hv * o);
        if (!o2.ok()) return;

        int right = rx + rw - 8;
        int ty = ry + (CH - 8) / 2;
        int lx = rx + 10;
        int white = Ui.alpha(0xFFFFFFFF, o);
        switch (o2.kind) {
            case TOGGLE -> {
                int sx = right - 30, sy = ry + 6;
                Ui.textBlock(g, f, o2.label, lx, ry + 2, sx - 8 - lx, CH - 4, white, true, false, true);
                boolean on = o2.b();
                float tv = togg.getOrDefault(id, on ? 1f : 0f);
                tv += ((on ? 1f : 0f) - tv) * Math.min(1f, dt * 16f);
                togg.put(id, tv);
                Ui.rrect(g, sx, sy, 30, 14, Ui.alpha(Ui.mix(0xFF101014, pageColor, tv * 0.9f), o));
                Ui.rrect(g, sx + 1 + Math.round(16 * tv), sy + 1, 12, 12, Ui.alpha(0xFFFFFFFF, o));
                hits.add(new Hit(rx, ry, rw, CH, (b, m) -> { o2.flip(); o2.changed(); Cfg.save(); }));
            }
            case STEP -> {
                int plusX = right - 18, minusX = right - 100, by = ry + 4;
                Ui.textBlock(g, f, o2.label, lx, ry + 2, minusX - 8 - lx, CH - 4, white, true, false, true);
                float hm = hover(id + "m", mx, my, minusX, by, 18, 18, dt), hp = hover(id + "p", mx, my, plusX, by, 18, 18, dt);
                Ui.button(g, f, minusX, by, 18, 18, "-", Ui.theme(0xFF50507A), hm, press(id + "m"), o);
                Ui.button(g, f, plusX, by, 18, 18, "+", Ui.theme(0xFF50507A), hp, press(id + "p"), o);
                Ui.textBlock(g, f, o2.valueText(), minusX + 20, ry + 2, plusX - minusX - 22, CH - 4, Ui.alpha(0xFFFFC400, o), true, true, true);
                hits.add(new Hit(minusX, by, 18, 18, (b, m) -> { pressed.put(id + "m", System.nanoTime()); o2.nudge(-1); o2.changed(); Cfg.save(); }));
                hits.add(new Hit(plusX, by, 18, 18, (b, m) -> { pressed.put(id + "p", System.nanoTime()); o2.nudge(1); o2.changed(); Cfg.save(); }));
            }
            case CYCLE -> {
                String txt = o2.label + ": " + o2.cycleName();
                Ui.textBlock(g, f, txt, rx + 24, ry + 2, rw - 48, CH - 4, white, true, true, true);
                g.text(f, "<", rx + 10, ty, white, true);
                g.text(f, ">", rx + rw - 10 - f.width(">"), ty, white, true);
                hits.add(new Hit(rx, ry, rw, CH, (b, m) -> { o2.cycle(b == 1 || m < rx + rw / 3.0 ? -1 : 1); o2.changed(); Cfg.save(); }));
            }
            case COLOR -> {
                int col = o2.color();
                int swX = right - 26, hexX = rx + (int) (rw * 0.45f);
                Ui.textBlock(g, f, o2.label, lx, ry + 2, hexX - 6 - lx, CH - 4, white, true, false, true);
                g.fill(swX, ry + 3, swX + 22, ry + CH - 3, Ui.alpha(col | 0xFF000000, o));
                Ui.outline(g, swX - 1, ry + 2, 24, CH - 4, Ui.alpha(0xFFFFFFFF, 0.6f * o));
                hits.add(new Hit(swX - 1, ry + 2, 24, CH - 4, (b, m) -> cycleColor(o2, b == 1 ? -1 : 1)));
                if (isEditing) {
                    edit.setX(hexX); edit.setY(ry + 5); edit.setWidth(swX - hexX - 8);
                } else {
                    g.text(f, Ui.hex(col), hexX, ty, Ui.alpha(0xFFDDDDEE, o), false);
                    g.fill(hexX - 2, ry + CH - 6, swX - 8, ry + CH - 5, Ui.alpha(0xFFFFFFFF, 0.85f * o));
                    final int ex = hexX, ew = swX - hexX - 8;
                    hits.add(new Hit(ex - 2, ry, ew + 2, CH, (b, m) -> beginEdit(o2, ex, ry + 5, ew)));
                }
            }
            case TEXT, AMOUNT -> {
                int bx = rx + (int) (rw * 0.4f), bw = right - bx;
                Ui.textBlock(g, f, o2.label, lx, ry + 2, bx - 6 - lx, CH - 4, white, true, false, true);
                if (isEditing) {
                    edit.setX(bx); edit.setY(ry + 5); edit.setWidth(bw);
                } else {
                    String v = o2.kind == Opt.Kind.AMOUNT ? "$" + Money.format(o2.amount()) : o2.s();
                    Ui.textBlock(g, f, v, bx + 2, ry + 2, bw - 4, CH - 7, Ui.alpha(0xFFFFC400, o), false, false, true);
                    g.fill(bx, ry + CH - 6, bx + bw, ry + CH - 5, Ui.alpha(0xFFFFFFFF, 0.85f * o));
                    hits.add(new Hit(bx - 2, ry, bw + 2, CH, (b, m) -> beginEdit(o2, bx, ry + 5, bw)));
                }
            }
            default -> { }
        }
    }
}
