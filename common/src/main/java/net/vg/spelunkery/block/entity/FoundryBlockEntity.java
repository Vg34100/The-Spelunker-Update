package net.vg.spelunkery.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.menu.FoundryMenu;
import net.vg.spelunkery.recipe.FoundryRecipe;
import net.vg.spelunkery.recipe.FoundryRecipeInput;
import net.vg.spelunkery.registry.SpelunkeryBlockEntities;
import net.vg.spelunkery.registry.SpelunkeryRecipeTypes;

import java.util.List;
import java.util.Optional;

public class FoundryBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT_COUNT = 3;
    public static final int OUTPUT_SLOT = 3;
    private static final int SLOT_COUNT = 4;
    private static final int[] TOP_SLOTS = new int[]{0, 1, 2};
    private static final int[] BOTTOM_SLOTS = new int[]{OUTPUT_SLOT};
    private static final int[] SIDE_SLOTS = new int[]{0, 1, 2};

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> hasHeat() ? 1 : 0;
                case 3 -> getLavaLevel();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    private int progress;
    /** Batches finished without the foundry stopping, for the Bulk Order advancement. Not saved. */
    private int streak;
    private int maxProgress = 200;

    public FoundryBlockEntity(BlockPos pos, BlockState blockState) {
        super(SpelunkeryBlockEntities.FOUNDRY.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FoundryBlockEntity foundry) {
        foundry.serverTick();
    }

    private void serverTick() {
        if (level == null || level.isClientSide()) {
            return;
        }

        Optional<RecipeHolder<FoundryRecipe>> match = getMatchingRecipe();
        if (match.isEmpty() || !hasHeat()) {
            streak = 0;
            if (progress != 0) {
                progress = 0;
                setChanged();
            }
            return;
        }

        FoundryRecipe recipe = match.get().value();
        maxProgress = net.vg.spelunkery.config.SpelunkeryConfig.foundryTime(recipe.processTime());
        progress++;
        net.vg.spelunkery.gameplay.SpelunkeryFeel.foundryWorking(level, worldPosition, progress);

        if (progress >= maxProgress) {
            craft(recipe);
            progress = 0;
            net.vg.spelunkery.gameplay.SpelunkeryAdvancements.foundryStreak(level, worldPosition, ++streak);
        }

        setChanged();
    }

    public SimpleContainer getInventory() {
        SimpleContainer container = new SimpleContainer(SLOT_COUNT);
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            container.setItem(slot, items.get(slot).copy());
        }
        return container;
    }

    public ContainerData getData() {
        return data;
    }

    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (slot < INPUT_SLOT_COUNT) {
            progress = 0;
        }
        setChanged();
    }

    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = items.get(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack split = stack.split(amount);
        if (stack.isEmpty()) {
            items.set(slot, ItemStack.EMPTY);
        }
        if (slot < INPUT_SLOT_COUNT) {
            progress = 0;
        }
        setChanged();
        return split;
    }

    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = items.get(slot);
        items.set(slot, ItemStack.EMPTY);
        return stack;
    }

    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < INPUT_SLOT_COUNT;
    }

    public boolean canTakeItem(int slot, Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return BOTTOM_SLOTS;
        }
        return direction == Direction.UP ? TOP_SLOTS : SIDE_SLOTS;
    }

    public int getContainerSize() {
        return SLOT_COUNT;
    }

    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void clearContent() {
        for (int slot = 0; slot < items.size(); slot++) {
            items.set(slot, ItemStack.EMPTY);
        }
        setChanged();
    }

    public void dropContents() {
        if (level != null) {
            Containers.dropContents(level, worldPosition, getInventory());
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.spelunkery.foundry");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FoundryMenu(containerId, playerInventory, this);
    }

    public boolean hasHeat() {
        return level != null && CrucibleBlock.isFilled(level, worldPosition.below());
    }

    public int getLavaLevel() {
        if (level == null) {
            return 0;
        }

        BlockState crucibleState = level.getBlockState(worldPosition.below());
        if (!(crucibleState.getBlock() instanceof CrucibleBlock)) {
            return 0;
        }

        return crucibleState.getValue(CrucibleBlock.LEVEL);
    }

    public boolean isCrafting() {
        return progress > 0 && hasHeat();
    }

    public int getScaledProgress(int pixels) {
        return maxProgress > 0 && progress > 0 ? progress * pixels / maxProgress : 0;
    }

    private Optional<RecipeHolder<FoundryRecipe>> getMatchingRecipe() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return Optional.empty();
        }

        FoundryRecipeInput input = new FoundryRecipeInput(List.of(
                items.get(0).copy(),
                items.get(1).copy(),
                items.get(2).copy()
        ));

        // Several recipes can match the same inputs (copper + tin is bronze or pewter). Take the one the
        // inputs can run the most batches of; if its result does not fit the output it waits, like a furnace.
        ItemStack output = items.get(OUTPUT_SLOT);
        RecipeHolder<FoundryRecipe> best = null;
        int bestBatches = -1;
        boolean bestFits = false;
        for (RecipeHolder<?> holder : serverLevel.recipeAccess().getRecipes()) {
            if (!(holder.value() instanceof FoundryRecipe recipe) || !recipe.matches(input, serverLevel)) continue;
            if (!net.vg.spelunkery.config.SpelunkeryConfig.foundryRecipeEnabled(recipe.ingredients().size())) continue;
            int batches = batches(recipe);
            boolean fits = recipe.canOutput(output);
            if (batches > bestBatches || batches == bestBatches && fits && !bestFits) {
                @SuppressWarnings("unchecked")
                RecipeHolder<FoundryRecipe> foundryHolder = (RecipeHolder<FoundryRecipe>) holder;
                best = foundryHolder;
                bestBatches = batches;
                bestFits = fits;
            }
        }
        return best != null && bestFits ? Optional.of(best) : Optional.empty();
    }

    /** How many full batches of this recipe the inputs hold. */
    private int batches(FoundryRecipe recipe) {
        int batches = Integer.MAX_VALUE;
        for (net.vg.spelunkery.recipe.FoundryIngredient ingredient : recipe.ingredients()) {
            int have = 0;
            for (int slot = 0; slot < INPUT_SLOT_COUNT; slot++) {
                if (ingredient.matches(items.get(slot))) have += items.get(slot).getCount();
            }
            batches = Math.min(batches, have / Math.max(1, ingredient.count()));
        }
        return batches;
    }

    private void craft(FoundryRecipe recipe) {
        if (level == null) {
            return;
        }

        int lavaUses = net.vg.spelunkery.config.SpelunkeryConfig.foundryLava(recipe.lavaCost());
        for (int use = 0; use < lavaUses; use++) {
            if (!CrucibleBlock.consumeLava(level, worldPosition.below())) {
                return;
            }
        }

        recipe.consumeInputs(items);
        net.vg.spelunkery.gameplay.SpelunkeryFeel.foundryPoured(level, worldPosition);

        ItemStack output = items.get(OUTPUT_SLOT);
        ItemStack result = recipe.result().create();
        if (output.isEmpty()) {
            items.set(OUTPUT_SLOT, result);
        } else {
            output.grow(result.getCount());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        for (int slot = 0; slot < items.size(); slot++) {
            tag.store("Item" + slot, ItemStack.OPTIONAL_CODEC, items.get(slot));
        }
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            items.set(slot, tag.read("Item" + slot, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        }
        progress = tag.getIntOr("Progress", 0);
        maxProgress = tag.getIntOr("MaxProgress", 200);
    }
}
