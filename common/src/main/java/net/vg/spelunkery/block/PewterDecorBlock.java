package net.vg.spelunkery.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Pewter tableware (prototype): tankard, goblet, pitcher and a lit candlestick. Plates are PewterPlateBlock. */
public class PewterDecorBlock extends Block {
    public static final int PLATE = 0, TANKARD = 1, CANDLESTICK = 2, GOBLET = 3, PITCHER = 4;
    private static final VoxelShape[] SHAPES = {
            Block.box(2, 0, 2, 14, 1.5, 14),
            Block.box(4.75, 0, 4.75, 13, 7, 11.25),
            Block.box(4, 0, 4, 12, 14, 12),
            Block.box(5.75, 0, 5.75, 10.25, 7, 10.25),
            Block.box(4, 0, 4, 13, 10, 11)
    };
    private final int kind;

    public PewterDecorBlock(Properties properties, int kind) {
        super(properties);
        this.kind = kind;
    }

    @SuppressWarnings("unchecked")
    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(() -> this);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[this.kind];
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (this.kind == CANDLESTICK && random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5D, y = pos.getY() + 0.92D, z = pos.getZ() + 0.5D;
            level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
            if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMOKE, x, y + 0.05D, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
