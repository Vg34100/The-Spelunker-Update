package net.vg.spelunkery.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.GlowInkSacItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.vg.spelunkery.gameplay.SpelunkeryAdvancements;

/** Works like a glow ink sac on signs and glow item frames; the first glowing sign earns an advancement. */
public class GlowMucusItem extends GlowInkSacItem {
    public GlowMucusItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean tryApplyToSign(Level level, SignBlockEntity sign, boolean front, ItemStack stack, Player player) {
        boolean applied = super.tryApplyToSign(level, sign, front, stack, player);
        if (applied) {
            SpelunkeryAdvancements.award(player, "bright_writing");
        }
        return applied;
    }
}
