package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Item names offered in the auction menu (vanilla registry + a few server items). */
public final class Items {
    public static final List<String> CUSTOM = List.of(
            "Skeleton Spawner", "Zombie Spawner", "Spider Spawner", "Blaze Spawner", "Creeper Spawner",
            "Iron Golem Spawner", "Cave Spider Spawner", "Shard", "Shard Sword", "Shard Pickaxe",
            "Shard Axe", "Shard Shovel", "Shard Hoe", "Sell Axe", "Crate Key", "Money Note");

    private static List<String> all;

    private Items() {}

    public static String pretty(String path) {
        StringBuilder sb = new StringBuilder();
        for (String part : path.split("_")) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    public static List<String> all() {
        if (all == null) {
            List<String> l = new ArrayList<>(CUSTOM);
            for (Identifier id : BuiltInRegistries.ITEM.keySet()) l.add(pretty(id.getPath()));
            l.sort(Comparator.comparing(s -> s.toLowerCase(Locale.ROOT)));
            all = l;
        }
        return all;
    }

    public static List<String> search(String q) {
        String needle = q.trim().toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : all()) if (needle.isEmpty() || s.toLowerCase(Locale.ROOT).contains(needle)) out.add(s);
        return out;
    }
}
