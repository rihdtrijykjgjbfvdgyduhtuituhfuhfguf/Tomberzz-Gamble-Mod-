package bob.donutgamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;

/** Item names for the auction picker: all vanilla items plus custom DonutSMP ones. */
public final class Items {
    private Items() {}

    public static final String[] CUSTOM = {
        "Skeleton Spawner", "Zombie Spawner", "Spider Spawner", "Blaze Spawner", "Creeper Spawner",
        "Iron Golem Spawner", "Pig Zombie Spawner", "Cave Spider Spawner",
        "Amethyst Sword", "Amethyst Pickaxe", "Amethyst Axe", "Amethyst Shovel", "Amethyst Hoe",
        "Shard Sword", "Shard Pickaxe", "Shard Axe", "Shard Shovel", "Shard Hoe",
        "Sell Axe", "Shard", "Crate Key", "Money Note"
    };

    private static List<String> all;

    public static List<String> all() {
        if (all == null) {
            List<String> list = new ArrayList<>();
            for (String s : CUSTOM) list.add(s);
            List<String> vanilla = new ArrayList<>();
            try {
                for (var id : BuiltInRegistries.ITEM.keySet()) vanilla.add(pretty(id.getPath()));
            } catch (Throwable t) {
                // registry not ready, custom items only
            }
            vanilla.sort(String::compareToIgnoreCase);
            list.addAll(vanilla);
            all = list;
        }
        return all;
    }

    public static List<String> search(String q) {
        String needle = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : all()) {
            if (needle.isEmpty() || s.toLowerCase(Locale.ROOT).contains(needle)) out.add(s);
        }
        return out;
    }

    private static String pretty(String path) {
        StringBuilder sb = new StringBuilder();
        for (String part : path.split("_")) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}
