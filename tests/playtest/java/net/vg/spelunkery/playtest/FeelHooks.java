package net.vg.spelunkery.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.vg.playtest.Playtest;
import net.vg.spelunkery.block.entity.FoundryBlockEntity;

/** Checks for tags, the foundry, furnace output and piglins (test only; they find and check, never act). */
public final class FeelHooks {
    private FeelHooks() {}

    private static BlockPos pos(String[] a) {
        return new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
    }

    private static String id(ItemStack stack) {
        return stack.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static BlockEntity serverBlockEntity(Minecraft mc, BlockPos p) throws Exception {
        return mc.getSingleplayerServer().submit(() -> mc.getSingleplayerServer().overworld().getBlockEntity(p)).get();
    }

    /** expect ...#foundryOut x y z ITEM MIN : the foundry output holds at least MIN of ITEM; logs every slot. */
    public static boolean foundryOut(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        BlockPos p = pos(a);
        String slots = mc.getSingleplayerServer().submit(() -> {
            if (!(mc.getSingleplayerServer().overworld().getBlockEntity(p) instanceof FoundryBlockEntity f)) return "no foundry";
            StringBuilder b = new StringBuilder();
            for (int s = 0; s <= FoundryBlockEntity.OUTPUT_SLOT; s++) b.append(s).append('=').append(f.getItem(s).getCount()).append('x').append(id(f.getItem(s))).append(' ');
            return b + "progress=" + f.getData().get(0) + "/" + f.getData().get(1);
        }).get();
        Playtest.note("foundry " + slots);
        String want = a[3].contains(":") ? a[3] : "spelunkery:" + a[3];
        return slots.contains("3=") && slots.matches(".*3=(\\d+)x" + java.util.regex.Pattern.quote(want) + ".*")
                && Integer.parseInt(slots.replaceAll(".*3=(\\d+)x.*", "$1")) >= Integer.parseInt(a[4]);
    }

    /** expect ...#furnaceOut x y z ITEM : the furnace output slot holds ITEM. */
    public static boolean furnaceOut(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        BlockEntity be = serverBlockEntity(mc, pos(a));
        String out = be instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f
                ? f.getItem(2).getCount() + "x" + id(f.getItem(2)) : "no furnace";
        Playtest.note("furnace output " + out);
        return out.endsWith(a[3]);
    }

    /** "item item ...": logs the minecraft: and c: item tags each item is in. */
    public static void tags(ServerPlayer player, String args) {
        for (String name : args.trim().split("\\s+")) {
            Item item = BuiltInRegistries.ITEM.getOptional(net.vg.spelunkery.Spelunkery.id(name)).orElse(null);
            if (item == null) {
                Playtest.note("tags " + name + ": no such item");
                continue;
            }
            java.util.List<String> tags = new java.util.ArrayList<>();
            item.builtInRegistryHolder().tags().forEach(tag -> {
                String s = tag.toString().replaceAll(".*/ ", "").replace("]", "");
                if (!s.startsWith("spelunkery:")) tags.add(s);
            });
            java.util.Collections.sort(tags);
            Playtest.note("tags " + name + ": " + tags);
        }
    }

    /** The nearest piglin within 24 blocks of the player, as "targets=yes|no offhand=ITEM", or "no piglin". */
    private static String piglinState(Minecraft mc) throws Exception {
        return mc.getSingleplayerServer().submit(() -> {
            ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            net.minecraft.world.entity.Mob piglin = null;
            double best = Double.MAX_VALUE;
            for (net.minecraft.world.entity.Mob mob : player.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(24))) {
                if (!"minecraft:piglin".equals(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString())) continue;
                double d = mob.distanceToSqr(player);
                if (d < best) { best = d; piglin = mob; }
            }
            if (piglin == null) return "no piglin";
            boolean targets = piglin.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET)
                    .map(t -> t == player).orElse(false);
            return "targets=" + (targets ? "yes" : "no") + " offhand=" + id(piglin.getOffhandItem());
        }).get();
    }

    /** expect ...#piglinTargets yes|no : whether the nearest piglin has the player as its attack target. */
    public static boolean piglinTargets(Minecraft mc, String args) throws Exception {
        String state = piglinState(mc);
        Playtest.note("piglin " + state);
        return state.contains("targets=" + args.trim());
    }

    /** expect ...#piglinHolds ITEM : the nearest piglin holds ITEM in its off hand (admiring it). */
    public static boolean piglinHolds(Minecraft mc, String args) throws Exception {
        String state = piglinState(mc);
        Playtest.note("piglin " + state);
        String want = args.trim().contains(":") ? args.trim() : "spelunkery:" + args.trim();
        return state.endsWith("offhand=" + want);
    }

    /** Logs whether piglins treat the player's armor as gold. */
    public static void piglinSafe(ServerPlayer player, String args) {
        //#if >=26.1
        boolean safe = net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingSafeArmor(player);
        //#else
        //boolean safe = net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingGold(player);
        //#endif
        Playtest.note("piglins see gold armor on the player: " + safe + " " + args.trim());
    }
}
