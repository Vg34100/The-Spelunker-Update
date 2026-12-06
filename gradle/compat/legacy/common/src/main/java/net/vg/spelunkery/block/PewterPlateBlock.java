package net.vg.spelunkery.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A pewter plate that can hold one serving of food: use food on it to set it down, use an empty hand to take it back. */
public class PewterPlateBlock extends PewterDecorBlock {
    private static final Item[] FOODS = {Items.BREAD, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.COOKED_MUTTON, Items.COOKED_COD, Items.COOKED_SALMON, Items.BAKED_POTATO, Items.APPLE, Items.COOKIE, Items.PUMPKIN_PIE};
    public static final IntegerProperty FOOD = IntegerProperty.create("food", 0, FOODS.length);

    public PewterPlateBlock(Properties properties) {
        super(properties, PLATE);
        this.registerDefaultState(this.stateDefinition.any().setValue(FOOD, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FOOD);
    }

    private static int foodIndex(ItemStack stack) {
        for (int i = 0; i < FOODS.length; i++) {
            if (stack.is(FOODS[i])) return i + 1;
        }
        return 0;
    }

    /** Puts food down or takes it back; returns false when there is nothing to do. */
    private static boolean interact(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        int food = state.getValue(FOOD);
        if (food == 0) {
            int index = foodIndex(stack);
            if (index == 0) return false;
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(FOOD, index));
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            return true;
        }
        if (!stack.isEmpty()) return false;
        if (!level.isClientSide()) {
            ItemStack taken = new ItemStack(FOODS[food - 1]);
            if (!player.getInventory().add(taken)) Block.popResource(level, pos.above(), taken);
            level.setBlockAndUpdate(pos, state.setValue(FOOD, 0));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.1F);
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult) {
        return interact(stack, state, level, pos, player) ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
