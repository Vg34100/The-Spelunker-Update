package net.vg.spelunkery.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IElementHelper;

/** Jade 15 (1.21.x) elements come from IElementHelper. */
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
        tooltip.add(IElementHelper.get().progress(progress));
    }

    static void appendArrow(ITooltip tooltip, float progress) {
        tooltip.append(IElementHelper.get().progress(progress));
    }

    static String string(CompoundTag tag, String key) {
        return tag.getString(key);
    }

    static int integer(CompoundTag tag, String key) {
        return tag.getInt(key);
    }
}
