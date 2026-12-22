package net.vg.spelunkery.playtest;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.vg.playtest.Playtest;

/** Cave olm bucket checks (test only). */
public final class OlmHooks {
    private OlmHooks() {}

    /** Right-clicks the nearest cave olm with the main-hand item, the same way a player click does. */
    public static void scoop(ServerPlayer player, String args) {
        Entity olm = null;
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e.getType().toString().contains("cave_olm") && (olm == null || e.distanceToSqr(player) < olm.distanceToSqr(player))) olm = e;
        }
        if (olm == null) { Playtest.note("no cave olm found"); return; }
        //#if >=26.1
        InteractionResult result = player.interactOn(olm, InteractionHand.MAIN_HAND, olm.position()); // playtest-allow: dev scenarios (mucus_olm, olm_*); release_check scoops with a real click
        //#else
        //InteractionResult result = player.interactOn(olm, InteractionHand.MAIN_HAND); // playtest-allow: dev scenarios (mucus_olm, olm_*); release_check scoops with a real click
        //#endif
        Playtest.note("scoop: " + result + ", now holding " + player.getMainHandItem().getItem() + ", olm removed: " + olm.isRemoved());
    }

    /** Uses the main-hand item where the player is looking (empties a bucket). */
    public static void release(ServerPlayer player, String args) {
        InteractionResult result = player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND); // playtest-allow: dev scenarios (mucus_olm, olm_*); release_check scoops with a real click
        Playtest.note("release: " + result + ", now holding " + player.getMainHandItem().getItem());
    }

    /** Sends every hostile mob walking to "x y z". */
    public static void walk(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        double x = Double.parseDouble(a[0]), y = Double.parseDouble(a[1]), z = Double.parseDouble(a[2]);
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e instanceof Mob m && e instanceof Enemy && e.distanceToSqr(player) < 900) m.getNavigation().moveTo(x, y, z, 1.0D);
        }
    }

    /** Logs whether the redstone lamp at "x y z" is lit. */
    public static void lamp(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        StringBuilder mobs = new StringBuilder();
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e instanceof Enemy && e.distanceToSqr(player) < 900) mobs.append(String.format(" zombie x=%.1f z=%.1f", e.getX(), e.getZ()));
        }
        Playtest.note("lamp lit: " + player.level().getBlockState(pos).getValue(RedstoneLampBlock.LIT) + mobs);
    }

    /** Logs each olm's x position and the light where it is. */
    public static void olms(ServerPlayer player, String args) {
        StringBuilder sb = new StringBuilder("olms " + args.trim() + ":");
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e.getType().toString().contains("cave_olm")) {
                sb.append(String.format(" [x=%.1f light=%d]", e.getX(), player.level().getMaxLocalRawBrightness(e.blockPosition())));
            }
        }
        Playtest.note(sb.toString());
    }
}
