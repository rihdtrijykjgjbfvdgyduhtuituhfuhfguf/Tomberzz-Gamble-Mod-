package com.tomberzz.gamble;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Looks up an item by its display name and draws it (the draw call is found by reflection so a rename can't break the build). */
public final class ItemIcon {
    private static final Map<String, ItemStack> cache = new HashMap<>();
    private static final Map<String, String> ALIAS = Map.ofEntries(
            Map.entry("Shard", "amethyst_shard"), Map.entry("Shard Sword", "diamond_sword"),
            Map.entry("Shard Pickaxe", "diamond_pickaxe"), Map.entry("Shard Axe", "diamond_axe"),
            Map.entry("Shard Shovel", "diamond_shovel"), Map.entry("Shard Hoe", "diamond_hoe"),
            Map.entry("Sell Axe", "diamond_axe"), Map.entry("Crate Key", "tripwire_hook"),
            Map.entry("Money Note", "paper"));
    private static Method drawMethod;
    private static boolean searched;

    private ItemIcon() {}

    private static String pathFor(String name) {
        String a = ALIAS.get(name);
        if (a != null) return a;
        if (name.toLowerCase(Locale.ROOT).endsWith("spawner")) return "spawner";
        return name.toLowerCase(Locale.ROOT).trim().replace(' ', '_');
    }

    public static ItemStack stack(String name) {
        ItemStack cached = cache.get(name);
        if (cached != null) return cached;
        String path = pathFor(name);
        ItemStack found = null;
        try {
            for (Item it : BuiltInRegistries.ITEM) {
                if (BuiltInRegistries.ITEM.getKey(it).getPath().equals(path)) { found = new ItemStack(it); break; }
            }
        } catch (Exception ignored) { }
        if (found == null) {
            try {
                for (Item it : BuiltInRegistries.ITEM)
                    if (BuiltInRegistries.ITEM.getKey(it).getPath().equals("paper")) { found = new ItemStack(it); break; }
            } catch (Exception ignored) { }
        }
        if (found != null) cache.put(name, found);
        return found;
    }

    /** Draws the 16x16 item icon at (x, y) in the current pose. Returns false if it could not be drawn. */
    public static boolean draw(GuiGraphicsExtractor g, String name, int x, int y) {
        try {
            ItemStack s = stack(name);
            if (s == null) return false;
            if (!searched) {
                searched = true;
                for (String n : new String[]{"item", "renderItem", "fakeItem", "renderFakeItem"}) {
                    for (Method m : GuiGraphicsExtractor.class.getMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (m.getName().equals(n) && p.length == 3 && p[0] == ItemStack.class && p[1] == int.class && p[2] == int.class) {
                            drawMethod = m;
                            break;
                        }
                    }
                    if (drawMethod != null) break;
                }
            }
            if (drawMethod == null) return false;
            drawMethod.invoke(g, s, x, y);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
