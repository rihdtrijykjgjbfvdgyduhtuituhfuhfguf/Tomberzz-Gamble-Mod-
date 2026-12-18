// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import net.minecraft.client.gui.components.EditBox;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.Consumer;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

final class Ui
{
    static final String[] PALETTE;
    static float globalAlpha;
    private static final List<Runnable> LATER;
    
    private Ui() {
    }
    
    static void later(final Runnable r) {
        Ui.LATER.add(r);
    }
    
    static void runLater() {
        if (Ui.LATER.isEmpty()) {
            return;
        }
        final List<Runnable> copy = new ArrayList<Runnable>(Ui.LATER);
        Ui.LATER.clear();
        for (final Runnable r : copy) {
            r.run();
        }
    }
    
    static float easeOut(float x) {
        x = Mth.clamp(x, 0.0f, 1.0f);
        final float k = 1.0f - x;
        return 1.0f - k * k * k;
    }
    
    static float easeOutBack(float x) {
        x = Mth.clamp(x, 0.0f, 1.0f);
        final float c1 = 1.70158f;
        final float c2 = c1 + 1.0f;
        return 1.0f + c2 * (float)Math.pow(x - 1.0f, 3.0) + c1 * (float)Math.pow(x - 1.0f, 2.0);
    }
    
    static {
        PALETTE = new String[] { "#FFFFFF", "#FF4040", "#FF8A00", "#FFA500", "#FFD700", "#7CFF3A", "#00E676", "#00E5FF", "#3D8BFF", "#B26BFF", "#FF5FD2", "#9E9E9E", "#000000" };
        Ui.globalAlpha = 1.0f;
        LATER = new ArrayList<Runnable>();
    }
    
    static final class Anim
    {
        final long opened;
        private long closeStart;
        private Runnable onFinish;
        boolean fired;
        private final boolean fancy;
        
        Anim() {
            this(false);
        }
        
        Anim(final boolean fancy) {
            this.opened = System.currentTimeMillis();
            this.closeStart = 0L;
            this.fired = false;
            this.fancy = fancy;
        }
        
        boolean closing() {
            return this.closeStart != 0L;
        }
        
        void startClose(final Runnable finish) {
            if (this.closing()) {
                return;
            }
            this.closeStart = System.currentTimeMillis();
            this.onFinish = finish;
        }
        
        private float speed() {
            return this.fancy ? (Mth.clamp(DonutPayConfig.get().uiSpeed, 40, 300) / 100.0f) : 1.0f;
        }
        
        private float t() {
            return (System.currentTimeMillis() - this.opened) * this.speed();
        }
        
        float closeK() {
            return this.closing() ? Mth.clamp((System.currentTimeMillis() - this.closeStart) * this.speed() / 150.0f, 0.0f, 1.0f) : 0.0f;
        }
        
        private String mode() {
            return this.fancy ? String.valueOf(DonutPayConfig.get().uiIntro) : "pop";
        }
        
        float scale() {
            final float open = Ui.easeOutBack(this.t() / 260.0f);
            final String mode = this.mode();
            final float base = switch (mode) {
                case "zoom" -> 0.55f + 0.45f * open;
                case "fade",  "slide",  "drop" -> 1.0f;
                default -> 0.88f + 0.12f * open;
            };
            return base * (1.0f - 0.07f * this.closeK());
        }
        
        float dy() {
            final String mode = this.mode();
            return switch (mode) {
                case "slide" -> -(1.0f - Ui.easeOut(this.t() / 380.0f)) * 50.0f;
                case "drop" -> -(1.0f - Ui.easeOutBack(this.t() / 520.0f)) * 90.0f;
                default -> 0.0f;
            };
        }
        
        float alpha() {
            final float a = Mth.clamp(this.t() / 170.0f, 0.0f, 1.0f);
            return a * (1.0f - this.closeK());
        }
        
