package net.vg.spelunkery.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.JadeUI;

/** Jade 26 elements (JadeUI). Older Jade has its own copy under gradle/compat. */
final class JadeCompat {
    private static final float SCALE = 1F;

    private JadeCompat() {}

    static void addItem(ITooltip tooltip, ItemStack stack) {
        tooltip.add(JadeUI.item(stack, SCALE));
    }

    static void appendItem(ITooltip tooltip, ItemStack stack) {
        tooltip.append(JadeUI.item(stack, SCALE));
    }

    static void addArrow(ITooltip tooltip, float progress) {
        tooltip.add(JadeUI.progressArrow(progress));
    }

    static void appendArrow(ITooltip tooltip, float progress) {
        tooltip.append(JadeUI.progressArrow(progress));
    }

    static String string(CompoundTag tag, String key) {
        return tag.getStringOr(key, "");
    }

    static int integer(CompoundTag tag, String key) {
        return tag.getIntOr(key, 0);
    }
}
