package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.block.RopeBlock;
import net.vg.spelunkery.registry.SpelunkeryBlocks;

import static net.vg.spelunkery.worldgen.CaveSite.*;

/**
 * A prospector's shaft: a timber headframe on the surface over a shaft dug straight down into one of the cave biomes, with a
 * ladder and a rope all the way down, broken landings, a lean-to with a barrel of supplies beside it and a chest at the bottom.
 */
public class ProspectorShaftFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_DEPTH = 12;

    public ProspectorShaftFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos floor = null;
        int surface = 0;
        for (int i = 0; i < 12 && floor == null; i++) {
            BlockPos column = i == 0 ? origin : origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            BlockPos candidate = findFloor(level, column, 64);
            if (candidate == null || !roomy(level, candidate, 1, 3, 1)) continue;
            int top = groundLevel(level, candidate);
            if (top - candidate.getY() >= MIN_DEPTH && dry(level, candidate, top) && CaveSite.clearOfOthers(level, candidate, 10, 4, 8)
                    && CaveSite.clearOfOthers(level, new BlockPos(candidate.getX(), top, candidate.getZ()), 10, 4, 8)) {
                floor = candidate;
                surface = top;
            }
        }
        if (floor == null || nearShaft(level, floor, surface)) return false;
        Direction along = randomHorizontal(random);
        Direction side = along.getClockWise();
        BlockPos mouth = new BlockPos(floor.getX(), surface, floor.getZ());

        BlockState turf = level.getBlockState(mouth.below()).hasBlockEntity() || !level.getBlockState(mouth.below()).isCollisionShapeFullBlock(level, mouth.below()) ? Blocks.GRASS_BLOCK.defaultBlockState() : level.getBlockState(mouth.below());
        // on the surface: clear trees and plants, lay a stone collar round the mouth
        for (int a = -3; a <= 7; a++) {
            for (int b = -3; b <= 3; b++) {
                BlockPos column = at(mouth, along, a, side, b);
                for (int y = 0; y <= 9; y++) {
                    BlockPos p = column.above(y);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) continue;
                    if (clearable(level, p) || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) set(level, p, Blocks.AIR.defaultBlockState());
                }
            }
        }
        // level the spot the natural way: a shallow uneven bowl cut into any slope, a mound of the local ground under any dip;
        // done before the shaft is dug, so the shaft cuts through the mound and stays open to the sky
        BlockPos shed = at(mouth, along, 5, side, 0);
        BlockState earth = groundNear(level, mouth, 4);
        clearDome(level, mouth, random, 4.5F, 4);
        clearDome(level, shed, random, 3.0F, 4);
        foundation(level, mouth, 3.5F, 3, earth, turf);
        foundation(level, shed, 2.0F, 3, earth, turf);
        for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
                if (Math.abs(a) <= 1 && Math.abs(b) <= 1) continue;
                BlockPos ground = at(mouth, along, a, side, b).below();
                fillDown(level, ground, random.nextInt(4) == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
            }
        }

        // the shaft: three wide, timbered with corner posts and a ring of planks every five blocks
        BlockState post = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int y = floor.getY(); y < surface; y++) {
            int depth = surface - y;
            for (int a = -2; a <= 2; a++) {
                for (int b = -2; b <= 2; b++) {
                    BlockPos p = at(new BlockPos(floor.getX(), y, floor.getZ()), along, a, side, b);
                    boolean wall = Math.abs(a) == 2 || Math.abs(b) == 2;
                    if (!wall) dig(level, p);
                    else if (Math.abs(a) == 2 && Math.abs(b) == 2) build(level, p, post);
                    else if (depth % 5 == 0 && diggable(level, p)) set(level, p, Blocks.SPRUCE_PLANKS.defaultBlockState());
                }
            }
        }
        // the ladder up one wall, with planks behind it where the shaft crosses open cave
        for (int y = floor.getY(); y < surface; y++) {
            BlockPos rung = at(new BlockPos(floor.getX(), y, floor.getZ()), along, 0, side, -1);
            BlockPos back = rung.relative(side.getOpposite());
            if (!solid(level, back)) set(level, back, Blocks.SPRUCE_PLANKS.defaultBlockState());
            set(level, rung, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, side));
        }
        // broken landings every twelve blocks, a lantern on some
        for (int y = surface - 12; y > floor.getY() + 3; y -= 12) {
            for (int a = -1; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    if (random.nextInt(4) != 0) set(level, at(new BlockPos(floor.getX(), y, floor.getZ()), along, a, side, b), Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                }
            }
            BlockPos light = at(new BlockPos(floor.getX(), y + 1, floor.getZ()), along, 1, side, 1);
            if (solid(level, light.below()) && random.nextBoolean()) set(level, light, SpelunkeryBlocks.BRONZE_LANTERN.get().defaultBlockState());
        }

        // the bottom: a plank floor, the chest, a barrel and a lantern
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos ground = at(floor, along, a, side, b).below();
                if (diggable(level, ground) || air(level, ground)) set(level, ground, Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
        }
        BlockPos chest = at(floor, along, 1, side, 1);
        set(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, along.getOpposite()));
        setLoot(level, random, chest, "chests/prospector_shaft");
        set(level, at(floor, along, -1, side, 1), Blocks.BARREL.defaultBlockState());
        set(level, at(floor, along, -1, side, 1).above(), SpelunkeryBlocks.BRONZE_LANTERN.get().defaultBlockState());

        // the headframe: four posts, a frame of beams, a crossbeam with the pulley and the rope down the middle
        BlockState log = Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int a : new int[] {-2, 2}) {
            for (int b : new int[] {-2, 2}) {
                for (int y = 0; y <= 5; y++) set(level, at(mouth, along, a, side, b).above(y), log);
            }
        }
        BlockState beamA = Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
        BlockState beamB = Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, side.getAxis());
        for (int i = -2; i <= 2; i++) {
            set(level, at(mouth, along, i, side, -2).above(6), beamA);
            set(level, at(mouth, along, i, side, 2).above(6), beamA);
            set(level, at(mouth, along, -2, side, i).above(6), beamB);
            set(level, at(mouth, along, 2, side, i).above(6), beamB);
            set(level, at(mouth, along, 0, side, i).above(6), beamB);
            set(level, at(mouth, along, 0, side, i).above(7), Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        set(level, at(mouth, along, 0, side, 0).above(7), Blocks.SPRUCE_PLANKS.defaultBlockState());
        // braces halfway up and a fence rail round the mouth, open where the ladder comes out
        for (int i = -1; i <= 1; i++) {
            set(level, at(mouth, along, i, side, -2).above(3), Blocks.SPRUCE_FENCE.defaultBlockState());
            set(level, at(mouth, along, i, side, 2).above(3), Blocks.SPRUCE_FENCE.defaultBlockState());
            set(level, at(mouth, along, -2, side, i), Blocks.SPRUCE_FENCE.defaultBlockState());
            set(level, at(mouth, along, 2, side, i), Blocks.SPRUCE_FENCE.defaultBlockState());
            set(level, at(mouth, along, i, side, 2), Blocks.SPRUCE_FENCE.defaultBlockState());
            if (i != 0) set(level, at(mouth, along, i, side, -2), Blocks.SPRUCE_FENCE.defaultBlockState());
        }
        BlockState rope = SpelunkeryBlocks.ROPE.get().defaultBlockState().setValue(RopeBlock.COILED, true);
        for (int y = surface + 5; y > floor.getY(); y--) {
            BlockPos p = new BlockPos(mouth.getX(), y, mouth.getZ());
            if (air(level, p)) set(level, p, rope);
        }

        // a lean-to beside it: posts, a slab roof, a barrel of supplies, a crafting table and a pile of ore
        for (int a = 4; a <= 6; a++) {
            for (int b = -1; b <= 1; b++) {
                if (b == -1 || a == 4 || a == 6) {
                    if (Math.abs(b) == 1 && (a == 4 || a == 6)) {
                        set(level, at(mouth, along, a, side, b), Blocks.SPRUCE_FENCE.defaultBlockState());
                        set(level, at(mouth, along, a, side, b).above(), Blocks.SPRUCE_FENCE.defaultBlockState());
                    }
                }
                set(level, at(mouth, along, a, side, b).above(2), Blocks.SPRUCE_SLAB.defaultBlockState());
            }
        }
        BlockPos barrel = at(mouth, along, 5, side, -1);
        set(level, barrel, Blocks.BARREL.defaultBlockState());
        setLoot(level, random, barrel, "chests/prospector_shaft");
        set(level, at(mouth, along, 5, side, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
        CaveSite.place(level, at(mouth, along, 7, side, 0), SpelunkeryBlocks.RAW_TIN_BLOCK.get().defaultBlockState());
        CaveSite.place(level, at(mouth, along, 7, side, 1), (random.nextBoolean() ? SpelunkeryBlocks.RAW_NICKEL_BLOCK : SpelunkeryBlocks.RAW_SILVER_BLOCK).get().defaultBlockState());
        // fences go down one at a time with no neighbours yet, so join the rails and braces up once everything is placed
        for (BlockPos p : BlockPos.betweenClosed(mouth.offset(-8, -1, -8), mouth.offset(8, 7, 8))) {
            BlockState state = level.getBlockState(p);
            if (state.is(BlockTags.FENCES)) level.setBlock(p, Block.updateFromNeighbourShapes(state, level, p), 2);
        }
        return true;
    }

    /** Fills from this block down to the ground (at most four blocks) so nothing floats over a dip. */
    private static void fillDown(WorldGenLevel level, BlockPos top, BlockState state) {
        for (int i = 0; i < 4; i++) {
            BlockPos p = top.below(i);
            if (i > 0 && solid(level, p)) return;
            if (air(level, p) || diggable(level, p)) set(level, p, state);
        }
    }

    /** The first open block above the ground (not trees or plants) straight above the cave floor. */
    private static int groundLevel(WorldGenLevel level, BlockPos floor) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, floor.getX(), floor.getZ());
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(floor.getX(), y - 1, floor.getZ());
        while (p.getY() > floor.getY()) {
            BlockState state = level.getBlockState(p);
            if (!state.isAir() && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && !clearable(level, p)) break;
            p.move(Direction.DOWN);
        }
        return p.getY() + 1;
    }

    /** Another shaft's ladder close by, so neighbouring chunks never dig two shafts side by side. */
    private static boolean nearShaft(WorldGenLevel level, BlockPos floor, int surface) {
        for (int y : new int[] {floor.getY() + 2, (floor.getY() + surface) / 2, surface - 2}) {
            for (int dx = -10; dx <= 10; dx++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (level.getBlockState(new BlockPos(floor.getX() + dx, y, floor.getZ() + dz)).is(Blocks.LADDER)) return true;
                }
            }
        }
        return false;
    }

    /** No water or lava anywhere around the shaft, from the cave floor to the surface. */
    private static boolean dry(WorldGenLevel level, BlockPos floor, int surface) {
        for (int y = floor.getY() - 1; y <= surface + 1; y++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (fluid(level, new BlockPos(floor.getX() + dx, y, floor.getZ() + dz))) return false;
                }
            }
        }
        return true;
    }
}
