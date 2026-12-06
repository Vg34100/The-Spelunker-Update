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
}
