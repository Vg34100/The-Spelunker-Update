package net.vg.spelunkery.gameplay;

import java.util.Map;

/** Vanilla chests that get an extra roll from one of our tables in data/spelunkery/loot_table/inject. */
public final class SpelunkeryLoot {
    private static final Map<String, String> CHESTS = Map.of(
            "chests/abandoned_mineshaft", "inject/abandoned_mineshaft",
            "chests/simple_dungeon", "inject/simple_dungeon",
            "chests/stronghold_corridor", "inject/stronghold_corridor",
            "chests/ancient_city", "inject/ancient_city"
    );

    private SpelunkeryLoot() {
    }

    /** Path of the spelunkery table to add to this table, or null. */
    public static String injectFor(String namespace, String path) {
        return "minecraft".equals(namespace) ? CHESTS.get(path) : null;
    }
}
