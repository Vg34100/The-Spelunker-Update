package net.vg.spelunkery.playtest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.playtest.Playtest;

/** Glow mucus checks (test only, 26.3). */
public final class MucusHooks {
    private MucusHooks() {}

    /** "x y z": right-clicks the sign at x y z with the main-hand item through the normal server use path, then logs whether its text glows. */
    public static void useOnSign(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        ServerLevel level = (ServerLevel) player.level();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        InteractionResult result = player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        boolean glowing = level.getBlockEntity(pos) instanceof SignBlockEntity sign && sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasGlowingText();
        Playtest.note("used " + player.getMainHandItem().getItem() + " on sign: " + result + ", glowing text: " + glowing);
    }
}
