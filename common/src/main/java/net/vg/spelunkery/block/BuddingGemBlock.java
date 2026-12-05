package net.vg.spelunkery.block;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Budding ruby, sapphire or topaz: like budding amethyst, it slowly grows that gem's buds into a cluster. */
public class BuddingGemBlock extends AmethystBlock {
    private static final int GROWTH_CHANCE = 5;
    private static final Direction[] DIRECTIONS = Direction.values();
    private final Supplier<? extends Block> small;
    private final Supplier<? extends Block> medium;
    private final Supplier<? extends Block> large;
    private final Supplier<? extends Block> cluster;

    public BuddingGemBlock(Properties properties, Supplier<? extends Block> small, Supplier<? extends Block> medium, Supplier<? extends Block> large, Supplier<? extends Block> cluster) {
        super(properties);
        this.small = small;
        this.medium = medium;
        this.large = large;
        this.cluster = cluster;
    }

    @SuppressWarnings("unchecked")
    @Override
    public MapCodec<? extends AmethystBlock> codec() {
        return MapCodec.unit(() -> this);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(GROWTH_CHANCE) != 0) {
            return;
        }
        Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos target = pos.relative(direction);
        BlockState current = level.getBlockState(target);
        Block next = null;
        if (BuddingAmethystBlock.canClusterGrowAtState(current)) {
            next = this.small.get();
        } else if (current.is(this.small.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = this.medium.get();
        } else if (current.is(this.medium.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = this.large.get();
        } else if (current.is(this.large.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = this.cluster.get();
        }
        if (next != null) {
            BlockState grown = next.defaultBlockState()
                    .setValue(AmethystClusterBlock.FACING, direction)
                    .setValue(AmethystClusterBlock.WATERLOGGED, current.getFluidState().getType() == Fluids.WATER);
            level.setBlockAndUpdate(target, grown);
        }
    }
}