        void checkFinished() {
            if (this.closing() && this.closeK() >= 1.0f && !this.fired) {
                this.fired = true;
                Ui.later(this.onFinish);
            }
        }
    }
    
    abstract static class Base extends AbstractWidget
    {
        long born;
        int delay;
        float p;
        float hv;
        
        Base(final int x, final int y, final int w, final int h) {
            super(x, y, w, h, (Component)Component.empty());
            this.born = System.currentTimeMillis();
            this.delay = 0;
            this.p = 1.0f;
            this.hv = 0.0f;
        }
        
        Base delayed(final int ms) {
            this.delay = ms;
            return this;
        }
        
        Base noIntro() {
            this.born = 0L;
            return this;
        }
        
        protected boolean animated() {
            return true;
        }
        
        protected void updateWidgetNarration(final NarrationElementOutput out) {
        }
        
        protected final void extractWidgetRenderState(final GuiGraphicsExtractor g, final int mx, final int my, final float d) {
            if (!this.animated()) {
                this.draw(g, mx, my);
                return;
            }
            this.p = Ui.easeOut((System.currentTimeMillis() - this.born - this.delay) / 220.0f);
            if (this.p < 0.02f) {
                return;
            }
            g.pose().pushMatrix();
            g.pose().translate(0.0f, (1.0f - this.p) * 7.0f);
            this.draw(g, mx, my);
            g.pose().popMatrix();
        }
        
        protected abstract void draw(final GuiGraphicsExtractor p0, final int p1, final int p2);
        
        protected boolean over(final int mx, final int my) {
            return mx >= this.getX() && mx < this.getX() + this.getWidth() && my >= this.getY() && my < this.getY() + this.getHeight();
        }
        
        protected void hover(final boolean on) {
            this.hv += ((on ? 1.0f : 0.0f) - this.hv) * 0.3f;
        }
        
        protected static Font font() {
            return Minecraft.getInstance().font;
        }
        
        protected int c(final float alpha, final int rgb) {
            return Gfx.argb(alpha * this.p * Ui.globalAlpha, rgb);
        }
        
        protected void text(final GuiGraphicsExtractor g, final String s, final int x, final int y, final int rgb) {
            final float a = this.p * Ui.globalAlpha;
            if (a < 0.05f) {
                return;
            }
            g.text(font(), s, x, y, Gfx.argb(a, rgb), true);
        }
        
        protected void card(final GuiGraphicsExtractor g) {
            final DonutPayConfig cfg = DonutPayConfig.get();
            final float k = Mth.clamp(cfg.uiCardOpacity, 0, 200) / 100.0f;
            Gfx.rounded(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c((0.09f + 0.09f * this.hv) * k, 16777215));
            if (this.hv > 0.05f) {
                final int acc = DonutPayConfig.rgb(cfg.uiAccent);
                if (cfg.uiHoverGlow) {
                    Gfx.outline(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(0.6f * this.hv, acc));
                }
                if (cfg.uiShine) {
                    final int sx = this.getX() + (int)(System.currentTimeMillis() % 700L / 700.0f * (this.getWidth() + 12)) - 6;
                    final int l = Math.max(sx, this.getX() + 1);
                    final int r = Math.min(sx + 5, this.getX() + this.getWidth() - 1);
                    if (l < r) {
                        g.fill(l, this.getY() + 1, r, this.getY() + this.getHeight() - 1, this.c(0.12f * this.hv, 16777215));
                    }
                }
            }
        }
    }
    
    static final class Begin extends Base
    {
        private final Anim anim;
        private final int cx;
        private final int cy;
        private final int sw;
        private final int sh;
        private final DoubleSupplier dim;
        
        Begin(final int sw, final int sh, final Anim anim, final int cx, final int cy, final DoubleSupplier dim) {
            super(0, 0, sw, sh);
            this.anim = anim;
            this.cx = cx;
            this.cy = cy;
            this.sw = sw;
            this.sh = sh;
            this.dim = dim;
            this.active = false;
        }
        
