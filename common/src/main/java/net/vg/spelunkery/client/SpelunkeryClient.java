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
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.GLOWCAP_SNAIL_TIDY, ctx -> new GlowcapSnailRenderer(ctx, net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_TIDY, "glowcap_snail_tidy", 0.25F));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_COILED, net.vg.spelunkery.client.model.GlowcapSnailModel::createCoiledLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.GLOWCAP_SNAIL_COILED, ctx -> new GlowcapSnailRenderer(ctx, net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_COILED, "glowcap_snail_coiled", 0.25F));
        dev.architectury.registry.client.level.entity.EntityModelLayerRegistry.register(net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_PEBBLE, net.vg.spelunkery.client.model.GlowcapSnailModel::createPebbleLayer);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(net.vg.spelunkery.registry.SpelunkeryEntities.GLOWCAP_SNAIL_PEBBLE, ctx -> new GlowcapSnailRenderer(ctx, net.vg.spelunkery.client.model.GlowcapSnailModel.LAYER_PEBBLE, "glowcap_snail_pebble", 0.18F));
    }
}
