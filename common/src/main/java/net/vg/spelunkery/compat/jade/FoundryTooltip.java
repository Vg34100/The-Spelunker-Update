package net.vg.spelunkery.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.block.entity.FoundryBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side: inputs, progress arrow and output, then heat and lava left in the crucible below. */
public enum FoundryTooltip implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public Identifier getUid() {
        return FoundryDataProvider.UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        String slots = JadeCompat.string(data, FoundryDataProvider.SLOTS);
        int progress = JadeCompat.integer(data, FoundryDataProvider.PROGRESS);
        int maxProgress = JadeCompat.integer(data, FoundryDataProvider.MAX_PROGRESS);
        boolean heat = JadeCompat.integer(data, FoundryDataProvider.HEAT) > 0;

        String[] parts = slots.split(";", -1);
        boolean anyInput = false;
        boolean first = true;
        for (int slot = 0; slot < FoundryBlockEntity.INPUT_SLOT_COUNT && slot < parts.length; slot++) {
            ItemStack stack = stack(parts[slot]);
            if (stack.isEmpty()) continue;
            if (first) JadeCompat.addItem(tooltip, stack);
            else JadeCompat.appendItem(tooltip, stack);
            first = false;
            anyInput = true;
        }
        ItemStack output = parts.length > FoundryBlockEntity.OUTPUT_SLOT ? stack(parts[FoundryBlockEntity.OUTPUT_SLOT]) : ItemStack.EMPTY;
        if (anyInput || !output.isEmpty()) {
            float ratio = maxProgress > 0 ? Math.min(1F, progress / (float) maxProgress) : 0F;
            if (first) JadeCompat.addArrow(tooltip, ratio);
            else JadeCompat.appendArrow(tooltip, ratio);
            if (!output.isEmpty()) JadeCompat.appendItem(tooltip, output);
        }

        if (!heat) {
            tooltip.add(Component.translatable("jade.spelunkery.foundry.no_heat").withStyle(ChatFormatting.RED));
        } else if (progress > 0 && maxProgress > 0) {
            tooltip.add(Component.translatable("jade.spelunkery.foundry.smelting", progress * 100 / maxProgress));
        } else if (anyInput) {
            tooltip.add(Component.translatable("jade.spelunkery.foundry.idle").withStyle(ChatFormatting.GRAY));
        }
        var below = accessor.getLevel().getBlockState(accessor.getPosition().below());
        if (below.getBlock() instanceof CrucibleBlock) {
            tooltip.add(CrucibleTooltip.lavaLine(below.getValue(CrucibleBlock.LEVEL)));
        }
    }

    private static ItemStack stack(String part) {
        if (part.isEmpty()) return ItemStack.EMPTY;
        int star = part.lastIndexOf('*');
        Identifier id = Identifier.tryParse(star < 0 ? part : part.substring(0, star));
        if (id == null) return ItemStack.EMPTY;
        int count = 1;
        if (star >= 0) {
            try {
                count = Integer.parseInt(part.substring(star + 1));
            } catch (NumberFormatException ignored) {
            }
        }
        var item = BuiltInRegistries.ITEM.getOptional(id);
        return item.isPresent() ? new ItemStack(item.get(), count) : ItemStack.EMPTY;
    }
}
