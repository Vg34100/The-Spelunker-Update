package net.vg.spelunkery.client.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** True when the holder has a torch to load: the local player needs torches in their inventory, anyone else always looks loaded. */
public record TorchLauncherLoaded() implements ConditionalItemModelProperty {
    public static final MapCodec<TorchLauncherLoaded> MAP_CODEC = MapCodec.unit(new TorchLauncherLoaded());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
        if (!(owner instanceof LocalPlayer player)) return true;
        return player.hasInfiniteMaterials() || player.getInventory().contains(new ItemStack(Items.TORCH));
    }

    @Override
    public MapCodec<TorchLauncherLoaded> type() {
        return MAP_CODEC;
    }
}
