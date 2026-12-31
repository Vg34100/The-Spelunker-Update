package net.vg.spelunkery.neoforge.client;

import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.client.screen.FoundryScreen;
import net.vg.spelunkery.item.MinerHelmetGem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import net.vg.spelunkery.registry.SpelunkeryBlocks;
import net.vg.spelunkery.registry.SpelunkeryItems;
import net.vg.spelunkery.registry.SpelunkeryMenuTypes;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.lang.reflect.Method;

@EventBusSubscriber(modid = Spelunkery.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SpelunkeryNeoForgeClient {
    private SpelunkeryNeoForgeClient() {
    }

    @SubscribeEvent
    public static void onRegisterLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        net.vg.spelunkery.client.SpelunkeryClient.registerCaveLifeLayers(event::registerLayerDefinition);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        net.vg.spelunkery.client.SpelunkeryClient.registerCaveLifeRenderers(new net.vg.spelunkery.client.SpelunkeryClient.RendererSink() {
            @Override
            public <T extends net.minecraft.world.entity.Entity> void register(net.minecraft.world.entity.EntityType<? extends T> type, net.minecraft.client.renderer.entity.EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        });
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        net.neoforged.fml.ModList.get().getModContainerById(Spelunkery.MOD_ID).orElseThrow()
                .registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                        (container, parent) -> new net.vg.spelunkery.client.config.SpelunkeryConfigScreen(parent));
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BRONZE_BARS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BRONZE_DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BRONZE_TRAPDOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BRONZE_CHAIN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BRONZE_LANTERN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.ROPE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.BLUE_CRYSTAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.GREEN_CRYSTAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.RED_CRYSTAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.YELLOW_CRYSTAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.SCORCHED_DRIPSTONE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.GLOWCAP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.PEWTER_CANDLESTICK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.PEWTER_PLATE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.SMALL_RUBY_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.MEDIUM_RUBY_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.LARGE_RUBY_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.SMALL_SAPPHIRE_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.MEDIUM_SAPPHIRE_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.LARGE_SAPPHIRE_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.SMALL_TOPAZ_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.MEDIUM_TOPAZ_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.LARGE_TOPAZ_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.RUBY_CLUSTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.SAPPHIRE_CLUSTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(SpelunkeryBlocks.TOPAZ_CLUSTER.get(), RenderType.cutout());
            registerBowPredicates();
            registerShieldPredicates();
            registerMinerHelmetPredicates();
        });
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(SpelunkeryMenuTypes.FOUNDRY.get(), FoundryScreen::new);
    }

    private static void registerBowPredicates() {
        registerPredicate(
                SpelunkeryItems.ELECTRUM_BOW.get(),
                ResourceLocation.withDefaultNamespace("pull"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                        ? (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F
                        : 0.0F
        );
        registerPredicate(
                SpelunkeryItems.ELECTRUM_BOW.get(),
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
    }

    private static void registerShieldPredicates() {
        registerPredicate(
                SpelunkeryItems.BRONZE_SHIELD.get(),
                ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
    }

    private static void registerMinerHelmetPredicates() {
        registerMinerHelmetPredicate("ruby", MinerHelmetGem.RUBY);
        registerMinerHelmetPredicate("sapphire", MinerHelmetGem.SAPPHIRE);
        registerMinerHelmetPredicate("topaz", MinerHelmetGem.TOPAZ);
        registerMinerHelmetPredicate("amethyst", MinerHelmetGem.AMETHYST);
        registerMinerHelmetPredicate("emerald", MinerHelmetGem.EMERALD);
        registerMinerHelmetPredicate("diamond", MinerHelmetGem.DIAMOND);
    }

    private static void registerMinerHelmetPredicate(String name, MinerHelmetGem gem) {
        registerPredicate(
                SpelunkeryItems.MINERS_HELMET.get(),
                ResourceLocation.fromNamespaceAndPath("spelunkery", name),
                (stack, level, entity, seed) -> MinerHelmetHelper.gemPredicate(stack, gem)
        );
    }

    private static void registerPredicate(Item item, ResourceLocation id, ClampedItemPropertyFunction function) {
        try {
            Method register = ItemProperties.class.getDeclaredMethod("register", Item.class, ResourceLocation.class, ClampedItemPropertyFunction.class);
            register.setAccessible(true);
            register.invoke(null, item, id, function);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException("Failed to register item property " + id, exception);
        }
    }

}
