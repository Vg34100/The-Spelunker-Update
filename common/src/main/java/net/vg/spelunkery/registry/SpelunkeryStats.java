package net.vg.spelunkery.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.vg.spelunkery.Spelunkery;

/** Custom statistics in the vanilla General tab, awarded the way vanilla awards its block ones. */
public final class SpelunkeryStats {
    public static final DeferredRegister<Identifier> STATS = DeferredRegister.create(Spelunkery.MOD_ID, Registries.CUSTOM_STAT);

    /** Opening a foundry, like minecraft:interact_with_blast_furnace. */
    public static final RegistrySupplier<Identifier> INTERACT_WITH_FOUNDRY = stat("interact_with_foundry");
    /** Pouring lava or melting an ember into a crucible, like minecraft:fill_cauldron. */
    public static final RegistrySupplier<Identifier> FILL_CRUCIBLE = stat("fill_crucible");
    /** Bucketing lava back out of a crucible, like minecraft:use_cauldron. */
    public static final RegistrySupplier<Identifier> USE_CRUCIBLE = stat("use_crucible");

    private SpelunkeryStats() {
    }

    private static RegistrySupplier<Identifier> stat(String name) {
        RegistrySupplier<Identifier> stat = STATS.register(name, () -> Spelunkery.id(name));
        // The stat object needs its registry entry first; vanilla creates it right after registering too.
        stat.listen(id -> Stats.CUSTOM.get(id, StatFormatter.DEFAULT));
        return stat;
    }

    public static void init() {
        STATS.register();
    }

    public static void award(Player player, RegistrySupplier<Identifier> stat) {
        if (player != null && !player.level().isClientSide()) {
            player.awardStat(stat.get());
        }
    }

    /** Items taken out of a foundry count as crafted, like items taken out of a furnace. */
    public static void crafted(Player player, Item item, int count) {
        if (player != null && count > 0 && !player.level().isClientSide()) {
            player.awardStat(Stats.ITEM_CRAFTED.get(item), count);
        }
    }

    /** Using a tool-like item (lens, compass, torch launcher), like minecraft:used for a spyglass. */
    public static void used(Player player, Item item) {
        if (player != null && !player.level().isClientSide()) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }
}
