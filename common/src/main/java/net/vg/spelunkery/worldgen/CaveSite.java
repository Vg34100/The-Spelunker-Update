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

    static Direction randomHorizontal(RandomSource random) {
        return Direction.from2DDataValue(random.nextInt(4));
    }
}
