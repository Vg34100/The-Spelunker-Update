package net.vg.spelunkery.fabric;

import net.vg.spelunkery.Spelunkery;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.vg.spelunkery.gameplay.SpelunkeryGameplayHelper;
import net.vg.spelunkery.gameplay.SpelunkeryLoot;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import net.vg.spelunkery.item.BronzeShieldItem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import net.vg.spelunkery.registry.SpelunkeryCreativeTabs;
import net.vg.spelunkery.registry.SpelunkeryItems;
import net.vg.spelunkery.worldgen.SpelunkeryWorldgen;

public final class SpelunkeryFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Spelunkery.init();
        registerVanillaCreativeTabs();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ArmorUpgradeHelper.updateEquippedArmorEffects(player);
                MinerHelmetHelper.updateEquippedHelmet(player);
                SpelunkeryGameplayHelper.updatePlayerEffects(player);
            }
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                MinerHelmetHelper.onBlockMined(serverPlayer, pos, state);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (!blocked) {
                return;
            }

            net.minecraft.world.entity.Entity sourceEntity = source.getDirectEntity() != null ? source.getDirectEntity() : source.getEntity();
            if (sourceEntity instanceof net.minecraft.world.entity.LivingEntity attacker) {
                BronzeShieldItem.tryBash(entity, attacker);
            }
        });
        net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key, tableBuilder, lootSource, registries) -> {
            String inject = SpelunkeryLoot.injectFor(key.identifier().getNamespace(), key.identifier().getPath());
            if (inject != null && lootSource.isBuiltin()) {
                tableBuilder.withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool().add(net.minecraft.world.level.storage.loot.entries.NestedLootTable.lootTableReference(
                        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Spelunkery.id(inject)))));
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (SpelunkeryGameplayHelper.shouldDropBatWing(entity)) {
                entity.level().addFreshEntity(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(SpelunkeryItems.BAT_WING.get())));
            }
        });
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.TIN_ORE_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.NICKEL_ORE_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.SILVER_ORE_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.TIN_VEIN_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.NICKEL_VEIN_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                SpelunkeryWorldgen.MARBLE_PATCH_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                SpelunkeryWorldgen.TOPAZ_GEODE_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                SpelunkeryWorldgen.RUBY_POCKET_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                SpelunkeryWorldgen.SAPPHIRE_POCKET_PLACED
        );
    }

    private static void registerVanillaCreativeTabs() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries ->
                SpelunkeryCreativeTabs.addNaturalBlockEntries(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries ->
                SpelunkeryCreativeTabs.addIngredientEntries(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries ->
                SpelunkeryCreativeTabs.addToolsAndUtilityEntries(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries ->
                SpelunkeryCreativeTabs.addCombatEntries(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries ->
                SpelunkeryCreativeTabs.addFoodAndDrinkEntries(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries ->
                SpelunkeryCreativeTabs.addBuildingBlockEntries(entries::accept));
    }
}
