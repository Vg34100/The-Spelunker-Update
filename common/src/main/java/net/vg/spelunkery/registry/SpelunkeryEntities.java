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

    private SpelunkeryEntities() {
    }

    public static void init() {
        ENTITY_TYPES.register();
        EntityAttributeRegistry.register(GLOWCAP_SNAIL, GlowcapSnail::createAttributes);
    }
}
