package net.vg.spelunkery.playtest;
/* 26.x-only hooks (used by the 26.x art and worldgen scenarios) */
//#if >=26.1

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.vg.playtest.Playtest;

/** Advancement and chest-loot checks (test only). */
public final class AdvHooks {
    private AdvHooks() {}

    /** "advancement-id": opens the advancement screen on that advancement's tab. */
    public static void open(Minecraft mc, String args) {
        ClientAdvancements adv = mc.getConnection().getAdvancements();
        AdvancementHolder holder = adv.get(Identifier.parse(args.trim()));
        Playtest.note("advancement " + args.trim() + (holder == null ? " missing" : " present"));
        AdvancementsScreen screen = new AdvancementsScreen(adv); // playtest-allow: dev scenario (advancements.txt) screenshots; not in release_check
        Playtest.setScreen(mc, screen); // playtest-allow: dev scenario (advancements.txt) screenshots; not in release_check
        if (holder != null) adv.setSelectedTab(holder, true);
    }

    /** "x y z table seed": fills the chest at x y z from a loot table with a fixed seed and logs what it holds. */
    public static void fill(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        ServerLevel level = (ServerLevel) player.level();
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(a[3])), Long.parseLong(a[4]));
            chest.unpackLootTable(player);
            StringBuilder sb = new StringBuilder("chest " + a[3] + " seed " + a[4] + ":");
            for (int i = 0; i < chest.getContainerSize(); i++) if (!chest.getItem(i).isEmpty()) sb.append(' ').append(chest.getItem(i).getCount()).append('x').append(chest.getItem(i).getItem());
            Playtest.note(sb.toString());
        }
    }
}
//#endif
