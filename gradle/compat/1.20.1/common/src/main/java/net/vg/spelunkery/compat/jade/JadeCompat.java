package net.vg.spelunkery.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IElementHelper;

/** Jade 11 (1.20.1) has no small progress arrow element; a text arrow stands in. */
final class JadeCompat {
    private static final float SCALE = 1F;

    private JadeCompat() {}

    static void addItem(ITooltip tooltip, ItemStack stack) {
        tooltip.add(IElementHelper.get().item(stack, SCALE));
    }

    static void appendItem(ITooltip tooltip, ItemStack stack) {
        tooltip.append(IElementHelper.get().item(stack, SCALE));
    }

    static void addArrow(ITooltip tooltip, float progress) {
        tooltip.add(arrow(progress));
    }

    static void appendArrow(ITooltip tooltip, float progress) {
        tooltip.append(arrow(progress));
    }

    private static Component arrow(float progress) {
        return Component.literal(" -> ").withStyle(progress > 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY);
    }

    static String string(CompoundTag tag, String key) {
        return tag.getString(key);
    }

    static int integer(CompoundTag tag, String key) {
        return tag.getInt(key);
    }
}
