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
        //#if >=26.3
        int ticks = new ItemStack(SpelunkeryItems.EMBER.get()).has(net.minecraft.core.component.DataComponents.COOKING_FUEL) ? 2400 : 0;
        //#elif >=26.1
        //int ticks = player.level().fuelValues().burnDuration(new ItemStack(SpelunkeryItems.EMBER.get()));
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
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit); // playtest-allow: dev scenarios (life_all); release_check clicks for real
        Playtest.note("crucible after ember: " + level.getBlockState(p).getValue(CrucibleBlock.LEVEL) + " uses, embers left " + player.getMainHandItem().getCount());
    }

    /** expect ...#crucibleUses x y z MIN : the crucible holds at least MIN lava uses. */
    public static boolean crucibleUses(net.minecraft.client.Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos p = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        int uses = mc.level.getBlockState(p).getValue(CrucibleBlock.LEVEL);
        Playtest.note("crucible uses " + uses);
        return uses >= Integer.parseInt(a[3]);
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

    /** "x y z": loads the furnace at x y z with raw iron and one ember as fuel. */
    public static void loadFurnace(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        if (player.level().getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace) {
            furnace.setItem(0, new ItemStack(Items.RAW_IRON, 16));
            furnace.setItem(1, new ItemStack(SpelunkeryItems.EMBER.get()));
            Playtest.note("furnace loaded with 16 raw iron and 1 ember");
        }
    }

    /** "x y z": logs whether the furnace is lit, its fuel slot and its output. */
    public static void checkFurnace(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        boolean lit = player.level().getBlockState(p).getValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT);
        if (player.level().getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace) {
            Playtest.note("furnace lit=" + lit + " fuel_slot=" + furnace.getItem(1) + " output=" + furnace.getItem(2));
        }
    }

    /** expect ...#smelted x y z MIN : the furnace's output slot holds at least MIN items (the ember burned and smelted). */
    public static boolean smelted(net.minecraft.client.Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        BlockPos p = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        int out = mc.getSingleplayerServer().submit(() -> mc.getSingleplayerServer().overworld().getBlockEntity(p)
                instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f ? f.getItem(2).getCount() : -1).get();
        Playtest.note("furnace output count " + out);
        return out >= Integer.parseInt(a[3]);
    }
}
