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

/** Glow mucus checks (test only). */
public final class MucusHooks {
    private MucusHooks() {}

    /** "x y z": writes a line on the sign (setup: glow ink only takes on a sign with writing). */
    public static void write(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        ServerLevel level = (ServerLevel) player.level();
        if (level.getBlockEntity(pos) instanceof SignBlockEntity blank) {
            net.minecraft.network.chat.Component line = net.minecraft.network.chat.Component.literal("Glow Mucus");
            //#if >=26.3
            java.util.List<net.minecraft.network.chat.Component> lines = java.util.List.of(net.minecraft.network.chat.Component.empty(), line, net.minecraft.network.chat.Component.empty(), net.minecraft.network.chat.Component.empty());
            blank.setText(new net.minecraft.world.level.block.entity.SignText(lines, lines, net.minecraft.world.item.DyeColor.BLACK, false), net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
            blank.setText(new net.minecraft.world.level.block.entity.SignText(lines, lines, net.minecraft.world.item.DyeColor.BLACK, false), net.minecraft.world.level.block.entity.SignTextSlot.BACK);
            //#else
            //blank.setText(blank.getFrontText().setMessage(1, line), true);
            //blank.setText(blank.getBackText().setMessage(1, line), false);
            //#endif
        }
    }

    /** expect ...#glows x y z : the sign's text glows (the client's copy). */
    public static boolean glows(net.minecraft.client.Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        //#if >=26.3
        boolean glowing = mc.level.getBlockEntity(pos) instanceof SignBlockEntity sign && (sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasGlowingText() || sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.BACK).hasGlowingText());
        //#else
        //boolean glowing = mc.level.getBlockEntity(pos) instanceof SignBlockEntity sign && (sign.getFrontText().hasGlowingText() || sign.getBackText().hasGlowingText());
        //#endif
        Playtest.note("sign text glowing: " + glowing);
        return glowing;
    }

    /** "x y z": right-clicks the sign at x y z with the main-hand item through the normal server use path, then logs whether its text glows. */
    public static void useOnSign(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        ServerLevel level = (ServerLevel) player.level();
        // glow ink only takes on a sign that has writing
        if (level.getBlockEntity(pos) instanceof SignBlockEntity blank) {
            net.minecraft.network.chat.Component line = net.minecraft.network.chat.Component.literal("Glow Mucus");
            //#if >=26.3
            java.util.List<net.minecraft.network.chat.Component> lines = java.util.List.of(net.minecraft.network.chat.Component.empty(), line, net.minecraft.network.chat.Component.empty(), net.minecraft.network.chat.Component.empty());
            blank.setText(new net.minecraft.world.level.block.entity.SignText(lines, lines, net.minecraft.world.item.DyeColor.BLACK, false), net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
            blank.setText(new net.minecraft.world.level.block.entity.SignText(lines, lines, net.minecraft.world.item.DyeColor.BLACK, false), net.minecraft.world.level.block.entity.SignTextSlot.BACK);
            //#else
            //blank.setText(blank.getFrontText().setMessage(1, line), true);
            //blank.setText(blank.getBackText().setMessage(1, line), false);
            //#endif
        }
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        InteractionResult result = player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit); // playtest-allow: dev scenarios (mucus_b, mucus_olm); release_check clicks for real
        //#if >=26.3
        boolean glowing = level.getBlockEntity(pos) instanceof SignBlockEntity sign && (sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasGlowingText() || sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.BACK).hasGlowingText());
        //#else
        //boolean glowing = level.getBlockEntity(pos) instanceof SignBlockEntity sign && (sign.getFrontText().hasGlowingText() || sign.getBackText().hasGlowingText());
        //#endif
        Playtest.note("used " + player.getMainHandItem().getItem() + " on sign: " + result + ", glowing text: " + glowing);
    }
}
