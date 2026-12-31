package net.vg.spelunkery.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class BronzeCompassItem extends Item {
    public BronzeCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            player.displayClientMessage(CompassReading.read(serverLevel, player), true);
            player.getCooldowns().addCooldown(this, 40);
            net.vg.spelunkery.registry.SpelunkeryStats.used(player, this);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext tooltipContext, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.spelunkery.bronze_compass.desc1"));
        tooltipComponents.add(Component.translatable("item.spelunkery.bronze_compass.desc2"));
    }
}
