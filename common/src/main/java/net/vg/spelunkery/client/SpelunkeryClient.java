package net.vg.spelunkery.client;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import dev.architectury.registry.client.gui.MenuScreenRegistry;
import net.vg.spelunkery.client.model.CaveMobModels;
import net.vg.spelunkery.client.model.GlowcapSnailModel;
import net.vg.spelunkery.client.screen.FoundryScreen;
import net.vg.spelunkery.registry.SpelunkeryEntities;
import net.vg.spelunkery.registry.SpelunkeryMenuTypes;

public final class SpelunkeryClient {
    private SpelunkeryClient() {
    }

    /** Where entity renderers get registered (Architectury on Fabric, the renderer event on NeoForge/Forge). */
    public interface RendererSink {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    /** Fabric entry point; NeoForge and Forge call the two register methods from their own client events. */
    public static void init() {
        MenuScreenRegistry.registerScreenFactory(SpelunkeryMenuTypes.FOUNDRY.get(), FoundryScreen::new);
        registerCaveLifeLayers((layer, definition) -> EntityModelLayerRegistry.register(layer, definition));
        registerCaveLifeRenderers(new RendererSink() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register(() -> type, provider);
            }
        });
    }

    public static void registerCaveLifeLayers(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> layers) {
        layers.accept(GlowcapSnailModel.LAYER, GlowcapSnailModel::createBodyLayer);
        layers.accept(GlowcapSnailModel.LAYER_TIDY, GlowcapSnailModel::createTidyLayer);
        layers.accept(GlowcapSnailModel.LAYER_COILED, GlowcapSnailModel::createCoiledLayer);
        layers.accept(GlowcapSnailModel.LAYER_PEBBLE, GlowcapSnailModel::createPebbleLayer);
        layers.accept(CaveMobModels.CINDER_BEETLE, CaveMobModels::createCinderBeetleLayer);
        layers.accept(CaveMobModels.PRISM_CRAB, CaveMobModels::createPrismCrabLayer);
        layers.accept(CaveMobModels.CAVE_OLM, CaveMobModels::createCaveOlmLayer);
        layers.accept(CaveMobModels.LUMEN_MOTH, CaveMobModels::createLumenMothLayer);
        layers.accept(CaveMobModels.GLOOMCRAWLER, CaveMobModels::createGloomcrawlerLayer);
    }

    public static void registerCaveLifeRenderers(RendererSink renderers) {
        renderers.register(SpelunkeryEntities.GLOWCAP_SNAIL.get(), GlowcapSnailRenderer::new);
        renderers.register(SpelunkeryEntities.CINDER_BEETLE.get(), ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.CinderBeetle(ctx.bakeLayer(CaveMobModels.CINDER_BEETLE)), "cinder_beetle", 0.4F, true));
        renderers.register(SpelunkeryEntities.PRISM_CRAB.get(), ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.PrismCrab(ctx.bakeLayer(CaveMobModels.PRISM_CRAB)), "prism_crab", 0.35F, true));
        renderers.register(SpelunkeryEntities.CAVE_OLM.get(), ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.CaveOlm(ctx.bakeLayer(CaveMobModels.CAVE_OLM)), "cave_olm", 0.3F, false));
        renderers.register(SpelunkeryEntities.LUMEN_MOTH.get(), ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.LumenMoth(ctx.bakeLayer(CaveMobModels.LUMEN_MOTH)), "lumen_moth", 0.2F, true));
        renderers.register(SpelunkeryEntities.GLOOMCRAWLER.get(), ctx -> new CaveMobRenderer<>(ctx, new CaveMobModels.Gloomcrawler(ctx.bakeLayer(CaveMobModels.GLOOMCRAWLER)), "gloomcrawler", 0.5F, true));
        renderers.register(SpelunkeryEntities.LOST_MINER.get(), LostMinerRenderer::new);
    }
}
