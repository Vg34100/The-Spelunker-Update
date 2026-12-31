package net.vg.spelunkery.gameplay;

import dev.architectury.registry.level.entity.trade.TradeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.vg.spelunkery.config.SpelunkeryConfig;

/**
 * Villager trades before 26.1, where trades are code. 26.1+ has the same trades as data in
 * data/spelunkery/villager_trade and data/minecraft/tags/villager_trade. Keep both lists in step.
 */
public final class SpelunkeryTrades {
    private SpelunkeryTrades() {
    }

    public static void init() {
        if (!SpelunkeryConfig.villagerTrades) {
            return;
        }
        trade(VillagerProfession.ARMORER, 2, "spelunkery:raw_tin", 6, "minecraft:emerald", 1, 16, 10, 0.05F);
        trade(VillagerProfession.ARMORER, 3, "minecraft:emerald", 4, "spelunkery:bronze_helmet", 1, 12, 10, 0.2F);
        trade(VillagerProfession.ARMORER, 3, "minecraft:emerald", 7, "spelunkery:bronze_chestplate", 1, 12, 10, 0.2F);
        trade(VillagerProfession.ARMORER, 4, "spelunkery:raw_nickel", 4, "minecraft:emerald", 1, 12, 15, 0.05F);
        trade(VillagerProfession.ARMORER, 4, "minecraft:emerald", 7, "spelunkery:invar_boots", 1, 12, 15, 0.2F);
        trade(VillagerProfession.ARMORER, 4, "minecraft:emerald", 12, "spelunkery:invar_chestplate", 1, 12, 15, 0.2F);
        trade(VillagerProfession.TOOLSMITH, 2, "spelunkery:raw_silver", 4, "minecraft:emerald", 1, 12, 10, 0.05F);
        trade(VillagerProfession.TOOLSMITH, 3, "minecraft:emerald", 5, "spelunkery:bronze_pickaxe", 1, 12, 10, 0.2F);
        trade(VillagerProfession.TOOLSMITH, 3, "minecraft:emerald", 4, "spelunkery:bronze_axe", 1, 12, 10, 0.2F);
        trade(VillagerProfession.TOOLSMITH, 4, "minecraft:emerald", 10, "spelunkery:invar_pickaxe", 1, 12, 15, 0.2F);
        trade(VillagerProfession.MASON, 2, "minecraft:emerald", 1, "spelunkery:polished_marble", 4, 16, 10, 0.05F);
        trade(VillagerProfession.MASON, 3, "minecraft:emerald", 1, "spelunkery:marble_bricks", 4, 16, 20, 0.05F);
        trade(VillagerProfession.MASON, 4, "minecraft:emerald", 1, "spelunkery:prismatic_bricks", 4, 16, 15, 0.05F);
        trade(VillagerProfession.CLERIC, 2, "spelunkery:glow_mucus", 4, "minecraft:emerald", 1, 12, 10, 0.05F);
        trade(VillagerProfession.CLERIC, 4, "minecraft:emerald", 6, "spelunkery:dangersense_tonic", 1, 12, 15, 0.05F);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(Identifier.parse(id));
    }

    private static void trade(VillagerProfession profession, int level, String wants, int wantsCount, String gives, int givesCount, int maxUses, int xp, float priceMultiplier) {
        TradeRegistry.registerVillagerTrade(profession, level, (trader, random) ->
                new MerchantOffer(new ItemCost(item(wants), wantsCount), new ItemStack(item(gives), givesCount), maxUses, xp, priceMultiplier));
    }
}
