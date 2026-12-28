package net.vg.spelunkery.compat.jade;

import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.block.FoundryBlock;
import net.vg.spelunkery.block.entity.FoundryBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade look-at tooltips: foundry, crucible, ore and gem drops, cave creatures. Never loaded without Jade. */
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
        registration.registerBlockComponent(BlockHintTooltip.INSTANCE, net.minecraft.world.level.block.Block.class);
        for (Class<? extends net.minecraft.world.entity.Entity> creature : java.util.List.of(
                net.vg.spelunkery.entity.CaveOlm.class, net.vg.spelunkery.entity.CinderBeetle.class, net.vg.spelunkery.entity.Gloomcrawler.class,
                net.vg.spelunkery.entity.GlowcapSnail.class, net.vg.spelunkery.entity.LostMiner.class, net.vg.spelunkery.entity.LumenMoth.class,
                net.vg.spelunkery.entity.PrismCrab.class)) {
            registration.registerEntityComponent(CreatureTooltip.INSTANCE, creature);
        }
    }
}
