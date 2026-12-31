package net.vg.spelunkery.gameplay;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.vg.spelunkery.Spelunkery;

/** Grants the advancements that have no vanilla trigger (their only criterion is minecraft:impossible). */
public final class SpelunkeryAdvancements {
    private SpelunkeryAdvancements() {
    }

    public static void award(Player player, String name) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level() instanceof ServerLevel level) {
            var advancement = level.getServer().getAdvancements().get(Spelunkery.id(name));
            if (advancement != null) {
                serverPlayer.getAdvancements().award(advancement, "done");
            }
        }
    }

    /** Truce: any rose gold armor piece worn with a piglin within 8 blocks. Checked every 2 seconds. */
    public static void checkTruce(Player player) {
        if (!(player instanceof ServerPlayer) || player.tickCount % 40 != 0) {
            return;
        }
        boolean roseGold = false;
        for (net.minecraft.world.entity.EquipmentSlot slot : new net.minecraft.world.entity.EquipmentSlot[]{
                net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
            net.minecraft.world.item.ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("rose_gold_")) {
                roseGold = true;
                break;
            }
        }
        if (roseGold && !player.level().getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, player.getBoundingBox().inflate(8.0D),
                net.minecraft.world.entity.LivingEntity::isAlive).isEmpty()) {
            award(player, "truce");
        }
    }

    /** Bulk Order: a foundry finished its 8th batch without stopping; everyone within 16 blocks gets it. */
    public static void foundryStreak(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int streak) {
        if (streak < 8 || level.isClientSide()) {
            return;
        }
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(pos).inflate(16.0D))) {
            award(player, "bulk_order");
        }
    }
}
