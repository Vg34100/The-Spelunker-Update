package net.vg.spelunkery.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side: one line on what each cave creature does. */
public enum CreatureTooltip implements IEntityComponentProvider {
    INSTANCE;

    private static final Identifier UID = Spelunkery.id("creatures");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(accessor.getEntity().getType());
        if (!Spelunkery.MOD_ID.equals(id.getNamespace())) return;
        tooltip.add(Component.translatable("jade.spelunkery.creature." + id.getPath()).withStyle(ChatFormatting.GRAY));
    }
}
