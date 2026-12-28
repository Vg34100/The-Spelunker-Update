package net.vg.spelunkery.compat.jade;

import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.block.FoundryBlock;
import net.vg.spelunkery.block.entity.FoundryBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade look-at tooltips for the foundry and crucible. Never loaded without Jade. */
@WailaPlugin
public final class SpelunkeryJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(FoundryDataProvider.INSTANCE, FoundryBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(FoundryTooltip.INSTANCE, FoundryBlock.class);
        registration.registerBlockComponent(CrucibleTooltip.INSTANCE, CrucibleBlock.class);
    }
}
