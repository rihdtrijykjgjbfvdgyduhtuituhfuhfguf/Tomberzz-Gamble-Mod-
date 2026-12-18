// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import java.util.List;
import java.util.Random;

final class PopupFx
{
    private static final Random RNG;
    private static final int MAX_PARTS = 700;
    private static final int SPARK = 0;
    private static final int CONFETTI = 1;
    private static final int COIN = 2;
    private static final int STAR = 3;
    private static final List<P> PARTS;
    private static final List<Burst> BURSTS;
    private static final long FLIGHT_MS = 520L;
    private static long flashAt;
    private static long shockAt;
    private static long lightningAt;
    private static long raysAt;
    private static long vignetteAt;
    private static long shakeAt;
    private static long worldUntil;
    private static long lightningSeed;
    private static float cx;
    private static float cy;
    private static int mainColor;
    
    private PopupFx() {
    }
    
    static int tier(final long amount) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1;
        }
        if (amount >= 1000000000L) {
            return 3;
        }
        if (amount >= 100000000L) {
            return 2;
        }
        if (amount >= 1000000L) {
            return 1;
        }
        return 0;
    }
    
    private static float mult(final int tier) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1.0f;
        }
        return switch (tier) {
            case 0 -> 0.5f;
            case 1 -> 1.0f;
            case 2 -> 1.5f;
            default -> 2.2f;
        };
    }
    
    static void trigger(final long amount, final int guiW, final int guiH, final float popupCx, final float popupCy, final int accent) {
        final DonutPayConfig c = DonutPayConfig.get();
        final long now = System.currentTimeMillis();
        PopupFx.cx = popupCx;
        PopupFx.cy = popupCy;
        PopupFx.mainColor = accent;
        final int tier = tier(amount);
        final float m = mult(tier);
        if (c.fxFlash) {
            PopupFx.flashAt = now;
        }
        if (c.fxShockwave) {
            PopupFx.shockAt = now;
        }
        if (c.fxRays) {
            PopupFx.raysAt = now;
        }
        if (c.fxVignette) {
            PopupFx.vignetteAt = now;
        }
        if (c.fxLightning) {
            PopupFx.lightningAt = now;
            PopupFx.lightningSeed = PopupFx.RNG.nextLong();
        }
        if (c.popupArrivalShake) {
            PopupFx.shakeAt = now;
        }
        if (c.fxWorld) {
            PopupFx.worldUntil = now + 2500L;
        }
        if (c.fxConfetti) {
            for (int n = Math.round(c.fxConfettiCount * m), i = 0; i < n && PopupFx.PARTS.size() < 700; ++i) {
                final P p = new P();
                p.kind = 1;
                p.color = Mth.hsvToRgb(PopupFx.RNG.nextFloat(), 0.7f, 1.0f);
                p.phase = PopupFx.RNG.nextFloat() * 6.28f;
                p.size = 2.0f;
                final String s = (c.fxConfettiFrom == null) ? "top" : c.fxConfettiFrom;
                switch (s) {
                    case "popup": {
                        p.x0 = popupCx;
                        p.y0 = popupCy;
                        p.vx = (PopupFx.RNG.nextFloat() - 0.5f) * 240.0f;
                        p.vy = -120.0f - PopupFx.RNG.nextFloat() * 130.0f;
                        p.grav = 260.0f;
                        p.life = 1800 + PopupFx.RNG.nextInt(900);
                        break;
                    }
                    case "burst": {
                        final double a = PopupFx.RNG.nextDouble() * 3.141592653589793 * 2.0;
                        final double sp = 70.0 + PopupFx.RNG.nextDouble() * 150.0;
                        p.x0 = popupCx;
                        p.y0 = popupCy;
                        p.vx = (float)(Math.cos(a) * sp);
                        p.vy = (float)(Math.sin(a) * sp);
                        p.grav = 110.0f;
                        p.life = 1800 + PopupFx.RNG.nextInt(900);
                        break;
                    }
                    default: {
                        p.x0 = PopupFx.RNG.nextFloat() * guiW;
                        p.y0 = -6.0f - PopupFx.RNG.nextFloat() * 40.0f;
                        p.vx = (PopupFx.RNG.nextFloat() - 0.5f) * 30.0f;
                        p.vy = 45.0f + PopupFx.RNG.nextFloat() * 60.0f;
                        p.grav = 8.0f;
                        p.life = (int)((guiH + 60) / p.vy * 1000.0f) + 200;
                        p.born = now + PopupFx.RNG.nextInt(700);
                        break;
                    }
                }
                if (p.born == 0L) {
                    p.born = now;
                }
                PopupFx.PARTS.add(p);
            }
        }
        if (c.fxMoneyRain) {
            final int n = Math.round(c.fxMoneyCount * m);
            final int col = DonutPayConfig.rgb(c.fxMoneyColor);
            for (int j = 0; j < n && PopupFx.PARTS.size() < 700; ++j) {
                final P p2 = new P();
                p2.kind = 2;
                p2.color = (Gfx.lerp(col, 16777215, PopupFx.RNG.nextFloat() * 0.3f) & 0xFFFFFF);
                p2.phase = PopupFx.RNG.nextFloat() * 6.28f;
                p2.x0 = PopupFx.RNG.nextFloat() * guiW;
                p2.y0 = -10.0f;
                p2.vx = 0.0f;
                p2.vy = 70.0f + PopupFx.RNG.nextFloat() * 70.0f;
                p2.grav = 20.0f;
                p2.life = (int)((guiH + 30) / p2.vy * 1000.0f) + 300;
                p2.born = now + PopupFx.RNG.nextInt(1200);
                PopupFx.PARTS.add(p2);
            }
        }
        if (c.fxStars) {
            for (int n = Math.round(16.0f * m), i = 0; i < n && PopupFx.PARTS.size() < 700; ++i) {
                final P p = new P();
                p.kind = 3;
                p.color = ((PopupFx.RNG.nextInt(3) == 0) ? 16777215 : accent);
                p.x0 = popupCx + (PopupFx.RNG.nextFloat() - 0.5f) * 190.0f;
                p.y0 = popupCy + (PopupFx.RNG.nextFloat() - 0.5f) * 70.0f;
                p.size = (float)(1 + PopupFx.RNG.nextInt(2));
                p.life = 500 + PopupFx.RNG.nextInt(900);
                p.born = now + PopupFx.RNG.nextInt(1800);
                PopupFx.PARTS.add(p);
            }
        }
        if (c.fxFireworks) {
            for (int n = Math.max(1, Math.round(c.fxFireworkBursts * m)), i = 0; i < n && PopupFx.BURSTS.size() < 16; ++i) {
                final Burst b = new Burst();
                b.start = now + i * 380L + PopupFx.RNG.nextInt(160);
                final String s2;
                final String where = s2 = ((c.fxFireworkWhere == null) ? "around" : c.fxFireworkWhere);
                switch (s2) {
                    case "screen": {
                        b.x = guiW * (0.1f + PopupFx.RNG.nextFloat() * 0.8f);
                        b.y = guiH * (0.12f + PopupFx.RNG.nextFloat() * 0.43f);
                        break;
                    }
                    case "top": {
                        b.x = guiW * (0.15f + PopupFx.RNG.nextFloat() * 0.7f);
                        b.y = guiH * (0.08f + PopupFx.RNG.nextFloat() * 0.17f);
                        break;
                    }
                    default: {
                        b.x = Mth.clamp(popupCx + (PopupFx.RNG.nextFloat() - 0.5f) * 240.0f, 12.0f, (float)(guiW - 12));
                        b.y = Mth.clamp(popupCy + (PopupFx.RNG.nextFloat() - 0.8f) * 110.0f, 12.0f, (float)(guiH - 12));
                        break;
                    }
                }
                b.sx = b.x + (PopupFx.RNG.nextFloat() - 0.5f) * 60.0f;
                b.sx = Mth.clamp(b.sx, 0.0f, (float)guiW);
                b.shape = c.fxFireworkShape;
                b.color = burstColor(c);
                if (c.fxFireworkSound) {
                    Sounds.later(Math.max(0L, b.start - now), "entity.firework_rocket.launch", 1.0f, vol());
                }
                PopupFx.BURSTS.add(b);
            }
        }
    }
    
    private static float vol() {
        return DonutPayConfig.get().soundVolume / 100.0f;
    }
    
    private static int burstColor(final DonutPayConfig c) {
        final String s;
        final String mode = s = ((c.fxFireworkColors == null) ? "rainbow" : c.fxFireworkColors);
        return switch (s) {
            case "gold" -> (new int[] { 16766720, 16753920, 16773792, 16777215 })[PopupFx.RNG.nextInt(4)];
            case "theme" -> PopupFx.RNG.nextBoolean() ? PopupFx.mainColor : DonutPayConfig.rgb(c.popupAmountColor);
            case "custom" -> Gfx.lerp(DonutPayConfig.rgb(c.fxFireworkColor), 16777215, PopupFx.RNG.nextFloat() * 0.35f) & 0xFFFFFF;
            default -> Mth.hsvToRgb(PopupFx.RNG.nextFloat(), 0.75f, 1.0f);
        };
    }
    
    private static void explode(final Burst b, final long now) {
        final DonutPayConfig c = DonutPayConfig.get();
        String shape = (b.shape == null) ? "sphere" : b.shape;
        if (shape.equals("mix")) {
            shape = (new String[] { "sphere", "ring", "star", "heart" })[PopupFx.RNG.nextInt(4)];
        }
        final float size = Mth.clamp(c.fxFireworkSize, 30, 300) / 100.0f;
        for (int n = Math.round(Mth.clamp(34.0f * size, 14.0f, 90.0f)), i = 0; i < n && PopupFx.PARTS.size() < 700; ++i) {
            final P p = new P();
            p.kind = 0;
            p.born = now;
            p.x0 = b.x;
            p.y0 = b.y;
            p.size = 2.0f;
            p.life = 900 + PopupFx.RNG.nextInt(500);
            p.trail = c.fxFireworkTrail;
            p.color = ((PopupFx.RNG.nextInt(5) == 0) ? (Gfx.lerp(b.color, 16777215, 0.6f) & 0xFFFFFF) : b.color);
            p.grav = 45.0f;
            final double a = i * 3.141592653589793 * 2.0 / n;
            final String s = shape;
            switch (s) {
                case "ring": {
                    p.vx = (float)(Math.cos(a) * 100.0 * size);
                    p.vy = (float)(Math.sin(a) * 100.0 * size);
                    break;
                }
                case "star": {
                    final double r = (0.4 + 0.6 * Math.abs(Math.cos(2.5 * a))) * 115.0 * size;
                    p.vx = (float)(Math.cos(a - 1.5707963267948966) * r);
                    p.vy = (float)(Math.sin(a - 1.5707963267948966) * r);
                    break;
                }
                case "heart": {
                    final double hx = 16.0 * Math.pow(Math.sin(a), 3.0);
                    final double hy = -(13.0 * Math.cos(a) - 5.0 * Math.cos(2.0 * a) - 2.0 * Math.cos(3.0 * a) - Math.cos(4.0 * a));
                    p.vx = (float)(hx * 6.4 * size);
                    p.vy = (float)(hy * 6.4 * size);
                    p.grav = 25.0f;
                    break;
                }
                default: {
                    final double ang = PopupFx.RNG.nextDouble() * 3.141592653589793 * 2.0;
                    final double sp = (35.0 + PopupFx.RNG.nextDouble() * 85.0) * size;
                    p.vx = (float)(Math.cos(ang) * sp);
                    p.vy = (float)(Math.sin(ang) * sp);
                    break;
                }
            }
            PopupFx.PARTS.add(p);
        }
        if (c.fxFireworkCrackle) {
            for (int i = 0; i < 12 && PopupFx.PARTS.size() < 700; ++i) {
                final P p = new P();
                p.kind = 3;
                p.color = 16777215;
                p.size = 1.0f;
                final double ang2 = PopupFx.RNG.nextDouble() * 3.141592653589793 * 2.0;
                final double d = (20.0 + PopupFx.RNG.nextDouble() * 70.0) * size;
                p.x0 = b.x + (float)(Math.cos(ang2) * d);
                p.y0 = b.y + (float)(Math.sin(ang2) * d) + 10.0f;
                p.life = 250 + PopupFx.RNG.nextInt(250);
                p.born = now + 350L + PopupFx.RNG.nextInt(700);
                PopupFx.PARTS.add(p);
            }
        }
        if (c.fxFireworkSound) {
            Sounds.raw("entity.firework_rocket.blast", 0.85f + PopupFx.RNG.nextFloat() * 0.3f, vol());
            if (c.fxFireworkCrackle) {
                Sounds.later(350L, "entity.firework_rocket.twinkle", 1.0f, vol());
            }
        }
    }
    
    static float[] shake(final long now) {
        if (PopupFx.shakeAt < 0L) {
            return new float[] { 0.0f, 0.0f };
        }
        final long age = now - PopupFx.shakeAt;
        if (age > 450L) {
            PopupFx.shakeAt = -1L;
            return new float[] { 0.0f, 0.0f };
        }
        final float k = 1.0f - age / 450.0f;
        return new float[] { (float)Math.sin(age / 28.0) * 4.0f * k, (float)Math.cos(age / 23.0) * 3.0f * k };
    }
    
    private static ParticleOptions particle(final String key) {
        final String s = (key == null) ? "" : key;
        return switch (s) {
            case "firework" -> ParticleTypes.FIREWORK;
            case "heart" -> ParticleTypes.HEART;
            case "flame" -> ParticleTypes.FLAME;
            case "totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "enchant" -> ParticleTypes.ENCHANT;
            case "villager" -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };
    }
    
    static void tick(final Minecraft mc) {
        final DonutPayConfig c = DonutPayConfig.get();
        if (!c.fxWorld || System.currentTimeMillis() > PopupFx.worldUntil || mc.player == null || mc.level == null) {
            return;
        }
        try {
            final Vec3 eye = mc.player.getEyePosition();
            final Vec3 look = mc.player.getLookAngle();
            Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
            if (right.lengthSqr() < 1.0E-4) {
                right = new Vec3(1.0, 0.0, 0.0);
            }
            right = right.normalize();
            final Vec3 up = right.cross(look).normalize();
            final ParticleOptions type = particle(c.fxWorldParticle);
            final double t = System.currentTimeMillis() / 300.0;
            for (int count = Mth.clamp(c.fxWorldCount, 1, 20), i = 0; i < count; ++i) {
                final double ang = t + i * (6.283185307179586 / count) + PopupFx.RNG.nextDouble() * 0.4;
                final double rad = 0.6 + PopupFx.RNG.nextDouble() * 0.8;
                final Vec3 pos = eye.add(look.scale(1.6 + PopupFx.RNG.nextDouble() * 0.8)).add(right.scale(Math.cos(ang) * rad)).add(up.scale(Math.sin(ang) * rad));
                final Vec3 vel = right.scale(-Math.sin(ang) * 0.03).add(up.scale(Math.cos(ang) * 0.03));
                mc.level.addParticle(type, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
            }
        }
        catch (final RuntimeException ex) {}
    }
    
    static void renderBack(final GuiGraphicsExtractor g, final int w, final int h, final long now) {
        final DonutPayConfig c = DonutPayConfig.get();
        if (PopupFx.vignetteAt >= 0L) {
            final long age = now - PopupFx.vignetteAt;
            if (age > 2000L) {
                PopupFx.vignetteAt = -1L;
            }
            else {
                final float env = (float)Math.sin(3.141592653589793 * Mth.clamp(age / 2000.0f, 0.0f, 1.0f));
                final int col = DonutPayConfig.rgb(c.fxVignetteColor);
                for (int i = 0; i < 12; ++i) {
                    final float a = 0.3f * env * (1.0f - i / 12.0f);
                    final int col2 = Gfx.argb(a, col);
                    g.fill(0, i * 4, w, i * 4 + 4, col2);
                    g.fill(0, h - i * 4 - 4, w, h - i * 4, col2);
                    g.fill(i * 4, 0, i * 4 + 4, h, col2);
                    g.fill(w - i * 4 - 4, 0, w - i * 4, h, col2);
                }
            }
        }
        if (PopupFx.raysAt >= 0L) {
            final long age = now - PopupFx.raysAt;
            if (age > 2200L) {
                PopupFx.raysAt = -1L;
            }
            else {
                final float env = (float)Math.sin(3.141592653589793 * Mth.clamp(age / 2200.0f, 0.0f, 1.0f));
                final int len = (int)(50.0f + 90.0f * env);
                for (int i = 0; i < 14; ++i) {
                    g.pose().pushMatrix();
                    g.pose().translate(PopupFx.cx, PopupFx.cy);
                    g.pose().rotate((float)(age / 1400.0 + i * 3.141592653589793 * 2.0 / 14.0));
                    g.fill(6, -3, len, 3, Gfx.argb(0.07f * env, PopupFx.mainColor));
                    g.fill(6, -1, len, 1, Gfx.argb(0.28f * env, PopupFx.mainColor));
                    g.pose().popMatrix();
                }
            }
        }
        if (PopupFx.shockAt >= 0L) {
            final long age = now - PopupFx.shockAt;
            if (age > 1100L) {
                PopupFx.shockAt = -1L;
            }
            else {
                for (int ring = 0; ring < 2; ++ring) {
                    final long a2 = age - ring * 220L;
                    if (a2 >= 0L) {
                        if (a2 <= 800L) {
                            final float r = a2 * 0.2f;
                            final float al = 1.0f - a2 / 800.0f;
                            for (int segs = Math.max(24, (int)(r * 0.9f)), k = 0; k < segs; ++k) {
                                final double a3 = k * 3.141592653589793 * 2.0 / segs;
                                final int x = (int)(PopupFx.cx + Math.cos(a3) * r);
                                final int y = (int)(PopupFx.cy + Math.sin(a3) * r * 0.6);
                                g.fill(x, y, x + 2, y + 2, Gfx.argb(0.7f * al, PopupFx.mainColor));
                            }
                        }
                    }
                }
            }
        }
        if (PopupFx.lightningAt >= 0L) {
            final long age = now - PopupFx.lightningAt;
            if (age > 600L) {
                PopupFx.lightningAt = -1L;
            }
            else if (age / 70L % 2L == 0L || age < 120L) {
                final float al2 = 1.0f - age / 600.0f;
                final Random r2 = new Random(PopupFx.lightningSeed + age / 140L);
                for (int bolt = 0; bolt < 3; ++bolt) {
                    float x2 = PopupFx.cx + (bolt - 1) * 60.0f + (r2.nextFloat() - 0.5f) * 40.0f;
                    float y2 = 0.0f;
                    final float tx = PopupFx.cx + (bolt - 1) * 14.0f;
                    final float ty = PopupFx.cy;
                    for (int steps = 12, s = 1; s <= steps; ++s) {
                        final float nx = Mth.lerp(s / (float)steps, x2 + 0.0f, tx) + ((s == steps) ? 0.0f : ((r2.nextFloat() - 0.5f) * 22.0f));
                        final float ny = ty * s / steps;
                        line(g, (int)x2, (int)y2, (int)nx, (int)ny, Gfx.argb(al2, 12572927), Gfx.argb(al2 * 0.3f, 6986751));
                        x2 = nx;
                        y2 = ny;
                    }
                }
            }
        }
    }
    
    static void renderFront(final GuiGraphicsExtractor g, final Font font, final int w, final int h, final long now) {
        final DonutPayConfig c = DonutPayConfig.get();
        final Iterator<Burst> bi = PopupFx.BURSTS.iterator();
        while (bi.hasNext()) {
            final Burst b = bi.next();
            final long age = now - b.start;
            if (age < 0L) {
                continue;
            }
            if (age < 520L) {
                final float k = age / 520.0f;
                final float e = 1.0f - (1.0f - k) * (1.0f - k);
                for (int t = 0; t < 6; ++t) {
                    final float kk = Math.max(0.0f, e - t * 0.03f);
                    final int x = (int)Mth.lerp(kk, b.sx, b.x);
                    final int y = (int)Mth.lerp(kk, (float)h, b.y);
                    g.fill(x, y, x + 2, y + 2, Gfx.argb((1.0f - t / 6.0f) * 0.9f, (t == 0) ? 16777215 : 16762976));
                }
            }
            else {
                if (b.exploded) {
                    continue;
                }
                b.exploded = true;
                explode(b, now);
                if (c.fxFireworkSound) {}
                if (c.fxFlash) {}
                bi.remove();
            }
        }
        final Iterator<P> it = PopupFx.PARTS.iterator();
        while (it.hasNext()) {
            final P p = it.next();
            final long age2 = now - p.born;
            if (age2 < 0L) {
                continue;
            }
            if (age2 > p.life) {
                it.remove();
            }
            else {
                final float ts = age2 / 1000.0f;
                final float i = age2 / (float)p.life;
                final float x2 = p.x0 + p.vx * ts;
                final float y2 = p.y0 + p.vy * ts + 0.5f * p.grav * ts * ts;
                switch (p.kind) {
                    case 0: {
                        final float fade = 1.0f - i * i;
                        if (p.trail) {
                            for (int t2 = 1; t2 <= 4; ++t2) {
                                final float tt = Math.max(0.0f, ts - t2 * 0.035f);
                                final int tx = (int)(p.x0 + p.vx * tt);
                                final int ty = (int)(p.y0 + p.vy * tt + 0.5f * p.grav * tt * tt);
                                g.fill(tx, ty, tx + 1, ty + 1, Gfx.argb(fade * (0.55f - t2 * 0.11f), p.color));
                            }
                        }
                        final int ix = (int)x2;
                        final int iy = (int)y2;
                        g.fill(ix, iy, ix + 2, iy + 2, Gfx.argb(fade, p.color));
                        if (i >= 0.15f) {
                            continue;
                        }
                        g.fill(ix, iy, ix + 1, iy + 1, Gfx.argb(1.0f, 16777215));
                        continue;
                    }
                    case 1: {
                        final float sway = (float)Math.sin(p.phase + ts * 4.0f) * 9.0f;
                        final int ix = (int)(x2 + sway);
                        final int iy = (int)y2;
                        final float fade2 = (i > 0.85f) ? ((1.0f - i) / 0.15f) : 1.0f;
                        if (Math.sin(p.phase + ts * 11.0f) > 0.0) {
                            g.fill(ix, iy, ix + 3, iy + 2, Gfx.argb(fade2, p.color));
                        }
                        else {
                            g.fill(ix, iy, ix + 2, iy + 3, Gfx.argb(fade2, Gfx.shade(p.color, -25)));
                        }
                        continue;
                    }
                    case 2: {
                        final float sway = (float)Math.sin(p.phase + ts * 3.0f) * 6.0f;
                        final float fade3 = (i > 0.9f) ? ((1.0f - i) / 0.1f) : 1.0f;
                        final float sc = 0.8f + 0.5f * (float)Math.abs(Math.sin(p.phase + ts * 5.0f));
                        Gfx.text(g, font, "$", (int)(x2 + sway), (int)y2, sc, p.color, fade3, true);
                        continue;
                    }
                    default: {
                        final float tw = (float)Math.sin(3.141592653589793 * i);
                        final int ix = (int)x2;
                        final int iy = (int)y2;
                        final int col = Gfx.argb(tw, p.color);
                        g.fill(ix, iy, ix + 1, iy + 1, col);
                        if (p.size > 1.0f && tw > 0.3f) {
                            final int arm = Gfx.argb(tw * 0.6f, p.color);
                            g.fill(ix - 1, iy, ix, iy + 1, arm);
                            g.fill(ix + 1, iy, ix + 2, iy + 1, arm);
                            g.fill(ix, iy - 1, ix + 1, iy, arm);
                            g.fill(ix, iy + 1, ix + 1, iy + 2, arm);
                            continue;
                        }
                        continue;
                    }
                }
            }
        }
        if (PopupFx.flashAt >= 0L) {
            final long age = now - PopupFx.flashAt;
            if (age > 320L) {
                PopupFx.flashAt = -1L;
            }
            else {
                final float k = 1.0f - age / 320.0f;
                g.fill(0, 0, w, h, Gfx.argb(c.fxFlashStrength / 100.0f * k * k, 16777215));
            }
        }
    }
    
    private static void line(final GuiGraphicsExtractor g, final int x1, final int y1, final int x2, final int y2, final int core, final int glow) {
        int n = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (n == 0) {
            n = 1;
        }
        for (int i = 0; i <= n; ++i) {
            final int x3 = x1 + (x2 - x1) * i / n;
            final int y3 = y1 + (y2 - y1) * i / n;
            g.fill(x3 - 1, y3, x3 + 2, y3 + 1, glow);
            g.fill(x3, y3, x3 + 1, y3 + 1, core);
        }
    }
    
    static {
        RNG = new Random();
        PARTS = new ArrayList<P>();
        BURSTS = new ArrayList<Burst>();
        PopupFx.flashAt = -1L;
        PopupFx.shockAt = -1L;
        PopupFx.lightningAt = -1L;
        PopupFx.raysAt = -1L;
        PopupFx.vignetteAt = -1L;
        PopupFx.shakeAt = -1L;
        PopupFx.worldUntil = 0L;
        PopupFx.lightningSeed = 0L;
        PopupFx.mainColor = 16766720;
    }
    
    private static final class P
    {
        float x0;
        float y0;
        float vx;
        float vy;
        float grav;
        float size;
        float phase;
        long born;
        int life;
        int color;
        int kind;
        boolean trail;
    }
    
    private static final class Burst
    {
        long start;
        float x;
        float y;
        float sx;
        int color;
        String shape;
        boolean exploded;
    }
}
