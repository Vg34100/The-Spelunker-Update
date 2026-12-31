package net.vg.spelunkery.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class CrucibleBlock extends Block {
    public static final MapCodec<CrucibleBlock> CODEC = simpleCodec(CrucibleBlock::new);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);
    private static final int MAX_LAVA_USES = 3;

    public CrucibleBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    public MapCodec<CrucibleBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult) {
        int lavaLevel = state.getValue(LEVEL);

        if (stack.is(Items.LAVA_BUCKET)) {
            if (lavaLevel >= MAX_LAVA_USES) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.spelunkery.crucible.full"), true);
                }
                return ItemInteractionResult.SUCCESS;
            }

            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(LEVEL, MAX_LAVA_USES));
                net.vg.spelunkery.registry.SpelunkeryStats.award(player, net.vg.spelunkery.registry.SpelunkeryStats.FILL_CRUCIBLE);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.CRUCIBLE_FILL.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable("message.spelunkery.crucible.filled"), true);
            }

            return ItemInteractionResult.SUCCESS;
        }

        if (stack.is(net.vg.spelunkery.registry.SpelunkeryItems.EMBER.get())) {
            // an ember tops up one use; only lava fills it all the way
            if (lavaLevel >= MAX_LAVA_USES) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(LEVEL, lavaLevel + 1));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.CRUCIBLE_EMBER.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable("message.spelunkery.crucible.ember", lavaLevel + 1), true);
                net.vg.spelunkery.gameplay.SpelunkeryAdvancements.award(player, "topping_up");
                net.vg.spelunkery.registry.SpelunkeryStats.award(player, net.vg.spelunkery.registry.SpelunkeryStats.FILL_CRUCIBLE);
            }
            return ItemInteractionResult.SUCCESS;
        }

        if (stack.is(Items.BUCKET) && lavaLevel >= MAX_LAVA_USES) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(LEVEL, 0));
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.LAVA_BUCKET));
                }
                net.vg.spelunkery.registry.SpelunkeryStats.award(player, net.vg.spelunkery.registry.SpelunkeryStats.USE_CRUCIBLE);
                player.displayClientMessage(Component.translatable("message.spelunkery.crucible.bucket_out"), true);
            }

            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            int lavaLevel = state.getValue(LEVEL);
            player.displayClientMessage((lavaLevel > 0 ? Component.translatable("message.spelunkery.crucible.uses", lavaLevel) : Component.translatable("message.spelunkery.crucible.empty")), true);
        }
        return InteractionResult.SUCCESS;
    }

    public static boolean consumeLava(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CrucibleBlock)) {
            return false;
        }

        int lavaLevel = state.getValue(LEVEL);
        if (lavaLevel <= 0) {
            return false;
        }

        level.setBlockAndUpdate(pos, state.setValue(LEVEL, lavaLevel - 1));
        return true;
    }

    public static boolean isFilled(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof CrucibleBlock && state.getValue(LEVEL) > 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        net.vg.spelunkery.gameplay.SpelunkeryFeel.crucibleTick(state.getValue(LEVEL), level, pos, random);
    }
}
