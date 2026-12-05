package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.registry.SpelunkeryBlocks;

import static net.vg.spelunkery.worldgen.CaveSite.*;

/**
 * A mycologist's hut in the Fungal Grottos: a giant blue mushroom with its stem hollowed out into a room, a door and windows cut
 * into it, a brewing corner downstairs and a ladder up to a loft under the cap, with glowcaps planted around the outside.
 */
public class MycologistHutFeature extends Feature<NoneFeatureConfiguration> {
    private static final int WALL = 3;
    private static final int TOP = 7;

    public MycologistHutFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos floor = null;
        for (int i = 0; i < 20 && floor == null; i++) {
            BlockPos column = i == 0 ? origin : origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            BlockPos candidate = findFloor(level, column, 64);
            if (candidate != null && roomy(level, candidate, 3, 3, 2)) floor = candidate;
        }
        if (floor == null) return false;
        Direction front = randomHorizontal(random);
        Direction side = front.getClockWise();

        // clear the site up to the top of the cap and give it a mud floor
        for (int a = -5; a <= 5; a++) {
            for (int b = -5; b <= 5; b++) {
                BlockPos column = at(floor, front, a, side, b);
                for (int y = 0; y <= TOP + 3; y++) dig(level, column.above(y));
                BlockPos ground = column.below();
                if (!solid(level, ground) && diggable(level, ground) || air(level, ground)) set(level, ground, SpelunkeryBlocks.MYCELIUM_MUD.get().defaultBlockState());
            }
        }

        // the hollow stem: a round wall with the room inside
        BlockState stem = Blocks.MUSHROOM_STEM.defaultBlockState();
        for (int a = -WALL; a <= WALL; a++) {
            for (int b = -WALL; b <= WALL; b++) {
                if (Math.abs(a) == WALL && Math.abs(b) == WALL) continue;
                boolean wall = Math.abs(a) == WALL || Math.abs(b) == WALL || (Math.abs(a) == 2 && Math.abs(b) == 2);
                BlockPos column = at(floor, front, a, side, b);
                set(level, column.below(), wall ? stem : Blocks.SPRUCE_PLANKS.defaultBlockState());
                for (int y = 0; y < TOP; y++) {
                    if (wall) set(level, column.above(y), stem);
                }
                // the loft floor, with a hole for the ladder at the back
                if (!wall && !(a == -2 && b == 0)) set(level, column.above(4), Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
        }

        // the cap: a wide blue dome over the stem
        BlockState cap = SpelunkeryBlocks.BLUE_MUSHROOM_BLOCK.get().defaultBlockState();
        int[][] layers = {{TOP, 5}, {TOP + 1, 4}, {TOP + 2, 3}};
        for (int[] layer : layers) {
            int r = layer[1];
            for (int a = -r; a <= r; a++) {
                for (int b = -r; b <= r; b++) {
                    if (a * a + b * b > r * r + 1) continue;
                    set(level, at(floor, front, a, side, b).above(layer[0]), cap);
                }
            }
        }
        // the rim droops one block below the cap's edge
        for (int a = -5; a <= 5; a++) {
            for (int b = -5; b <= 5; b++) {
                int d = a * a + b * b;
                if (d > 18 && d <= 26) set(level, at(floor, front, a, side, b).above(TOP - 1), cap);
            }
        }

        // a door in the front, windows in the sides and the loft
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, front.getOpposite());
        set(level, at(floor, front, WALL, side, 0), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(level, at(floor, front, WALL, side, 0).above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(level, at(floor, front, 0, side, -WALL).above(2), Blocks.GLASS_PANE.defaultBlockState());
        set(level, at(floor, front, 0, side, WALL).above(2), Blocks.GLASS_PANE.defaultBlockState());
        set(level, at(floor, front, WALL, side, 0).above(5), Blocks.GLASS_PANE.defaultBlockState());
        set(level, at(floor, front, 0, side, WALL).above(5), Blocks.GLASS_PANE.defaultBlockState());

        // the ladder up the back wall to the loft
        for (int y = 0; y <= 4; y++) {
            set(level, at(floor, front, -2, side, 0).above(y), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, front));
        }

        // downstairs: the brewing corner on one side, the stores on the other
        set(level, at(floor, front, 1, side, -2), Blocks.CAULDRON.defaultBlockState());
        set(level, at(floor, front, 0, side, -2), Blocks.BREWING_STAND.defaultBlockState());
        set(level, at(floor, front, -1, side, -2), Blocks.BARREL.defaultBlockState());
        set(level, at(floor, front, -1, side, -2).above(), Blocks.POTTED_RED_MUSHROOM.defaultBlockState());
        BlockPos chest = at(floor, front, -1, side, 2);
        set(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, side.getOpposite()));
        setLoot(level, random, chest, "chests/mycologist_hut");
        set(level, at(floor, front, 0, side, 2), Blocks.COMPOSTER.defaultBlockState());
        set(level, at(floor, front, 1, side, 2), Blocks.CRAFTING_TABLE.defaultBlockState());
        set(level, at(floor, front, 1, side, 2).above(), Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState());
        set(level, at(floor, front, 0, side, 1).above(3), SpelunkeryBlocks.BRONZE_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));

        // the loft: a bed of moss, shelves of notes, a lantern under the cap
        set(level, at(floor, front, 1, side, -1).above(5), Blocks.MOSS_CARPET.defaultBlockState());
        set(level, at(floor, front, 0, side, -1).above(5), Blocks.MOSS_CARPET.defaultBlockState());
        set(level, at(floor, front, -1, side, 2).above(5), Blocks.BOOKSHELF.defaultBlockState());
        set(level, at(floor, front, 0, side, 2).above(5), Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, side.getOpposite()));
        set(level, at(floor, front, 1, side, 2).above(5), Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState());
        set(level, at(floor, front, 0, side, 0).above(TOP - 1), SpelunkeryBlocks.BRONZE_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));

        // glowcaps planted on moss around the hut, and a mud path to the door
        for (int i = 0; i < 14; i++) {
            int a = random.nextInt(11) - 5, b = random.nextInt(11) - 5;
            if (Math.abs(a) <= WALL && Math.abs(b) <= WALL) continue;
            if (b == 0 && a > 0) continue;
            BlockPos spot = at(floor, front, a, side, b);
            if (air(level, spot) && solid(level, spot.below())) {
                set(level, spot.below(), SpelunkeryBlocks.BIOLUMINESCENT_MOSS.get().defaultBlockState());
                set(level, spot, SpelunkeryBlocks.GLOWCAP.get().defaultBlockState());
            }
        }
        for (int a = WALL + 1; a <= 5; a++) {
            BlockPos path = at(floor, front, a, side, 0).below();
            if (solid(level, path)) set(level, path, SpelunkeryBlocks.MYCELIUM_MUD_BRICKS.get().defaultBlockState());
        }
        return true;
    }
}
