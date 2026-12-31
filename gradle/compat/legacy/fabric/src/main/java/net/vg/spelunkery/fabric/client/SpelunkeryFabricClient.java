package net.vg.spelunkery.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.object.builder.v1.client.model.FabricModelPredicateProviderRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.vg.spelunkery.client.SpelunkeryClient;
import net.vg.spelunkery.client.TopazPulseRenderer;
import net.vg.spelunkery.item.MinerHelmetGem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import net.vg.spelunkery.registry.SpelunkeryBlocks;
import net.vg.spelunkery.registry.SpelunkeryItems;

public final class SpelunkeryFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SpelunkeryClient.init();
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                SpelunkeryBlocks.BRONZE_BARS.get(),
                SpelunkeryBlocks.BRONZE_DOOR.get(),
                SpelunkeryBlocks.BRONZE_TRAPDOOR.get(),
                SpelunkeryBlocks.BRONZE_CHAIN.get(),
                SpelunkeryBlocks.BRONZE_LANTERN.get(),
                SpelunkeryBlocks.ROPE.get(),
                SpelunkeryBlocks.SCORCHED_DRIPSTONE.get(),
                SpelunkeryBlocks.GLOWCAP.get(),
                SpelunkeryBlocks.PEWTER_CANDLESTICK.get(),
                SpelunkeryBlocks.PEWTER_PLATE.get(),
                SpelunkeryBlocks.SMALL_RUBY_BUD.get(),
                SpelunkeryBlocks.MEDIUM_RUBY_BUD.get(),
                SpelunkeryBlocks.LARGE_RUBY_BUD.get(),
                SpelunkeryBlocks.SMALL_SAPPHIRE_BUD.get(),
                SpelunkeryBlocks.MEDIUM_SAPPHIRE_BUD.get(),
                SpelunkeryBlocks.LARGE_SAPPHIRE_BUD.get(),
                SpelunkeryBlocks.SMALL_TOPAZ_BUD.get(),
                SpelunkeryBlocks.MEDIUM_TOPAZ_BUD.get(),
                SpelunkeryBlocks.LARGE_TOPAZ_BUD.get(),
                SpelunkeryBlocks.RUBY_CLUSTER.get(),
                SpelunkeryBlocks.SAPPHIRE_CLUSTER.get(),
                SpelunkeryBlocks.TOPAZ_CLUSTER.get()
        );
        // Crystal textures are partly see-through glass.
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.translucent(),
                SpelunkeryBlocks.BLUE_CRYSTAL.get(),
                SpelunkeryBlocks.GREEN_CRYSTAL.get(),
                SpelunkeryBlocks.RED_CRYSTAL.get(),
                SpelunkeryBlocks.YELLOW_CRYSTAL.get()
        );
        FabricModelPredicateProviderRegistry.register(
                SpelunkeryItems.ELECTRUM_BOW.get(),
                ResourceLocation.withDefaultNamespace("pull"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                        ? (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F
                        : 0.0F
        );
        FabricModelPredicateProviderRegistry.register(
                SpelunkeryItems.ELECTRUM_BOW.get(),
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        FabricModelPredicateProviderRegistry.register(
                SpelunkeryItems.BRONZE_SHIELD.get(),
                ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        registerMinerHelmetPredicate("ruby", MinerHelmetGem.RUBY);
        registerMinerHelmetPredicate("sapphire", MinerHelmetGem.SAPPHIRE);
        registerMinerHelmetPredicate("topaz", MinerHelmetGem.TOPAZ);
        registerMinerHelmetPredicate("amethyst", MinerHelmetGem.AMETHYST);
        registerMinerHelmetPredicate("emerald", MinerHelmetGem.EMERALD);
        registerMinerHelmetPredicate("diamond", MinerHelmetGem.DIAMOND);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> TopazPulseRenderer.render(context.matrixStack(), context.consumers(), context.camera()));
    }

    private static void registerMinerHelmetPredicate(String name, MinerHelmetGem gem) {
        FabricModelPredicateProviderRegistry.register(
                SpelunkeryItems.MINERS_HELMET.get(),
                ResourceLocation.fromNamespaceAndPath("spelunkery", name),
                (stack, level, entity, seed) -> MinerHelmetHelper.gemPredicate(stack, gem)
        );
    }
}
