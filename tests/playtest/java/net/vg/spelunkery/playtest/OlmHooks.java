package net.vg.spelunkery.playtest;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.vg.playtest.Playtest;

/** Cave olm bucket checks (test only, 26.3). */
public final class OlmHooks {
    private OlmHooks() {}

    /** Right-clicks the nearest cave olm with the main-hand item, the same way a player click does. */
    public static void scoop(ServerPlayer player, String args) {
        Entity olm = null;
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e.getType().toString().contains("cave_olm") && (olm == null || e.distanceToSqr(player) < olm.distanceToSqr(player))) olm = e;
        }
        if (olm == null) { Playtest.note("no cave olm found"); return; }
        InteractionResult result = player.interactOn(olm, InteractionHand.MAIN_HAND, olm.position());
        Playtest.note("scoop: " + result + ", now holding " + player.getMainHandItem().getItem() + ", olm removed: " + olm.isRemoved());
    }

    /** Uses the main-hand item where the player is looking (empties a bucket). */
    public static void release(ServerPlayer player, String args) {
        InteractionResult result = player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
        Playtest.note("release: " + result + ", now holding " + player.getMainHandItem().getItem());
    }
}
