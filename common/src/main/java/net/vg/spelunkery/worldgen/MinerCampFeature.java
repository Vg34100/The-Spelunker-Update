package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.block.RopeBlock;
import net.vg.spelunkery.registry.SpelunkeryBlocks;

/**
 * An abandoned miner's camp in a cave clearing that blends into the cave (it clears spikes, dripstone and mushrooms around it): plank ground, two mine supports with cobwebs and a lantern, a broken
 * foundry on its crucible, a cold campfire, a barrel, a supply chest, a rail line that trails off, a cave-in and a rope left hanging.
 */
public class MinerCampFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEARCH_DOWN = 64;
    private static final int COLUMNS = 12;

    public MinerCampFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        // look down a few columns around the origin for a stretch of open tunnel floor
        BlockPos floor = null;
        Direction along = null;
        for (int i = 0; i < COLUMNS && floor == null; i++) {
            BlockPos column = i == 0 ? origin : origin.offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6);
            BlockPos candidate = findFloor(level, column);
            if (candidate == null) continue;
            Direction first = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            for (Direction d : new Direction[] {first, first.getClockWise()}) {
                if (roomy(level, candidate, d) && CaveSite.clearOfOthers(level, candidate, 10, 6, 10)) {
                    floor = candidate;
                    along = d;
                    break;
                }
            }
        }
        if (floor == null) {
            return false;
        }
        Direction across = along.getClockWise();

        // make room the natural way: an uneven dome cleared round the camp and a mound of the local ground under it
        BlockState earth = CaveSite.groundNear(level, floor, 5);
        CaveSite.clearDome(level, floor, random, 6.5F, 6);
        CaveSite.foundation(level, floor, 5.0F, 3, earth);
        // the camp itself always gets its three blocks of headroom
        for (int a = -4; a <= 4; a++) {
            for (int b = -2; b <= 2; b++) {
                for (int y = 0; y < 3; y++) CaveSite.digDry(level, at(floor, along, a, across, b).above(y));
            }
        }
        // and knocked out spikes, dripstone and mushrooms around it, never the cave walls
        for (int a = -6; a <= 11; a++) {
            for (int b = -2; b <= 2; b++) {
                BlockPos column = at(floor, along, a, across, b);
                for (int y = 0; y < 8; y++) {
                    BlockPos p = column.above(y);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir()) continue;
                    if (!clearable(level, p)) break;
                    set(level, p, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // ground: worn planks over the tunnel floor
        for (int a = -4; a <= 4; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos ground = at(floor, along, a, across, b).below();
                if (random.nextFloat() < 0.75F && solid(level, ground) && air(level, ground.above())) {
                    level.setBlock(ground, (random.nextInt(4) == 0 ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState(), 2);
                }
            }
        }
        // two mine supports, the second one sagging
        support(level, random, floor, along, across, -3, false);
        support(level, random, floor, along, across, 4, true);

        // broken foundry on its crucible, with brick rubble beside it
        BlockPos crucible = at(floor, along, -1, across, -1);
        if (place(level, crucible, SpelunkeryBlocks.CRUCIBLE.get().defaultBlockState()) && air(level, crucible.above())) {
            set(level, crucible.above(), SpelunkeryBlocks.FOUNDRY.get().defaultBlockState());
        }
        place(level, at(floor, along, -2, across, -1), SpelunkeryBlocks.CINDER_BRICKS.get().defaultBlockState());
        place(level, at(floor, along, 0, across, -1), SpelunkeryBlocks.CINDER_BRICK_SLAB.get().defaultBlockState());

        // a cold campfire, the supply chest, a barrel, a worn anvil, a crafting table and mined tin
        place(level, at(floor, along, 1, across, -1), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
        BlockPos chest = at(floor, along, 0, across, 1);
        if (place(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, across.getOpposite()))) {
            setLoot(level, random, chest);
        }
        place(level, at(floor, along, 2, across, 1), Blocks.BARREL.defaultBlockState());
        place(level, at(floor, along, -2, across, 1), SpelunkeryBlocks.DAMAGED_INVAR_ANVIL.get().defaultBlockState().setValue(net.minecraft.world.level.block.AnvilBlock.FACING, along));
        place(level, at(floor, along, 3, across, -1), Blocks.CRAFTING_TABLE.defaultBlockState());
        BlockPos orePile = at(floor, along, 3, across, 1);
        if (place(level, orePile, SpelunkeryBlocks.RAW_TIN_BLOCK.get().defaultBlockState()) && random.nextBoolean() && air(level, orePile.above())) {
            set(level, orePile.above(), SpelunkeryBlocks.RAW_TIN_BLOCK.get().defaultBlockState());
        }

        // a rail line heading off down the tunnel, with gaps
        RailShape shape = along.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
        for (int a = 5; a <= 11; a++) {
            BlockPos rail = at(floor, along, a, across, 0);
            if (!air(level, rail) || !solid(level, rail.below())) break;
            if (random.nextInt(5) != 0) set(level, rail, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, shape));
        }

        // a cave-in behind the camp
        for (int i = 0; i < 8; i++) {
            BlockPos pile = at(floor, along, -5 - random.nextInt(2), across, -1 + random.nextInt(3));
            if (place(level, pile, (random.nextInt(3) == 0 ? Blocks.COBBLESTONE : Blocks.GRAVEL).defaultBlockState())
                    && random.nextBoolean() && air(level, pile.above())) {
                set(level, pile.above(), Blocks.GRAVEL.defaultBlockState());
            }
        }

        // rope left hanging from the ceiling
        BlockPos ropeBase = at(floor, along, 2, across, 0);
        int ceiling = 0;
        while (ceiling < 10 && air(level, ropeBase.above(ceiling + 1))) ceiling++;
        if (ceiling < 10 && !air(level, ropeBase.above(ceiling + 1))) {
            for (int y = ceiling; y >= 1; y--) {
                set(level, ropeBase.above(y), SpelunkeryBlocks.ROPE.get().defaultBlockState().setValue(RopeBlock.COILED, true));
            }
        }
        return true;
    }

    private static void support(WorldGenLevel level, RandomSource random, BlockPos floor, Direction along, Direction across, int a, boolean sagging) {
        for (int side : new int[] {-2, 2}) {
            int height = sagging && side == 2 ? 2 : 3;
            for (int y = 0; y < height; y++) {
                BlockPos post = at(floor, along, a, across, side).above(y);
                if (air(level, post)) set(level, post, Blocks.OAK_FENCE.defaultBlockState());
            }
        }
        for (int b = -2; b <= 2; b++) {
            BlockPos beam = at(floor, along, a, across, b).above(3);
            if (sagging && b == 2) continue;
            if (air(level, beam)) set(level, beam, Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        // a lantern hangs from each beam (left of centre on the sagging one), cobwebs gather beside it
        int lanternAt = sagging ? -1 : 0;
        BlockPos lantern = at(floor, along, a, across, lanternAt).above(2);
        if (air(level, lantern)) set(level, lantern, SpelunkeryBlocks.BRONZE_LANTERN.get().defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        for (int b = -1; b <= 1; b++) {
            BlockPos under = at(floor, along, a, across, b).above(2);
            if (b != lanternAt && air(level, under) && random.nextInt(2) == 0) set(level, under, Blocks.COBWEB.defaultBlockState());
        }
    }

    private static void setLoot(WorldGenLevel level, RandomSource random, BlockPos chest) {
        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, random, chest, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Spelunkery.id("chests/miner_camp")));
    }

    private static BlockPos at(BlockPos floor, Direction along, int a, Direction across, int b) {
        return floor.relative(along, a).relative(across, b);
    }

    private static boolean air(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isAir();
    }

    /** Anything but fluids, block entities and unbreakable blocks may be dug out for the camp. */
    private static boolean diggable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.getFluidState().isEmpty() && !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0;
    }

    /** Air, or a cave decoration (not a full block, no fluid, no block entity) the camp may clear away. */
    private static boolean clearable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (!state.isCollisionShapeFullBlock(level, pos) && state.getFluidState().isEmpty() && !state.hasBlockEntity());
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, Direction.UP) && state.getFluidState().isEmpty();
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    /** Sets the block only where there is open air over solid ground; never digs into the cave wall. */
    private static boolean place(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!air(level, pos) || !solid(level, pos.below())) return false;
        set(level, pos, state);
        return true;
    }

    /** The first air block above solid ground, scanning down from the origin. */
    private static BlockPos findFloor(WorldGenLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        for (int i = 0; i < SEARCH_DOWN; i++) {
            if (clearable(level, pos) && solid(level, pos.below())) return pos.immutable();
            pos.move(Direction.DOWN);
        }
        return null;
    }

    /** Needs a 9-long, 3-wide, 3-high stretch of cave at least half open, on half solid floor, with no water or lava. */
    private static boolean roomy(WorldGenLevel level, BlockPos floor, Direction along) {
        Direction across = along.getClockWise();
        int open = 0, ground = 0, total = 0;
        for (int a = -4; a <= 4; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos p = at(floor, along, a, across, b);
                total++;
                if (solid(level, p.below())) ground++;
                if (clearable(level, p) && clearable(level, p.above()) && clearable(level, p.above(2))) open++;
            }
        }
        if (open < total / 2 || ground < total / 2) return false;
        for (int a = -5; a <= 5; a++) {
            for (int b = -3; b <= 3; b++) {
                for (int y = -2; y <= 4; y++) {
                    if (!level.getFluidState(at(floor, along, a, across, b).above(y)).isEmpty()) return false;
                }
            }
        }
        return true;
    }
}
