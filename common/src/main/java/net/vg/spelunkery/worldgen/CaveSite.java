package net.vg.spelunkery.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.spelunkery.Spelunkery;

/** Shared helpers for the small cave structures: finding a floor, digging a site level, placing blocks and loot. */
final class CaveSite {
    private CaveSite() {
    }

    static BlockPos at(BlockPos floor, Direction along, int a, Direction across, int b) {
        return floor.relative(along, a).relative(across, b);
    }

    static boolean air(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isAir();
    }

    /** Anything but fluids, block entities and unbreakable blocks may be dug out. */
    static boolean diggable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.getFluidState().isEmpty() && !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0;
    }

    /** Air, or a cave decoration (not a full block, no fluid, no block entity) that may be cleared away. */
    static boolean clearable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (!state.isCollisionShapeFullBlock(level, pos) && state.getFluidState().isEmpty() && !state.hasBlockEntity());
    }

    static boolean solid(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, Direction.UP) && state.getFluidState().isEmpty();
    }

    static boolean fluid(WorldGenLevel level, BlockPos pos) {
        return !level.getFluidState(pos).isEmpty();
    }

    static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    /** Digs out the block if it may be dug (keeps fluids, block entities and bedrock). */
    static void dig(WorldGenLevel level, BlockPos pos) {
        if (diggable(level, pos)) set(level, pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    /** Digs out the block unless water or lava touches it, so a clearing never opens a pool or lava lake into the site. */
    static void digDry(WorldGenLevel level, BlockPos pos) {
        if (!diggable(level, pos)) return;
        for (Direction d : Direction.values()) {
            if (fluid(level, pos.relative(d))) return;
        }
        set(level, pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    /** Sets the block where the old one may be dug or is air. */
    static void build(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (air(level, pos) || diggable(level, pos)) set(level, pos, state);
    }

    /** Sets the block only where there is open air over solid ground. */
    static boolean place(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!air(level, pos) || !solid(level, pos.below())) return false;
        set(level, pos, state);
        return true;
    }

    /** The first clearable block above solid ground, scanning down from the origin. */
    static BlockPos findFloor(WorldGenLevel level, BlockPos origin, int searchDown) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        for (int i = 0; i < searchDown; i++) {
            if (clearable(level, pos) && solid(level, pos.below())) return pos.immutable();
            pos.move(Direction.DOWN);
        }
        return null;
    }

    /** At least half of the square of radius r is open at the given heights and half stands on ground; no fluid in or around it. */
    static boolean roomy(WorldGenLevel level, BlockPos floor, int r, int height, int fluidMargin) {
        int open = 0, ground = 0, total = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                BlockPos p = floor.offset(dx, 0, dz);
                total++;
                if (solid(level, p.below())) ground++;
                boolean clear = true;
                for (int y = 0; y < height && clear; y++) clear = clearable(level, p.above(y));
                if (clear) open++;
            }
        }
        if (open < total / 2 || ground < total / 2) return false;
        int m = r + fluidMargin;
        for (int dx = -m; dx <= m; dx++) {
            for (int dz = -m; dz <= m; dz++) {
                for (int y = -3; y <= height + 1; y++) {
                    if (fluid(level, floor.offset(dx, y, dz))) return false;
                }
            }
        }
        return true;
    }

    static void setLoot(WorldGenLevel level, RandomSource random, BlockPos chest, String table) {
        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, random, chest, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Spelunkery.id(table)));
    }

    /** Suspicious sand or gravel that a brush turns into an item from the given archaeology table. */
    static void suspicious(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState state, String table) {
        if (!net.vg.spelunkery.config.SpelunkeryConfig.archaeology) return;
        set(level, pos, state);
        if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.BrushableBlockEntity brushable) {
            brushable.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Spelunkery.id(table)), random.nextLong());
        }
    }

    static Direction randomHorizontal(RandomSource random) {
        return Direction.from2DDataValue(random.nextInt(4));
    }

    /** Twelve radius multipliers round the circle, so a cleared outline wobbles like a real cave instead of a circle. */
    private static float[] wobble(RandomSource random) {
        float[] w = new float[12];
        for (int i = 0; i < w.length; i++) w[i] = 0.8F + random.nextFloat() * 0.4F;
        return w;
    }

    private static double edge(float[] w, int dx, int dz) {
        double t = (Math.atan2(dz, dx) / (2 * Math.PI) + 1.0) % 1.0 * w.length;
        int i = (int) t;
        double f = t - i;
        return w[i % w.length] * (1 - f) + w[(i + 1) % w.length] * f;
    }

    /**
     * Clears an uneven dome of cave around the site: tallest in the middle, falling away to a wobbly edge, so the space
     * blends into the cave. Only rock in the way is dug; fluids, block entities and anything outside the dome are left.
     */
    static void clearDome(WorldGenLevel level, BlockPos floor, RandomSource random, float radius, int height) {
        float[] w = wobble(random);
        int r = (int) Math.ceil(radius * 1.2F);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) / (radius * edge(w, dx, dz));
                if (d > 1) continue;
                int h = (int) Math.round(height * Math.sqrt(1 - d * d)) + random.nextInt(2);
                for (int y = 0; y < h; y++) digDry(level, floor.offset(dx, y, dz));
            }
        }
    }

    /**
     * Fills the gaps under the structure down to the ground with the local ground block, and around it a skirt that steps
     * down one block per block out, so the structure sits on a natural mound instead of stilts or a hole.
     */
    static void foundation(WorldGenLevel level, BlockPos floor, float radius, int skirt, BlockState ground) {
        foundation(level, floor, radius, skirt, ground, ground);
    }

    /** As above, with a different block (grass, say) for the top of each filled column. */
    static void foundation(WorldGenLevel level, BlockPos floor, float radius, int skirt, BlockState ground, BlockState top) {
        int r = (int) Math.ceil(radius) + skirt;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + skirt) continue;
                int start = d <= radius ? -1 : -1 - (int) Math.ceil(d - radius);
                for (int y = start; y > start - 10; y--) {
                    BlockPos p = floor.offset(dx, y, dz);
                    if (solid(level, p) || fluid(level, p) || level.getBlockState(p).hasBlockEntity()) break;
                    set(level, p, y == start && level.getBlockState(p.above()).isAir() ? top : ground);
                }
            }
        }
    }

    /** The most common natural ground block under the site, to build foundations from. */
    static BlockState groundNear(WorldGenLevel level, BlockPos floor, int r) {
        java.util.Map<BlockState, Integer> counts = new java.util.HashMap<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int y = -1; y >= -3; y--) {
                    BlockPos p = floor.offset(dx, y, dz);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir() || !solid(level, p)) continue;
                    if (state.isCollisionShapeFullBlock(level, p) && !state.hasBlockEntity()) counts.merge(state, 1, Integer::sum);
                    break;
                }
            }
        }
        BlockState best = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        int most = 0;
        for (java.util.Map.Entry<BlockState, Integer> e : counts.entrySet()) {
            if (e.getValue() > most) { most = e.getValue(); best = e.getKey(); }
        }
        return best;
    }

    /** At most this share of the dome is rock, so the structure goes where the cave is already open. */
    static boolean mostlyOpen(WorldGenLevel level, BlockPos floor, float radius, int height, float maxRock) {
        int rock = 0, total = 0;
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) / radius;
                if (d > 1) continue;
                int h = (int) Math.round(height * Math.sqrt(1 - d * d));
                for (int y = 0; y < h; y++) {
                    total++;
                    if (!clearable(level, floor.offset(dx, y, dz))) rock++;
                }
            }
        }
        return rock <= total * maxRock;
    }

    /**
     * No other structure nearby: no chest, barrel, campfire or other block entity within r blocks, so two structures never
     * build into each other (the later one would dig away the ground and leave the first one's furniture floating).
     */
    static boolean clearOfOthers(WorldGenLevel level, BlockPos floor, int r, int below, int above) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int y = -below; y <= above; y++) {
                    if (level.getBlockState(floor.offset(dx, y, dz)).hasBlockEntity()) return false;
                }
            }
        }
        return true;
    }
}