        @Override
        protected boolean animated() {
            return false;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.anim.checkFinished();
            Ui.globalAlpha = this.anim.alpha();
            g.fill(0, 0, this.sw, this.sh, Gfx.argb((float)this.dim.getAsDouble() * Ui.globalAlpha, 0));
            final float s = this.anim.scale();
            g.pose().pushMatrix();
            g.pose().translate(0.0f, this.anim.dy());
            g.pose().translate((float)this.cx, (float)this.cy);
            g.pose().scale(s, s);
            g.pose().translate((float)(-this.cx), (float)(-this.cy));
        }
    }
    
    static final class End extends Base
    {
        End() {
            super(0, 0, 1, 1);
            this.active = false;
        }
        
        @Override
        protected boolean animated() {
            return false;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            g.pose().popMatrix();
            Ui.globalAlpha = 1.0f;
        }
    }
    
    static final class Panel extends Base
    {
        private final Painter painter;
        
        Panel(final int x, final int y, final int w, final int h, final Painter painter) {
            super(x, y, w, h);
            this.painter = painter;
            this.active = false;
        }
        
        @Override
        protected boolean animated() {
            return false;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.painter.paint(g, mx, my);
        }
    }
    
    static final class Label extends Base
    {
        private final String text;
        
        Label(final int x, final int y, final int w, final int h, final String text) {
            super(x, y, w, h);
            this.text = text;
            this.active = false;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.card(g);
            this.text(g, this.text, this.getX() + 6, this.getY() + (this.getHeight() - 8) / 2, 16777215);
        }
    }
    
    static final class Btn extends Base
    {
        private final Supplier<String> label;
        private final IntSupplier rgb;
        private final Runnable action;
        private BooleanSupplier enabled;
        private BooleanSupplier selected;
        private long pulseMs;
        
        Btn(final int x, final int y, final int w, final int h, final Supplier<String> label, final IntSupplier rgb, final Runnable action) {
            super(x, y, w, h);
            this.enabled = (() -> true);
            this.selected = (() -> false);
            this.pulseMs = 0L;
            this.label = label;
            this.rgb = rgb;
            this.action = action;
        }
        
        Btn enabledWhen(final BooleanSupplier e) {
            this.enabled = e;
            return this;
        }
        
