package net.vg.spelunkery.playtest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.playtest.Playtest;
import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.gameplay.CaveLifeSpawner;
import net.vg.spelunkery.registry.SpelunkeryItems;

/** Cave life checks that run on every version (test only). */
public final class LifeHooks {
    private LifeHooks() {}

    private static BlockPos pos(String args) {
        String[] a = args.trim().split("\\s+");
        return new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
    }

    /** "x y z": drops two coal at x y z. */
    public static void dropCoal(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        ServerLevel level = (ServerLevel) player.level();
        ItemEntity item = new ItemEntity(level, p.getX() + 0.5D, p.getY() + 0.2D, p.getZ() + 0.5D, new ItemStack(Items.COAL, 2));
        item.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(item);
        Playtest.note("dropped 2 coal at " + args.trim());
    }

    /** Logs how many coal and ember items lie in the world. */
    public static void items(ServerPlayer player, String args) {
        int coal = 0, ember = 0;
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e instanceof ItemEntity item) {
                if (item.getItem().is(Items.COAL)) coal += item.getItem().getCount();
                if (item.getItem().is(SpelunkeryItems.EMBER.get())) ember += item.getItem().getCount();
            }
        }
        Playtest.note("items " + args.trim() + ": coal=" + coal + " ember=" + ember);
    }

    /** Logs the ember's furnace burn time (ticks; 200 per item smelted). */
    public static void fuel(ServerPlayer player, String args) {
        //#if >=26.1
        int ticks = dev.architectury.registry.fuel.FuelRegistry.get(new ItemStack(SpelunkeryItems.EMBER.get()), (ServerLevel) player.level());
        //#else
        //int ticks = dev.architectury.registry.fuel.FuelRegistry.get(new ItemStack(SpelunkeryItems.EMBER.get()));
        //#endif
        Playtest.note("ember burn time: " + ticks + " ticks = " + (ticks / 200) + " items");
    }

    /** "x y z": uses an ember from the main hand on the crucible at x y z, then logs its lava uses. */
    public static void emberCrucible(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        ServerLevel level = (ServerLevel) player.level();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SpelunkeryItems.EMBER.get(), 4));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false);
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        Playtest.note("crucible after ember: " + level.getBlockState(p).getValue(CrucibleBlock.LEVEL) + " uses, embers left " + player.getMainHandItem().getCount());
    }

    /** Logs the critters (snail, beetle, crab, moth) within 64 blocks, by type. */
    public static void critters(ServerPlayer player, String args) {
        java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (CaveLifeSpawner.isCritter(e.getType()) && e.distanceToSqr(player) < 64 * 64) {
                counts.merge(e.getType().toString(), 1, Integer::sum);
            }
        }
        Playtest.note("critters " + args.trim() + ": " + counts);
    }
}
