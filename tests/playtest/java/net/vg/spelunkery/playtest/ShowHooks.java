package net.vg.spelunkery.playtest;
/* 26.x-only hooks (used by the 26.x art and worldgen scenarios) */
//#if >=26.1

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.vg.playtest.Playtest;
import net.vg.spelunkery.item.ArmorUpgrade;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import net.vg.spelunkery.item.MinerHelmetGem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import net.vg.spelunkery.registry.SpelunkeryItems;

/** Showcase helpers: item frames, armor stands, creative tab (test only). */
public final class ShowHooks {
    private ShowHooks() {}

    /** "id", "up:nickel:minecraft:iron_chestplate" or "gem:ruby". */
    static ItemStack stack(String token) {
        if (token.equals("-")) return ItemStack.EMPTY;
        if (token.startsWith("gem:")) {
            ItemStack h = new ItemStack(SpelunkeryItems.MINERS_HELMET.get());
            return token.equals("gem:none") ? h : MinerHelmetHelper.socket(h, MinerHelmetGem.valueOf(token.substring(4).toUpperCase()));
        }
        if (token.startsWith("up:")) {
            String[] p = token.split(":", 3);
            return ArmorUpgradeHelper.applyUpgrade(stack(p[2]), ArmorUpgrade.byId(p[1]));
        }
        ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(token)));
        if (s.isEmpty()) Playtest.note("missing item " + token);
        return s;
    }

    /** "x y z perRow tokens...": frames on the north face of a wall, left to right then downwards. */
    public static void frames(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int x = Integer.parseInt(a[0]), y = Integer.parseInt(a[1]), z = Integer.parseInt(a[2]), per = Integer.parseInt(a[3]);
        ServerLevel level = (ServerLevel) player.level();
        for (int i = 4; i < a.length; i++) {
            int n = i - 4;
            /* player looks south (+z); frames face north; left on screen = +x */
            BlockPos pos = new BlockPos(x - (n % per), y - (n / per), z);
            ItemFrame frame = new ItemFrame(level, pos, Direction.NORTH);
            frame.setItem(stack(a[i]), false);
            level.addFreshEntity(frame);
        }
        Playtest.note("frames " + (a.length - 4));
    }

    /** "x y z yaw head chest legs feet". */
    public static void stand(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        ArmorStand s = new ArmorStand(level, Double.parseDouble(a[0]), Double.parseDouble(a[1]), Double.parseDouble(a[2]));
        s.setYRot(Float.parseFloat(a[3]));
        s.setYBodyRot(Float.parseFloat(a[3]));
        s.setYHeadRot(Float.parseFloat(a[3]));
        s.setItemSlot(EquipmentSlot.HEAD, stack(a[4]));
        s.setItemSlot(EquipmentSlot.CHEST, stack(a[5]));
        s.setItemSlot(EquipmentSlot.LEGS, stack(a[6]));
        s.setItemSlot(EquipmentSlot.FEET, stack(a[7]));
        if (a.length > 8) {
            s.setShowArms(true);
            s.setItemSlot(EquipmentSlot.MAINHAND, stack(a[8]));
            s.setRightArmPose(new net.minecraft.core.Rotations(-60F, 0F, 0F));
            if (a.length > 9) {
                s.setItemSlot(EquipmentSlot.OFFHAND, stack(a[9]));
                s.setLeftArmPose(new net.minecraft.core.Rotations(-40F, 0F, 0F));
            }
        }
        level.addFreshEntity(s);
    }

    /** "x y z id count id count ...": fills a foundry's slots in order. */
    public static void foundry(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        if (!(player.level().getBlockEntity(pos) instanceof net.vg.spelunkery.block.entity.FoundryBlockEntity foundry)) {
            Playtest.note("no foundry at " + pos);
            return;
        }
        for (int i = 3, slot = 0; i + 1 < a.length; i += 2, slot++) {
            ItemStack s = stack(a[i]);
            s.setCount(Integer.parseInt(a[i + 1]));
            foundry.setItem(slot, s);
        }
    }

    public static void fly(ServerPlayer player, String args) {
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
    }

    public static void openCreative(Minecraft mc, String args) {
        Playtest.setScreen(mc, new CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), false)); // playtest-allow: showcase footage only
    }

    /** "fraction": select the Spelunkery tab and scroll. */
    public static void creativeTab(Minecraft mc, String args) throws Exception {
        if (!(Playtest.screen(mc) instanceof CreativeModeInventoryScreen screen)) throw new IllegalStateException("no creative screen");
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.fromNamespaceAndPath("spelunkery", "spelunkery"));
        Method select = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", CreativeModeTab.class);
        select.setAccessible(true);
        Field selected = CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
        selected.setAccessible(true);
        Method switchPage = null;
        for (Method m : screen.getClass().getMethods()) if (m.getName().equals("switchToPage") && m.getParameterCount() == 1) switchPage = m;
        for (int page = 0; page < 10; page++) {
            if (switchPage != null) { try { switchPage.invoke(screen, page); } catch (Exception e) { break; } }
            select.invoke(screen, tab);
            if (selected.get(null) == tab) { Playtest.note("tab on page " + page); break; }
        }
        float f = Float.parseFloat(args.trim());
        Field offs = CreativeModeInventoryScreen.class.getDeclaredField("scrollOffs");
        offs.setAccessible(true);
        offs.setFloat(screen, f); // playtest-allow: showcase footage only
        screen.getMenu().scrollTo(f);
        Playtest.note("tab " + tab.getDisplayName().getString() + " items " + tab.getDisplayItems().size());
    }
}
//#endif