        Btn selectedWhen(final BooleanSupplier s) {
            this.selected = s;
            return this;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            final int col = this.rgb.getAsInt();
            final boolean en = this.enabled.getAsBoolean();
            final boolean sel = this.selected.getAsBoolean();
            this.hover(en && this.over(mx, my));
            final float pulse = Mth.clamp(1.0f - (System.currentTimeMillis() - this.pulseMs) / 180.0f, 0.0f, 1.0f);
            final float a = en ? (sel ? 0.5f : (0.22f + 0.22f * this.hv)) : 0.12f;
            Gfx.rounded(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(a + 0.3f * pulse, en ? col : 7829367));
            final float edge = Math.max(sel ? 0.9f : 0.0f, this.hv);
            if (edge > 0.05f) {
                Gfx.outline(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(0.85f * edge, col));
            }
            final String s = this.label.get();
            final Font f = Base.font();
            this.text(g, s, this.getX() + (this.getWidth() - f.width(s)) / 2, this.getY() + (this.getHeight() - 8) / 2 - (int)(this.hv * 0.9f), en ? 16777215 : 8947848);
        }
        
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            if (!this.enabled.getAsBoolean()) {
                return;
            }
            this.pulseMs = System.currentTimeMillis();
            this.action.run();
        }
    }
    
    static final class Toggle extends Base
    {
        private final String label;
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;
        private final IntSupplier accent;
        private float knob;
        
        Toggle(final int x, final int y, final int w, final String label, final BooleanSupplier get, final Consumer<Boolean> set, final IntSupplier accent) {
            super(x, y, w, 20);
            this.knob = -1.0f;
            this.label = label;
            this.get = get;
            this.set = set;
            this.accent = accent;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            this.text(g, this.label, this.getX() + 6, this.getY() + 6, 16777215);
            final boolean on = this.get.getAsBoolean();
            if (this.knob < 0.0f) {
                this.knob = (on ? 1.0f : 0.0f);
            }
            this.knob += ((on ? 1.0f : 0.0f) - this.knob) * 0.35f;
            final int px = this.getX() + this.getWidth() - 30;
            final int py = this.getY() + 4;
            Gfx.rounded(g, px, py, 24, 12, this.c(1.0f, Gfx.lerp(3816008, this.accent.getAsInt(), this.knob) & 0xFFFFFF));
            final int kx = px + 1 + (int)(12.0f * this.knob);
            g.fill(kx, py + 1, kx + 10, py + 11, this.c(1.0f, 16777215));
        }
        
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            this.set.accept(!this.get.getAsBoolean());
        }
    }
    
    static final class Stepper extends Base
    {
        private final String label;
        private final String fmt;
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final double step;
        private final double min;
        private final double max;
        private double last;
        private long flashMs;
        
        Stepper(final int x, final int y, final int w, final String label, final DoubleSupplier get, final DoubleConsumer set, final double step, final double min, final double max, final String fmt) {
            super(x, y, w, 20);
            this.last = Double.NaN;
            this.flashMs = 0L;
            this.label = label;
            this.get = get;
            this.set = set;
            this.step = step;
            this.min = min;
            this.max = max;
            this.fmt = fmt;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            final Font f = Base.font();
            this.text(g, this.label, this.getX() + 6, this.getY() + 6, 16777215);
            final double v0 = this.get.getAsDouble();
            if (!Double.isNaN(this.last) && v0 != this.last) {
                this.flashMs = System.currentTimeMillis();
            }
            this.last = v0;
            final float flash = Mth.clamp(1.0f - (System.currentTimeMillis() - this.flashMs) / 250.0f, 0.0f, 1.0f);
            final int sx = this.getX() + this.getWidth() - 76;
            g.fill(sx, this.getY() + 3, sx + 14, this.getY() + 17, this.c(0.25f, 16777215));
            g.fill(sx + 62, this.getY() + 3, sx + 76, this.getY() + 17, this.c(0.25f, 16777215));
            this.text(g, "-", sx + 5, this.getY() + 6, 16777215);
            this.text(g, "+", sx + 67, this.getY() + 6, 16777215);
            final String v2 = String.format(Locale.ROOT, this.fmt, v0);
            final float sc = 1.0f + 0.25f * flash;
            final int vx = sx + 14 + (int)((48.0f - f.width(v2) * sc) / 2.0f);
            Gfx.text(g, f, v2, vx, this.getY() + 6 - (int)(flash * 2.0f), sc, Gfx.lerp(16767078, 16777215, flash) & 0xFFFFFF, this.p * Ui.globalAlpha, true);
        }
        
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            final int sx = this.getX() + this.getWidth() - 76;
            final double mx = event.x();
            if (mx < sx) {
                return;
            }
            final double dir = (mx < sx + 38) ? (-this.step) : this.step;
            final double v = Math.round((this.get.getAsDouble() + dir) / this.step) * this.step;
            this.set.accept(Math.max(this.min, Math.min(this.max, v)));
        }
    }
    
    static final class Cycle extends Base
    {
        private final String label;
        private final Supplier<String> value;
        private final Runnable next;
        private final Runnable prev;
        private final IntSupplier accent;
        private String lastValue;
        private long slideMs;
        private int slideDir;
        
        Cycle(final int x, final int y, final int w, final String label, final Supplier<String> value, final Runnable next, final Runnable prev, final IntSupplier accent) {
            super(x, y, w, 20);
            this.lastValue = null;
            this.slideMs = 0L;
            this.slideDir = 1;
            this.label = label;
            this.value = value;
            this.next = next;
            this.prev = prev;
            this.accent = accent;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            final Font f = Base.font();
            final int col = this.accent.getAsInt();
            final String v = this.value.get();
            if (this.lastValue != null && !this.lastValue.equals(v)) {
                this.slideMs = System.currentTimeMillis();
            }
            this.lastValue = v;
            final float k = Ui.easeOut((System.currentTimeMillis() - this.slideMs) / 200.0f);
            final int off = (int)((1.0f - k) * 9.0f * this.slideDir);
            this.text(g, "<", this.getX() + 6 - (int)(this.hv * 2.0f), this.getY() + 6, col);
            this.text(g, ">", this.getX() + this.getWidth() - 11 + (int)(this.hv * 2.0f), this.getY() + 6, col);
            String s = this.label + ": " + v;
            for (int maxW = this.getWidth() - 28; s.length() > 4 && f.width(s) > maxW; s = s.substring(0, s.length() - 1)) {}
            Gfx.text(g, f, s, this.getX() + (this.getWidth() - f.width(s)) / 2 + off, this.getY() + 6, 1.0f, 16777215, this.p * Ui.globalAlpha * (0.4f + 0.6f * k), true);
        }
        
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.x() < this.getX() + this.getWidth() / 4.0) {
                this.slideDir = -1;
                this.prev.run();
            }
            else {
                this.slideDir = 1;
                this.next.run();
            }
        }
    }
    
    static final class Swatch extends Base
    {
        private final Supplier<String> get;
        private final Consumer<String> set;
        
        Swatch(final int x, final int y, final Supplier<String> get, final Consumer<String> set) {
            super(x, y, 20, 20);
            this.get = get;
            this.set = set;
        }
        
        @Override
        protected void draw(final GuiGraphicsExtractor g, final int mx, final int my) {
            this.hover(this.over(mx, my));
            final String v = this.get.get();
            final boolean ok = DonutPayConfig.validHex(v);
            final int border = ok ? (Gfx.lerp(9474208, 16777215, this.hv) & 0xFFFFFF) : 16724016;
            final int grow = (int)(this.hv * 1.5f);
            g.fill(this.getX() - grow, this.getY() - grow, this.getX() + 20 + grow, this.getY() + 20 + grow, this.c(1.0f, border));
            g.fill(this.getX() + 1 - grow, this.getY() + 1 - grow, this.getX() + 19 + grow, this.getY() + 19 + grow, this.c(1.0f, ok ? DonutPayConfig.rgb(v) : 2236962));
        }
        
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            final String cur = this.get.get();
            int next = 0;
            for (int i = 0; i < Ui.PALETTE.length; ++i) {
                if (Ui.PALETTE[i].equalsIgnoreCase(cur)) {
                    next = (i + 1) % Ui.PALETTE.length;
                    break;
                }
            }
            this.set.accept(Ui.PALETTE[next]);
        }
    }
    
    static final class AnimEditBox extends EditBox
    {
        private long born;
        private int delay;
        
        AnimEditBox(final Font font, final int x, final int y, final int w, final int h, final Component msg) {
            super(font, x, y, w, h, msg);
            this.born = System.currentTimeMillis();
            this.delay = 0;
        }
        
        AnimEditBox delayed(final int ms) {
            this.delay = ms;
            return this;
        }
        
        AnimEditBox noIntro() {
            this.born = 0L;
            return this;
        }
        
        public void extractWidgetRenderState(final GuiGraphicsExtractor g, final int mx, final int my, final float d) {
            final float p = Ui.easeOut((System.currentTimeMillis() - this.born - this.delay) / 220.0f);
            if (p < 0.02f || Ui.globalAlpha < 0.3f) {
                return;
            }
            g.pose().pushMatrix();
            g.pose().translate(0.0f, (1.0f - p) * 7.0f);
            super.extractWidgetRenderState(g, mx, my, d);
            g.pose().popMatrix();
        }
    }
    
    interface Painter
    {
        void paint(final GuiGraphicsExtractor p0, final int p1, final int p2);
    }
}
