package net.vg.spelunkery.registry;

import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.level.entity.SpawnPlacementsRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.levelgen.Heightmap;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.entity.CaveOlm;
import net.vg.spelunkery.entity.CinderBeetle;
import net.vg.spelunkery.entity.GlowcapSnail;
import net.vg.spelunkery.entity.Gloomcrawler;
import net.vg.spelunkery.entity.LostMiner;
import net.vg.spelunkery.entity.LumenMoth;
import net.vg.spelunkery.entity.PrismCrab;

public final class SpelunkeryEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Spelunkery.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<GlowcapSnail>> GLOWCAP_SNAIL = register("glowcap_snail", GlowcapSnail::new, MobCategory.AMBIENT, 0.4F, 0.45F, 8);
    public static final RegistrySupplier<EntityType<CinderBeetle>> CINDER_BEETLE = register("cinder_beetle", CinderBeetle::new, MobCategory.AMBIENT, 0.6F, 0.5F, 8);
    public static final RegistrySupplier<EntityType<PrismCrab>> PRISM_CRAB = register("prism_crab", PrismCrab::new, MobCategory.AMBIENT, 0.6F, 0.45F, 8);
    public static final RegistrySupplier<EntityType<CaveOlm>> CAVE_OLM = register("cave_olm", CaveOlm::new, MobCategory.UNDERGROUND_WATER_CREATURE, 0.5F, 0.3F, 8);
    public static final RegistrySupplier<EntityType<LumenMoth>> LUMEN_MOTH = register("lumen_moth", LumenMoth::new, MobCategory.AMBIENT, 0.45F, 0.4F, 8);
    public static final RegistrySupplier<EntityType<Gloomcrawler>> GLOOMCRAWLER = register("gloomcrawler", Gloomcrawler::new, MobCategory.MONSTER, 0.8F, 0.4F, 8);
    public static final RegistrySupplier<EntityType<LostMiner>> LOST_MINER = register("lost_miner", LostMiner::new, MobCategory.MONSTER, 0.6F, 1.95F, 8);

    private static <T extends Entity> RegistrySupplier<EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int range) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<T>of(factory, category)
                .sized(width, height)
                .clientTrackingRange(range)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, Spelunkery.id(name))));
    }

    private SpelunkeryEntities() {
    }

    public static void init() {
        ENTITY_TYPES.register();
        EntityAttributeRegistry.register(GLOWCAP_SNAIL, GlowcapSnail::createAttributes);
        EntityAttributeRegistry.register(CINDER_BEETLE, CinderBeetle::createAttributes);
        EntityAttributeRegistry.register(PRISM_CRAB, PrismCrab::createAttributes);
        EntityAttributeRegistry.register(CAVE_OLM, CaveOlm::createAttributes);
        EntityAttributeRegistry.register(LUMEN_MOTH, Bat::createAttributes);
        EntityAttributeRegistry.register(GLOOMCRAWLER, Gloomcrawler::createAttributes);
        EntityAttributeRegistry.register(LOST_MINER, Zombie::createAttributes);
        Heightmap.Types ground = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        SpawnPlacementsRegistry.register(GLOWCAP_SNAIL, SpawnPlacementTypes.ON_GROUND, ground, Mob::checkMobSpawnRules);
        SpawnPlacementsRegistry.register(CINDER_BEETLE, SpawnPlacementTypes.ON_GROUND, ground, Mob::checkMobSpawnRules);
        SpawnPlacementsRegistry.register(PRISM_CRAB, SpawnPlacementTypes.ON_GROUND, ground, Mob::checkMobSpawnRules);
        SpawnPlacementsRegistry.register(CAVE_OLM, SpawnPlacementTypes.IN_WATER, ground, GlowSquid::checkGlowSquidSpawnRules);
        SpawnPlacementsRegistry.register(LUMEN_MOTH, SpawnPlacementTypes.ON_GROUND, ground,
                (type, level, reason, pos, random) -> Bat.checkBatSpawnRules(net.minecraft.world.entity.EntityTypes.BAT, level, reason, pos, random));
        SpawnPlacementsRegistry.register(GLOOMCRAWLER, SpawnPlacementTypes.ON_GROUND, ground, Monster::checkMonsterSpawnRules);
        SpawnPlacementsRegistry.register(LOST_MINER, SpawnPlacementTypes.ON_GROUND, ground, Monster::checkMonsterSpawnRules);
    }
}
