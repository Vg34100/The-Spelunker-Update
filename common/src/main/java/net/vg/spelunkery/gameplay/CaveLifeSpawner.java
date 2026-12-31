package net.vg.spelunkery.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.registry.SpelunkeryEntities;

/**
 * Spawns the small cave critters (snails, beetles, crabs, moths) with their own limit, so they no longer
 * compete with bats for the vanilla ambient cap. Runs from the per-player tick.
 */
public final class CaveLifeSpawner {
    /** Critters kept around each player. */
    private static final int CAP_DEFAULT = 10;
    private static final double COUNT_RADIUS = 48.0D;
    private static final int INTERVAL_DEFAULT = 100;

    private static final ResourceKey<Biome> FUNGAL = biome("fungal_grottos");
    private static final ResourceKey<Biome> MAGMA = biome("magma_vaults");
    private static final ResourceKey<Biome> CRYSTAL = biome("crystal_caverns");
    private static final ResourceKey<Biome> MARBLE = biome("marble_caves");

    private CaveLifeSpawner() {
    }

    private static ResourceKey<Biome> biome(String name) {
        return ResourceKey.create(Registries.BIOME, Spelunkery.id(name));
    }

    public static boolean isCritter(EntityType<?> type) {
        return type == SpelunkeryEntities.GLOWCAP_SNAIL.get() || type == SpelunkeryEntities.CINDER_BEETLE.get()
                || type == SpelunkeryEntities.PRISM_CRAB.get() || type == SpelunkeryEntities.LUMEN_MOTH.get();
    }

    public static void tick(Player player) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator() || !net.vg.spelunkery.config.SpelunkeryConfig.caveLifeSpawning
                || (player.tickCount + player.getId()) % net.vg.spelunkery.config.SpelunkeryConfig.caveLifeInterval != 0) {
            return;
        }
        if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        int nearby = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(COUNT_RADIUS), mob -> isCritter(mob.getType())).size();
        final int CAP = net.vg.spelunkery.config.SpelunkeryConfig.caveLifeCap;
        if (nearby >= CAP) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 4; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 16.0D + random.nextDouble() * 24.0D;
            BlockPos column = BlockPos.containing(player.getX() + Math.cos(angle) * distance, player.getY() + random.nextInt(25) - 12, player.getZ() + Math.sin(angle) * distance);
            EntityType<? extends Mob> type = pick(level.getBiome(column), random);
            if (type == null) {
                continue;
            }
            boolean flying = type == SpelunkeryEntities.LUMEN_MOTH.get();
            BlockPos spot = findSpot(level, column, flying);
            if (spot == null) {
                continue;
            }
            int group = 1 + random.nextInt(flying ? 2 : 3);
            for (int i = 0; i < group && nearby < CAP; i++) {
                BlockPos at = i == 0 ? spot : findSpot(level, spot.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2), flying);
                if (at != null && type.spawn(level, at, EntitySpawnReason.NATURAL) != null) {
                    nearby++;
                }
            }
            return;
        }
    }

    private static EntityType<? extends Mob> pick(Holder<Biome> biome, RandomSource random) {
        if (biome.is(FUNGAL)) {
            return random.nextInt(3) == 0 ? SpelunkeryEntities.LUMEN_MOTH.get() : SpelunkeryEntities.GLOWCAP_SNAIL.get();
        }
        if (biome.is(MAGMA)) {
            return SpelunkeryEntities.CINDER_BEETLE.get();
        }
        if (biome.is(CRYSTAL)) {
            return SpelunkeryEntities.PRISM_CRAB.get();
        }
        if (biome.is(MARBLE)) {
            return SpelunkeryEntities.LUMEN_MOTH.get();
        }
        return null;
    }

    /** Finds open air over solid ground near the column (moths take any open air with room around it). */
    private static BlockPos findSpot(ServerLevel level, BlockPos start, boolean flying) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < 10; i++) {
            BlockState here = level.getBlockState(pos);
            BlockState below = level.getBlockState(pos.below());
            boolean open = here.getCollisionShape(level, pos).isEmpty() && here.getFluidState().isEmpty()
                    && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
            if (open && below.isFaceSturdy(level, pos.below(), Direction.UP)) {
                return flying ? pos.above().immutable() : pos.immutable();
            }
            pos.move(Direction.DOWN);
        }
        return null;
    }
}
