package net.vg.spelunkery.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;

/** Round 4 checks: block states, redstone power, advancements, villager offers, nearby blocks (test only; they find and check, never act). */
public final class R4Hooks {
    private R4Hooks() {}

    private static BlockPos pos(String[] a) {
        return new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
    }

    private static <T> T onServer(Minecraft mc, java.util.function.Function<MinecraftServer, T> f) throws Exception {
        MinecraftServer server = mc.getSingleplayerServer();
        return server.submit(() -> f.apply(server)).get();
    }

    /** expect ...#state x y z TEXT : the block state at x y z (as text) contains TEXT, e.g. open=true or power=3. */
    public static boolean state(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        BlockPos p = pos(a);
        String s = onServer(mc, server -> server.overworld().getBlockState(p).toString());
        Playtest.note("state " + p.toShortString() + " = " + s);
        return s.contains(a[3]);
    }

    /** expect ...#done ADVANCEMENT : the player has the advancement. */
    public static boolean done(Minecraft mc, String args) throws Exception {
        String id = args.trim();
        boolean done = onServer(mc, server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            //#if >=26.1
            var holder = server.getAdvancements().get(net.minecraft.resources.Identifier.parse(id));
            //#elif >=1.20.2
            //var holder = server.getAdvancements().get(net.minecraft.resources.ResourceLocation.parse(id));
            //#else
            //var holder = server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation(id));
            //#endif
            return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
        });
        Playtest.note("advancement " + id + " done=" + done);
        return done;
    }

    /** server ...#offers R : logs every offer of the villagers within R blocks. */
    public static void offers(ServerPlayer player, String args) {
        double r = Double.parseDouble(args.trim());
        ServerLevel level = (ServerLevel) player.level();
        for (Entity e : level.getEntities(player, player.getBoundingBox().inflate(r))) {
            if (!(e instanceof net.minecraft.world.item.trading.Merchant v)) continue;
            StringBuilder b = new StringBuilder("offers " + e.getName().getString() + " " + e.blockPosition().toShortString() + ":");
            for (MerchantOffer o : v.getOffers()) {
                b.append(" [").append(o.getCostA().getCount()).append('x').append(BuiltInRegistries.ITEM.getKey(o.getCostA().getItem()));
                if (!o.getCostB().isEmpty()) b.append(" + ").append(o.getCostB().getCount()).append('x').append(BuiltInRegistries.ITEM.getKey(o.getCostB().getItem()));
                b.append(" -> ").append(o.getResult().getCount()).append('x').append(BuiltInRegistries.ITEM.getKey(o.getResult().getItem())).append(']');
            }
            Playtest.note(b.toString());
        }
    }

    /** expect ...#count x y z R BLOCK MIN : at least MIN blocks of BLOCK within R of x y z; logs the count. */
    public static boolean count(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        BlockPos c = pos(a);
        int r = Integer.parseInt(a[3]);
        String want = a[4].contains(":") ? a[4] : "minecraft:" + a[4];
        int min = Integer.parseInt(a[5]);
        int n = onServer(mc, server -> {
            int k = 0;
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
                BlockState s = server.overworld().getBlockState(p);
                if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals(want)) k++;
            }
            return k;
        });
        Playtest.note("count " + want + " near " + c.toShortString() + " = " + n);
        return n >= min;
    }

    /** server ...#entities R : logs the entities within R blocks and what they wear in the body slot. */
    public static void entities(ServerPlayer player, String args) {
        double r = Double.parseDouble(args.trim());
        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(r))) {
            String extra = "";
            if (e instanceof net.minecraft.world.entity.LivingEntity living) {
                //#if >=1.20.5
                extra = " body=" + living.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
                //#else
                //extra = e instanceof net.minecraft.world.entity.animal.horse.Horse h ? " armor=" + h.getArmor() : "";
                //#endif
            }
            Playtest.note("entity " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()) + extra);
        }
    }

    /** server ...#config KEY : logs the line for KEY in config/spelunkeryconfig.properties. */
    public static void config(ServerPlayer player, String args) {
        try {
            java.nio.file.Path file = java.nio.file.Paths.get("config", "spelunkeryconfig.properties");
            for (String line : java.nio.file.Files.readAllLines(file)) {
                if (line.startsWith(args.trim() + "=") || line.startsWith(args.trim() + " ")) Playtest.note("config " + line);
            }
        } catch (java.io.IOException e) {
            Playtest.note("config read failed: " + e);
        }
    }

    /** server ...#census x1 y1 z1 x2 y2 z2 : logs how many of each block are in the box, by height band. */
    public static void census(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int[] v = new int[6];
        for (int i = 0; i < 6; i++) v[i] = Integer.parseInt(a[i]);
        java.util.Map<String, Integer> total = new java.util.TreeMap<>();
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(v[0], v[1], v[2]), new BlockPos(v[3], v[4], v[5]))) {
            BlockState s = player.level().getBlockState(p);
            if (s.isAir()) continue;
            String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
            total.merge(id, 1, Integer::sum);
            if (!id.equals("minecraft:grass_block")) { minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY()); }
        }
        Playtest.note("census " + total + " y " + minY + ".." + maxY);
    }
}
