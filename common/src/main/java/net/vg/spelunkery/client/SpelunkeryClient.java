package net.vg.spelunkery.client;

import dev.architectury.registry.client.gui.MenuScreenRegistry;
import net.vg.spelunkery.client.screen.FoundryScreen;
import net.vg.spelunkery.registry.SpelunkeryMenuTypes;

public final class SpelunkeryClient {
    private SpelunkeryClient() {
    }

    public static void init() {
        MenuScreenRegistry.registerScreenFactory(SpelunkeryMenuTypes.FOUNDRY.get(), FoundryScreen::new);
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER, net.vg.spelunkery.client.model.GlowcapSnailModel::createBodyLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.GLOWCAP_SNAIL, GlowcapSnailRenderer::new);
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_TIDY, net.vg.spelunkery.client.model.GlowcapSnailModel::createTidyLayer);
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_COILED, net.vg.spelunkery.client.model.GlowcapSnailModel::createCoiledLayer);
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_PEBBLE, net.vg.spelunkery.client.model.GlowcapSnailModel::createPebbleLayer);
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.CaveMobModels.CINDER_BEETLE, net.vg.spelunkery.client.model.CaveMobModels::createCinderBeetleLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.CINDER_BEETLE, ctx -> new CaveMobRenderer<>(ctx, new net.vg.spelunkery.client.model.CaveMobModels.CinderBeetle(ctx.bakeLayer(net.vg.spelunkery.client.model.CaveMobModels.CINDER_BEETLE)), "cinder_beetle", 0.4F, true));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.CaveMobModels.PRISM_CRAB, net.vg.spelunkery.client.model.CaveMobModels::createPrismCrabLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.PRISM_CRAB, ctx -> new CaveMobRenderer<>(ctx, new net.vg.spelunkery.client.model.CaveMobModels.PrismCrab(ctx.bakeLayer(net.vg.spelunkery.client.model.CaveMobModels.PRISM_CRAB)), "prism_crab", 0.35F, true));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.CaveMobModels.CAVE_OLM, net.vg.spelunkery.client.model.CaveMobModels::createCaveOlmLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.CAVE_OLM, ctx -> new CaveMobRenderer<>(ctx, new net.vg.spelunkery.client.model.CaveMobModels.CaveOlm(ctx.bakeLayer(net.vg.spelunkery.client.model.CaveMobModels.CAVE_OLM)), "cave_olm", 0.3F, false));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.CaveMobModels.LUMEN_MOTH, net.vg.spelunkery.client.model.CaveMobModels::createLumenMothLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.LUMEN_MOTH, ctx -> new CaveMobRenderer<>(ctx, new net.vg.spelunkery.client.model.CaveMobModels.LumenMoth(ctx.bakeLayer(net.vg.spelunkery.client.model.CaveMobModels.LUMEN_MOTH)), "lumen_moth", 0.2F, true));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.CaveMobModels.GLOOMCRAWLER, net.vg.spelunkery.client.model.CaveMobModels::createGloomcrawlerLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.GLOOMCRAWLER, ctx -> new CaveMobRenderer<>(ctx, new net.vg.spelunkery.client.model.CaveMobModels.Gloomcrawler(ctx.bakeLayer(net.vg.spelunkery.client.model.CaveMobModels.GLOOMCRAWLER)), "gloomcrawler", 0.5F, true));
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.LOST_MINER, LostMinerRenderer::new);
    }
}
