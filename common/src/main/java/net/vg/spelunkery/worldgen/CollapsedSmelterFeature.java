package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.registry.SpelunkeryBlocks;

import static net.vg.spelunkery.worldgen.CaveSite.*;

/**
 * A collapsed smelter in the Magma Vaults: a cinder-brick furnace house with one corner caved in, its crucible and foundry
 * still standing between two cold blast furnaces, a cauldron of lava, stacked metal and a supply chest, magma seeping
 * through the cracked floor and a broken chimney.
 */
public class CollapsedSmelterFeature extends Feature<NoneFeatureConfiguration> {
    private static final int LONG = 4;
    private static final int WIDE = 3;
    private static final int HIGH = 4;

    public CollapsedSmelterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos floor = null;
        for (int i = 0; i < 24 && floor == null; i++) {
            BlockPos column = i == 0 ? origin : origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            BlockPos candidate = findFloor(level, column, 64);
            if (candidate != null && roomy(level, candidate, 3, 3, 1) && mostlyOpen(level, candidate, 4.5F, 4, 0.5F) && clearOfOthers(level, candidate, 12, 6, 10)) floor = candidate;
        }
        if (floor == null) return false;
        Direction along = randomHorizontal(random);
        Direction side = along.getClockWise();

        BlockState bricks = SpelunkeryBlocks.CINDER_BRICKS.get().defaultBlockState();
        BlockState rock = SpelunkeryBlocks.CINDER_ROCK.get().defaultBlockState();
        // make room the natural way: an uneven dome cleared round it and a mound of the local ground under it
        BlockState ground = groundNear(level, floor, 5);
        clearDome(level, floor, random, 6.5F, HIGH + 3);
        foundation(level, floor, 5.0F, 3, ground);
        // a cracked tile floor with magma seeping through, and the inside cleared to the roof
        for (int a = -LONG; a <= LONG; a++) {
            for (int b = -WIDE; b <= WIDE; b++) {
                BlockPos column = at(floor, along, a, side, b);
                int roll = random.nextInt(10);
                set(level, column.below(), roll == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                        : roll < 4 ? SpelunkeryBlocks.POLISHED_CINDER.get().defaultBlockState()
                        : SpelunkeryBlocks.CINDER_TILES.get().defaultBlockState());
                for (int y = 0; y < HIGH; y++) set(level, column.above(y), Blocks.AIR.defaultBlockState());
            }
        }

        // walls, broken down unevenly; the far corner has caved in
        for (int a = -LONG; a <= LONG; a++) {
            for (int b = -WIDE; b <= WIDE; b++) {
                if (Math.abs(a) != LONG && Math.abs(b) != WIDE) continue;
                boolean caved = a >= 1 && b >= 1;
                int height = caved ? random.nextInt(2) : HIGH - random.nextInt(random.nextInt(4) == 0 ? 3 : 1);
                for (int y = 0; y < height; y++) {
                    set(level, at(floor, along, a, side, b).above(y), random.nextInt(8) == 0 ? rock : bricks);
                }
            }
        }
        // the doorway
        set(level, at(floor, along, 0, side, -WIDE), Blocks.AIR.defaultBlockState());
        set(level, at(floor, along, 0, side, -WIDE).above(), Blocks.AIR.defaultBlockState());
        set(level, at(floor, along, -1, side, -WIDE).above(), Blocks.AIR.defaultBlockState());

        // what is left of the roof: slabs with holes, none over the cave-in
        BlockState slab = SpelunkeryBlocks.CINDER_BRICK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        for (int a = -LONG + 1; a <= LONG - 1; a++) {
            for (int b = -WIDE + 1; b <= WIDE - 1; b++) {
                if (a >= 0 && b >= 0) continue;
                if (random.nextInt(4) != 0) set(level, at(floor, along, a, side, b).above(HIGH - 1), slab.setValue(SlabBlock.TYPE, SlabType.TOP));
            }
        }

        // the rubble heap where the corner came down
        for (int a = 0; a <= LONG; a++) {
            for (int b = 0; b <= WIDE; b++) {
                int h = Math.max(0, 3 - (LONG - a) / 2 - (WIDE - b) / 2 - random.nextInt(2));
                if (a == 0 && b == 0) h = 0;
                for (int y = 0; y < h; y++) set(level, at(floor, along, a, side, b).above(y), random.nextBoolean() ? rock : bricks);
            }
        }

        // ash and grit packed into the foot of the heap; a brush turns up what the smelters left behind
        CaveSite.suspicious(level, random, at(floor, along, LONG - 1, side, WIDE - 1), Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), "archaeology/collapsed_smelter");
        if (random.nextBoolean()) CaveSite.suspicious(level, random, at(floor, along, LONG - 2, side, WIDE - 1), Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), "archaeology/collapsed_smelter");

        // the smelting line along the back wall: blast furnace, crucible with the foundry on it, blast furnace
        Direction facing = side.getOpposite();
        BlockState blast = Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, facing);
        set(level, at(floor, along, -3, side, 2), blast);
        set(level, at(floor, along, -1, side, 2), SpelunkeryBlocks.CRUCIBLE.get().defaultBlockState());
        set(level, at(floor, along, -1, side, 2).above(), SpelunkeryBlocks.FOUNDRY.get().defaultBlockState());
        set(level, at(floor, along, -2, side, 2), Blocks.LAVA_CAULDRON.defaultBlockState());
        set(level, at(floor, along, 0, side, 2), blast);
        // the chimney rises from the back corner
        for (int y = HIGH - 1; y <= HIGH + 2; y++) {
            set(level, at(floor, along, -LONG, side, WIDE).above(y), SpelunkeryBlocks.CINDER_BRICK_WALL.get().defaultBlockState());
        }
        set(level, at(floor, along, -LONG, side, WIDE).above(HIGH - 1), bricks);

        // the stores by the door: stacked metal, a worn anvil and the chest
        set(level, at(floor, along, -3, side, -2), SpelunkeryBlocks.TIN_BLOCK.get().defaultBlockState());
        set(level, at(floor, along, -3, side, -1), SpelunkeryBlocks.RAW_NICKEL_BLOCK.get().defaultBlockState());
        if (random.nextBoolean()) set(level, at(floor, along, -3, side, -2).above(), SpelunkeryBlocks.BRONZE_BLOCK.get().defaultBlockState());
        set(level, at(floor, along, -1, side, -1), SpelunkeryBlocks.DAMAGED_INVAR_ANVIL.get().defaultBlockState().setValue(AnvilBlock.FACING, along));
        BlockPos chest = at(floor, along, 2, side, -2);
        set(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, side));
        setLoot(level, random, chest, "chests/collapsed_smelter");
        set(level, at(floor, along, 3, side, -2), Blocks.BARREL.defaultBlockState());

        // bones of whoever was caught in it
        for (int i = 0; i < 3; i++) {
            BlockPos bone = at(floor, along, random.nextInt(3), side, -1 + random.nextInt(2));
            CaveSite.place(level, bone, SpelunkeryBlocks.CHARRED_BONES.get().defaultBlockState());
        }
        return true;
    }
}
