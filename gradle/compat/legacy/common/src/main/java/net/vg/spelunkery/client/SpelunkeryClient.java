package net.vg.spelunkery.client;

import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.menu.MenuRegistry;
import net.vg.spelunkery.client.model.CaveMobModels;
import net.vg.spelunkery.client.model.GlowcapSnailModel;
import net.vg.spelunkery.registry.SpelunkeryEntities;
import net.vg.spelunkery.client.screen.FoundryScreen;
import net.vg.spelunkery.registry.SpelunkeryMenuTypes;

public final class SpelunkeryClient {
    private SpelunkeryClient() {
    }

    public static void init() {
        MenuRegistry.registerScreenFactory(SpelunkeryMenuTypes.FOUNDRY.get(), FoundryScreen::new);
        registerCaveLife();
    }

    private static void registerCaveLife() {
        EntityModelLayerRegistry.register(GlowcapSnailModel.LAYER, GlowcapSnailModel::createBodyLayer);
        EntityModelLayerRegistry.register(GlowcapSnailModel.LAYER_TIDY, GlowcapSnailModel::createTidyLayer);
        EntityModelLayerRegistry.register(GlowcapSnailModel.LAYER_COILED, GlowcapSnailModel::createCoiledLayer);
        EntityModelLayerRegistry.register(GlowcapSnailModel.LAYER_PEBBLE, GlowcapSnailModel::createPebbleLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.GLOWCAP_SNAIL, GlowcapSnailRenderer::new);
        EntityModelLayerRegistry.register(CaveMobModels.CINDER_BEETLE, CaveMobModels::createCinderBeetleLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.CINDER_BEETLE, ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.CinderBeetle<>(ctx.bakeLayer(CaveMobModels.CINDER_BEETLE)), "cinder_beetle", 0.4F, true));
        EntityModelLayerRegistry.register(CaveMobModels.PRISM_CRAB, CaveMobModels::createPrismCrabLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.PRISM_CRAB, ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.PrismCrab<>(ctx.bakeLayer(CaveMobModels.PRISM_CRAB)), "prism_crab", 0.35F, true));
        EntityModelLayerRegistry.register(CaveMobModels.CAVE_OLM, CaveMobModels::createCaveOlmLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.CAVE_OLM, ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.CaveOlm<>(ctx.bakeLayer(CaveMobModels.CAVE_OLM)), "cave_olm", 0.3F, false));
        EntityModelLayerRegistry.register(CaveMobModels.LUMEN_MOTH, CaveMobModels::createLumenMothLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.LUMEN_MOTH, ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.LumenMoth<>(ctx.bakeLayer(CaveMobModels.LUMEN_MOTH)), "lumen_moth", 0.2F, true));
        EntityModelLayerRegistry.register(CaveMobModels.GLOOMCRAWLER, CaveMobModels::createGloomcrawlerLayer);
        EntityRendererRegistry.register(SpelunkeryEntities.GLOOMCRAWLER, ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.Gloomcrawler<>(ctx.bakeLayer(CaveMobModels.GLOOMCRAWLER)), "gloomcrawler", 0.5F, true));
        EntityRendererRegistry.register(SpelunkeryEntities.LOST_MINER, LostMinerRenderer::new);
    }
}
