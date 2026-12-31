package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.registry.SpelunkeryBlocks;

import static net.vg.spelunkery.worldgen.CaveSite.*;

/**
 * A flooded marble ruin in the Marble Caves: a sunken tiled court full of water, ringed by broken columns, with an arch still
 * standing over it, steps leading down, a toppled column on the bottom and a chest you have to dive for.
 */
public class FloodedRuinFeature extends Feature<NoneFeatureConfiguration> {
    private static final int POOL = 4;
    private static final int DEPTH = 4;

    public FloodedRuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos floor = null;
        for (int i = 0; i < 32 && floor == null; i++) {
            BlockPos column = i == 0 ? origin : origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            BlockPos candidate = findFloor(level, column, 64);
            if (candidate != null && roomy(level, candidate, 4, 3, 1) && mostlyOpen(level, candidate, 5.5F, 4, 0.45F) && clearOfOthers(level, candidate, 12, 8, 10)) floor = candidate;
        }
        if (floor == null) return false;
        Direction along = randomHorizontal(random);
        Direction side = along.getClockWise();

        BlockState tiles = SpelunkeryBlocks.MARBLE_TILES.get().defaultBlockState();
        BlockState polished = SpelunkeryBlocks.POLISHED_MARBLE.get().defaultBlockState();
        BlockState bricks = SpelunkeryBlocks.MARBLE_BRICKS.get().defaultBlockState();
        BlockState marble = SpelunkeryBlocks.MARBLE.get().defaultBlockState();

        // make room the natural way: an uneven dome cleared over the court and a mound of the local ground under it
        BlockState earth = groundNear(level, floor, 6);
        clearDome(level, floor, random, 7.5F, 7);
        foundation(level, floor, 6.5F, 3, earth);
        // the sunken court: a basin of marble with a checked tile floor, then flooded
        for (int a = -POOL - 1; a <= POOL + 1; a++) {
            for (int b = -POOL - 1; b <= POOL + 1; b++) {
                BlockPos column = at(floor, along, a, side, b);
                boolean rim = Math.abs(a) == POOL + 1 || Math.abs(b) == POOL + 1;
                set(level, column.below(DEPTH + 1), marble);
                if (rim) {
                    for (int y = 1; y <= DEPTH; y++) set(level, column.below(y), y == 1 ? tiles : marble);
                } else {
                    set(level, column.below(DEPTH), (a + b & 1) == 0 ? tiles : polished);
                    for (int y = 1; y < DEPTH; y++) set(level, column.below(y), Blocks.WATER.defaultBlockState());
                }
            }
        }
        // a walk of tiles around the rim
        for (int a = -POOL - 2; a <= POOL + 2; a++) {
            for (int b = -POOL - 2; b <= POOL + 2; b++) {
                if (Math.abs(a) <= POOL + 1 && Math.abs(b) <= POOL + 1) continue;
                if (a * a + b * b > (POOL + 2) * (POOL + 2) + 2) continue;
                BlockPos ground = at(floor, along, a, side, b).below();
                if (random.nextInt(3) != 0) set(level, ground, random.nextInt(4) == 0 ? marble : tiles);
            }
        }

        // columns stand at the four corners of the court, rising out of the water; most have broken off
        int[][] corners = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        int[] heights = new int[4];
        for (int i = 0; i < 4; i++) {
            BlockPos base = at(floor, along, corners[i][0], side, corners[i][1]);
            int top = i < 2 ? 4 : 1 + random.nextInt(3);
            heights[i] = top;
            for (int y = -DEPTH + 1; y < top; y++) set(level, base.above(y), y == -DEPTH + 1 || y == top - 1 && i < 2 ? polished : bricks);
            if (i >= 2) set(level, base.above(top), SpelunkeryBlocks.MARBLE_BRICK_SLAB.get().defaultBlockState());
        }
        // the arch between the two whole columns, cracked in the middle
        BlockState stairs = SpelunkeryBlocks.MARBLE_BRICK_STAIRS.get().defaultBlockState();
        for (int a = -3; a <= 3; a++) {
            BlockPos lintel = at(floor, along, a, side, -3).above(4);
            if (a == 0 && random.nextBoolean()) continue;
            set(level, lintel, Math.abs(a) == 3 ? polished : bricks);
            if (Math.abs(a) == 2) {
                Direction toward = a < 0 ? along.getOpposite() : along;
                set(level, lintel.below(), stairs.setValue(StairBlock.FACING, toward).setValue(StairBlock.HALF, Half.TOP));
            }
        }

        // steps down into the water on the near side, filled in underneath
        for (int i = 1; i < DEPTH; i++) {
            BlockPos step = at(floor, along, 0, side, -POOL - 1 + i).below(i);
            set(level, step, stairs.setValue(StairBlock.FACING, side.getOpposite()).setValue(BlockStateProperties.WATERLOGGED, true));
            for (int y = i + 1; y < DEPTH; y++) set(level, at(floor, along, 0, side, -POOL - 1 + i).below(y), bricks);
        }

        // a toppled column lying on the bottom
        Direction fallen = random.nextBoolean() ? along : along.getOpposite();
        for (int i = 0; i < 3; i++) {
            BlockPos piece = at(floor, along, 0, side, 1).relative(fallen, i - 1).below(DEPTH - 1);
            set(level, piece, bricks);
        }
        // silt has settled in two or three spots on the pool floor; a brush turns up what was lost there
        int[][] silt = {{-2, -1}, {2, -2}, {-1, 2}, {2, 1}};
        for (int[] spot : silt) {
            if (random.nextInt(4) == 0) continue;
            CaveSite.suspicious(level, random, at(floor, along, spot[0], side, spot[1]).below(DEPTH), Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), "archaeology/flooded_ruin");
        }
        // the chest you dive for, half buried at the far end
        BlockPos chest = at(floor, along, 0, side, 3).below(DEPTH - 1);
        set(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, side.getOpposite()).setValue(BlockStateProperties.WATERLOGGED, true));
        setLoot(level, random, chest, "chests/flooded_ruin");
        set(level, at(floor, along, 2, side, 3).below(DEPTH - 1), SpelunkeryBlocks.MARBLE_BRICK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM).setValue(BlockStateProperties.WATERLOGGED, true));
        set(level, at(floor, along, -2, side, 2).below(DEPTH - 1), Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));

        // fallen pieces scattered round the rim
        for (int i = 0; i < 6; i++) {
            int a = random.nextInt(2 * POOL + 5) - POOL - 2, b = random.nextBoolean() ? POOL + 2 : -POOL - 2;
            if (random.nextBoolean()) { int t = a; a = b; b = t; }
            BlockPos spot = at(floor, along, a, side, b);
            CaveSite.place(level, spot, random.nextInt(3) == 0 ? SpelunkeryBlocks.MARBLE_BRICK_SLAB.get().defaultBlockState() : SpelunkeryBlocks.MARBLE_BRICK_WALL.get().defaultBlockState());
        }
        return true;
    }
}
