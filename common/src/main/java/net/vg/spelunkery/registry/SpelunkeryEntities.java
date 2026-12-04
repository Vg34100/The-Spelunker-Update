package net.vg.spelunkery.registry;

import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.entity.GlowcapSnail;

public final class SpelunkeryEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Spelunkery.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<GlowcapSnail>> GLOWCAP_SNAIL = ENTITY_TYPES.register("glowcap_snail",
            () -> EntityType.Builder.<GlowcapSnail>of(GlowcapSnail::new, MobCategory.AMBIENT)
                    .sized(0.5F, 0.55F)
                    .clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Spelunkery.id("glowcap_snail"))));

    public static final RegistrySupplier<EntityType<GlowcapSnail>> GLOWCAP_SNAIL_TIDY = variant("glowcap_snail_tidy", 0.4F, 0.45F);
    public static final RegistrySupplier<EntityType<GlowcapSnail>> GLOWCAP_SNAIL_COILED = variant("glowcap_snail_coiled", 0.4F, 0.6F);
    public static final RegistrySupplier<EntityType<GlowcapSnail>> GLOWCAP_SNAIL_PEBBLE = variant("glowcap_snail_pebble", 0.3F, 0.35F);

    private static RegistrySupplier<EntityType<GlowcapSnail>> variant(String name, float width, float height) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<GlowcapSnail>of(GlowcapSnail::new, MobCategory.AMBIENT)
                .sized(width, height)
                .clientTrackingRange(8)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, Spelunkery.id(name))));
    }

    private SpelunkeryEntities() {
    }

    public static void init() {
        ENTITY_TYPES.register();
        EntityAttributeRegistry.register(GLOWCAP_SNAIL, GlowcapSnail::createAttributes);
        EntityAttributeRegistry.register(GLOWCAP_SNAIL_TIDY, GlowcapSnail::createAttributes);
        EntityAttributeRegistry.register(GLOWCAP_SNAIL_COILED, GlowcapSnail::createAttributes);
        EntityAttributeRegistry.register(GLOWCAP_SNAIL_PEBBLE, GlowcapSnail::createAttributes);
    }
}
