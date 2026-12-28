package net.vg.spelunkery.compat.jade;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.block.entity.FoundryBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/** Server side: the foundry's slots and smelting progress, which the client never receives otherwise. */
public enum FoundryDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    static final Identifier UID = Spelunkery.id("foundry");
    static final String PROGRESS = "SpelunkeryProgress";
    static final String MAX_PROGRESS = "SpelunkeryMaxProgress";
    static final String HEAT = "SpelunkeryHeat";
    static final String SLOTS = "SpelunkerySlots";

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof FoundryBlockEntity foundry)) return;
        ContainerData values = foundry.getData();
        data.putInt(PROGRESS, values.get(0));
        data.putInt(MAX_PROGRESS, values.get(1));
        data.putInt(HEAT, values.get(2));
        StringBuilder slots = new StringBuilder();
        for (int slot = 0; slot <= FoundryBlockEntity.OUTPUT_SLOT; slot++) {
            ItemStack stack = foundry.getItem(slot);
            if (slot > 0) slots.append(';');
            if (!stack.isEmpty()) {
                slots.append(BuiltInRegistries.ITEM.getKey(stack.getItem())).append('*').append(stack.getCount());
            }
        }
        data.putString(SLOTS, slots.toString());
    }
}
