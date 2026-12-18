// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.Collections;
import java.util.WeakHashMap;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import net.minecraft.world.entity.player.PlayerSkin;
import java.util.Map;
import net.minecraft.resources.Identifier;

public final class EhxySkin
{
    private static final Identifier PATH;
    private static final Identifier ID;
    private static final Map<Object, Object> CACHE;
    private static final Object NONE;
    private static boolean failedOnce;
    
    private EhxySkin() {
    }
    
    public static PlayerSkin apply(final PlayerSkin orig) {
        if (orig == null || !DonutPayConfig.get().trollEhxy || EhxySkin.failedOnce) {
            return null;
        }
        final Object cached = EhxySkin.CACHE.get(orig);
        if (cached != null) {
            return (cached == EhxySkin.NONE) ? null : ((PlayerSkin)cached);
        }
        try {
            final Object swapped = swapTop(orig);
            EhxySkin.CACHE.put(orig, (swapped == null) ? EhxySkin.NONE : swapped);
            return (PlayerSkin)swapped;
        }
        catch (final Throwable t) {
            EhxySkin.failedOnce = true;
            System.err.println("[Ehxy's DonutSMP Mod] Ehxy Mode could not change skins in this version: " + String.valueOf(t));
            return null;
        }
    }
    
    private static Object swapTop(final Object skin) throws Exception {
        final Class<?> k = skin.getClass();
        if (!k.isRecord()) {
            return null;
        }
        final RecordComponent[] rc = k.getRecordComponents();
        final Class<?>[] types = new Class[rc.length];
        final Object[] args = new Object[rc.length];
        for (int i = 0; i < rc.length; ++i) {
            types[i] = rc[i].getType();
            final Method acc = rc[i].getAccessor();
            acc.setAccessible(true);
            args[i] = acc.invoke(skin, new Object[0]);
        }
        final Object first = swapValue(args[0]);
        if (first == null) {
            return null;
        }
        args[0] = first;
        final Constructor<?> ctor = k.getDeclaredConstructor(types);
        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }
    
    private static Object swapValue(final Object v) throws Exception {
        if (v instanceof Identifier) {
            return EhxySkin.PATH;
        }
        if (v == null || !v.getClass().isRecord()) {
            return null;
        }
        final Class<?> k = v.getClass();
        final RecordComponent[] rc = k.getRecordComponents();
        int idCount = 0;
        for (final RecordComponent r : rc) {
            if (r.getType() == Identifier.class) {
                ++idCount;
            }
        }
        if (idCount == 0) {
            return null;
        }
        final Class<?>[] types = new Class[rc.length];
        final Object[] args = new Object[rc.length];
        int seen = 0;
        for (int i = 0; i < rc.length; ++i) {
            types[i] = rc[i].getType();
            final Method acc = rc[i].getAccessor();
            acc.setAccessible(true);
            args[i] = acc.invoke(v, new Object[0]);
            if (types[i] == Identifier.class) {
                args[i] = ((idCount >= 2 && seen == 0) ? EhxySkin.ID : EhxySkin.PATH);
                ++seen;
            }
        }
        final Constructor<?> ctor = k.getDeclaredConstructor(types);
        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }
    
    static {
        PATH = Identifier.fromNamespaceAndPath("donutpay", "textures/skin/ehxy.png");
        ID = Identifier.fromNamespaceAndPath("donutpay", "skin/ehxy");
        CACHE = Collections.synchronizedMap(new WeakHashMap<Object, Object>());
        NONE = new Object();
        EhxySkin.failedOnce = false;
    }
}
