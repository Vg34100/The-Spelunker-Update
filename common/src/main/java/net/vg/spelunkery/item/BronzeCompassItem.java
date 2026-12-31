package net.vg.spelunkery.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class BronzeCompassItem extends Item {
    public BronzeCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            player.sendOverlayMessage(CompassReading.read(serverLevel, player));
            player.getCooldowns().addCooldown(player.getItemInHand(usedHand), 40);
            net.vg.spelunkery.registry.SpelunkeryStats.used(player, this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.spelunkery.bronze_compass.desc1"));
        consumer.accept(Component.translatable("item.spelunkery.bronze_compass.desc2"));
    }
}
