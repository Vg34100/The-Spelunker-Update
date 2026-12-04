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
    }
}
