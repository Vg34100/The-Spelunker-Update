package net.vg.spelunkery.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.block.CrucibleBlock;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side: how many foundry recipes the lava in a crucible still covers (block state only). */
public enum CrucibleTooltip implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = Spelunkery.id("crucible");
    private static final int MAX_LAVA = 3;

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.add(lavaLine(accessor.getBlockState().getValue(CrucibleBlock.LEVEL)));
    }

    static Component lavaLine(int level) {
        return Component.translatable("jade.spelunkery.crucible.lava", level, MAX_LAVA)
                .withStyle(level > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY);
    }
}
