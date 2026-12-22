package net.vg.spelunkery.playtest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.playtest.Playtest;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.item.ArmorUpgrade;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import net.vg.spelunkery.item.CompassReading;

/** Checks for the gem, egg, compass, rose gold, pewter and advancement batch (test only, every version). */
public final class BatchHooks {
    private BatchHooks() {}

    private static BlockPos pos(String args) {
        String[] a = args.trim().split("\\s+");
        return new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
    }

    private static String id(BlockState state) {
        return state.getBlock().builtInRegistryHolder().unwrapKey().map(Object::toString).orElse("?");
    }

    /** "x y z": logs what has grown on the six sides of the block at x y z. */
    public static void around(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        StringBuilder sb = new StringBuilder("around " + args.trim() + ":");
        for (Direction d : Direction.values()) {
            BlockState s = player.level().getBlockState(p.relative(d));
            if (!s.isAir()) sb.append(" ").append(d.getName()).append("=").append(id(s).replaceAll(".*/ ", "").replace("]", ""));
        }
        Playtest.note(sb.toString());
    }

    /** Logs the items lying within 8 blocks, by type, then removes them. */
    public static void drops(ServerPlayer player, String args) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e instanceof ItemEntity item && e.distanceToSqr(player) < 64) {
                counts.merge(item.getItem().getItem().toString(), item.getItem().getCount(), Integer::sum);
                e.discard();
            }
        }
        Playtest.note("drops " + args.trim() + ": " + counts);
    }

    /** "x y z": mines the block at x y z with a diamond pickaxe, like a player. */
    public static void mine(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        String before = id(player.level().getBlockState(p));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        boolean ok = player.gameMode.destroyBlock(p); // playtest-allow: dev scenarios (batch12/batch13/gear); release_check mines, uses and clicks for real
        Playtest.note("mined " + before.replaceAll(".*/ ", "").replace("]", "") + ": " + ok);
    }

    /** Logs the experience lying around the player, then removes it. */
    public static void xp(ServerPlayer player, String args) {
        int total = 0;
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e instanceof ExperienceOrb orb && e.distanceToSqr(player) < 64) {
                total += orb.getValue();
                e.discard();
            }
        }
        Playtest.note("xp " + args.trim() + ": " + total);
    }

    /** Puts rose-gold-filigreed iron armor on the player. */
    public static void roseArmor(ServerPlayer player, String args) {
        player.setItemSlot(EquipmentSlot.HEAD, ArmorUpgradeHelper.applyUpgrade(new ItemStack(Items.IRON_HELMET), ArmorUpgrade.ROSE_GOLD));
        player.setItemSlot(EquipmentSlot.CHEST, ArmorUpgradeHelper.applyUpgrade(new ItemStack(Items.IRON_CHESTPLATE), ArmorUpgrade.ROSE_GOLD));
        player.setItemSlot(EquipmentSlot.LEGS, ArmorUpgradeHelper.applyUpgrade(new ItemStack(Items.IRON_LEGGINGS), ArmorUpgrade.ROSE_GOLD));
        player.setItemSlot(EquipmentSlot.FEET, ArmorUpgradeHelper.applyUpgrade(new ItemStack(Items.IRON_BOOTS), ArmorUpgrade.ROSE_GOLD));
        Playtest.note("rose gold armor on");
    }

    /** Enchants a plain and a rose gold iron chestplate at level 30 many times and logs the average total enchantment levels. */
    public static void enchanting(ServerPlayer player, String args) {
        ItemStack plain = new ItemStack(Items.IRON_CHESTPLATE);
        ItemStack rose = ArmorUpgradeHelper.applyUpgrade(new ItemStack(Items.IRON_CHESTPLATE), ArmorUpgrade.ROSE_GOLD);
        double a = 0, b = 0;
        for (int i = 0; i < 300; i++) {
            a += levels(player, plain, i);
            b += levels(player, rose, i);
        }
        Playtest.note(String.format("enchant levels at 30 (avg): plain=%.2f rose_gold=%.2f", a / 300.0, b / 300.0));
    }

    private static int levels(ServerPlayer player, ItemStack stack, int seed) {
        int total = 0;
        //#if >=1.21
        var pool = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).listElements()
                .map(h -> (net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>) h);
        for (net.minecraft.world.item.enchantment.EnchantmentInstance e : EnchantmentHelper.selectEnchantment(RandomSource.create(seed), stack, 30, pool)) {
        //#else
        //for (net.minecraft.world.item.enchantment.EnchantmentInstance e : EnchantmentHelper.selectEnchantment(RandomSource.create(seed), stack, 30, false)) {
        //#endif
            //#if >=26.1
            total += e.level();
            //#else
            //total += e.level;
            //#endif
        }
        return total;
    }

    /** "x y z": uses the main-hand item on the top of the block at x y z. */
    public static void useOn(ServerPlayer player, String args) {
        BlockPos p = pos(args);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(p).add(0, 0.5, 0), Direction.UP, p, false);
        Playtest.note("used " + player.getMainHandItem().getItem() + " on " + args.trim() + ": " + player.gameMode.useItemOn(player, (ServerLevel) player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit)); // playtest-allow: dev scenarios (batch12/batch13/gear); release_check mines, uses and clicks for real
    }

    /** Logs the Bronze Compass reading at the player. */
    public static void compass(ServerPlayer player, String args) {
        Playtest.note("compass: " + CompassReading.read((ServerLevel) player.level(), player).getString());
    }

    /** Logs whether the cave life advancements are done. */
    public static void advancements(ServerPlayer player, String args) {
        StringBuilder sb = new StringBuilder("advancements:");
        for (String name : new String[] {"pale_pet", "fed_and_fired", "topping_up", "bright_writing"}) {
            //#if >=1.20.2
            var adv = ((ServerLevel) player.level()).getServer().getAdvancements().get(Spelunkery.id(name));
            //#else
            //var adv = ((ServerLevel) player.level()).getServer().getAdvancements().getAdvancement(Spelunkery.id(name));
            //#endif
            sb.append(" ").append(name).append("=").append(adv == null ? "missing" : String.valueOf(player.getAdvancements().getOrStartProgress(adv).isDone()));
        }
        Playtest.note(sb.toString());
    }

    /** Logs the entity types near the player (spawn egg check). */
    public static void mobs(ServerPlayer player, String args) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Entity e : ((ServerLevel) player.level()).getAllEntities()) {
            if (e.distanceToSqr(player) < 400 && !(e instanceof ServerPlayer) && !(e instanceof ItemEntity)) counts.merge(e.getType().toString(), 1, Integer::sum);
        }
        Playtest.note("mobs " + args.trim() + ": " + counts);
    }

    /** "x1 y1 z1 x2 y2 z2": clears the stone filler in the box, slices the geode left in it through its middle and puts the camera in front of the cut. */
    public static void cutGeode(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int x1 = Integer.parseInt(a[0]), y1 = Integer.parseInt(a[1]), z1 = Integer.parseInt(a[2]);
        int x2 = Integer.parseInt(a[3]), y2 = Integer.parseInt(a[4]), z2 = Integer.parseInt(a[5]);
        ServerLevel level = (ServerLevel) player.level();
        int minX = 999999, minY = 999999, minZ = 999999, maxX = -999999, maxY = -999999, maxZ = -999999;
        for (BlockPos p : BlockPos.betweenClosed(x1, y1, z1, x2, y2, z2)) {
            BlockState s = level.getBlockState(p);
            if (s.is(net.minecraft.world.level.block.Blocks.STONE)) {
                level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            } else if (!s.isAir()) {
                minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
                minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
                minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
            }
        }
        if (minX > maxX) { Playtest.note("no geode in " + args.trim()); return; }
        int midZ = (minZ + maxZ) / 2;
        for (BlockPos p : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, midZ - 1)) {
            level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        int cx = (minX + maxX) / 2, cy = (minY + maxY) / 2;
        Playtest.note("geode " + (maxX - minX + 1) + "x" + (maxY - minY + 1) + "x" + (maxZ - minZ + 1) + " cut at z=" + midZ);
        String tp = "tp @s " + (cx + 0.5) + " " + (cy - 1) + " " + (midZ - 9.5) + " 0 0";
        level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), tp);
    }

    /** "a b c": logs which of the named Spelunkery recipes are loaded. */
    public static void recipes(ServerPlayer player, String args) {
        StringBuilder sb = new StringBuilder("recipes:");
        for (String name : args.trim().split("\\s+")) {
            //#if >=1.21.2
            boolean found = ((ServerLevel) player.level()).recipeAccess().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, Spelunkery.id(name))).isPresent();
            //#else
            //boolean found = player.level().getRecipeManager().byKey(Spelunkery.id(name)).isPresent();
            //#endif
            sb.append(" ").append(name).append("=").append(found);
        }
        Playtest.note(sb.toString());
    }

    /** "x y z": logs the block state at x y z. */
    public static void state(ServerPlayer player, String args) {
        Playtest.note("state " + args.trim() + ": " + player.level().getBlockState(pos(args)));
    }

    /** "x1 y1 z1 x2 y2 z2": counts what a structure placed in the box, and unpacks and lists any chest. */
    public static void survey(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        Map<String, Integer> counts = new TreeMap<>();
        for (BlockPos p : BlockPos.betweenClosed(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]))) {
            BlockState s = level.getBlockState(p);
            if (s.isAir() || s.is(net.minecraft.world.level.block.Blocks.STONE)) continue;
            counts.merge(id(s).replaceAll(".*/ ", "").replace("]", ""), 1, Integer::sum);
            if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity chest) {
                chest.unpackLootTable(player);
                Map<String, Integer> items = new TreeMap<>();
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    ItemStack stack = chest.getItem(i);
                    if (!stack.isEmpty()) items.merge(stack.getItem().toString(), stack.getCount(), Integer::sum);
                }
                Playtest.note("chest at " + p.toShortString() + ": " + items);
            }
        }
        Playtest.note("structure blocks: " + counts);
    }

    /** Eats the main-hand item and logs what is left in hand and whether the player has Night Vision. */
    public static void eat(ServerPlayer player, String args) {
        ItemStack stack = player.getMainHandItem();
        String before = stack.getItem().toString();
        ItemStack left = stack.finishUsingItem(player.level(), player); // playtest-allow: dev scenarios (batch12/batch13/gear); release_check mines, uses and clicks for real
        player.setItemInHand(InteractionHand.MAIN_HAND, left);
        Playtest.note("ate " + before + ": left " + left.getItem() + ", night vision " + player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION));
    }

    /** "radius": counts miner's camps (worn invar anvils) generated around the player. */
    public static void camps(ServerPlayer player, String args) {
        int r = Integer.parseInt(args.trim());
        ServerLevel level = (ServerLevel) player.level();
        BlockPos c = player.blockPosition();
        StringBuilder found = new StringBuilder();
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.getX() - r, -60, c.getZ() - r, c.getX() + r, 40, c.getZ() + r)) {
            if (id(level.getBlockState(p)).contains("damaged_invar_anvil")) {
                n++;
                if (n <= 6) found.append(" ").append(p.toShortString());
            }
        }
        Playtest.note("camps within " + r + ": " + n + found);
    }

    /** "x y z end": with the camp's invar anvil at x y z (it faces along the camp), looks down the camp from one end (0 or 1). */
    public static void campView(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        BlockPos anvil = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        Direction along = level.getBlockState(anvil).getValue(net.minecraft.world.level.block.AnvilBlock.FACING);
        if (a[3].equals("1")) along = along.getOpposite();
        BlockPos centre = anvil.relative(level.getBlockState(anvil).getValue(net.minecraft.world.level.block.AnvilBlock.FACING), 2);
        BlockPos eye = a[3].equals("c") ? centre.relative(along, -1) : centre.relative(along, -7);
        String tp = "tp @s " + (eye.getX() + 0.5) + " " + (eye.getY() + 1) + " " + (eye.getZ() + 0.5) + " " + along.toYRot() + " 18";
        level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), tp);
        Playtest.note("camp at " + anvil.toShortString() + " runs " + along);
    }

    /** "radius step y": the nearest sample of each Spelunkery cave biome around the player. */
    public static void biomes(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int r = Integer.parseInt(a[0]), step = Integer.parseInt(a[1]), y = Integer.parseInt(a[2]);
        ServerLevel level = (ServerLevel) player.level();
        BlockPos c = player.blockPosition();
        Map<String, String> nearest = new TreeMap<>();
        Map<String, Integer> dist = new TreeMap<>();
        for (int dx = -r; dx <= r; dx += step) {
            for (int dz = -r; dz <= r; dz += step) {
                BlockPos p = new BlockPos(c.getX() + dx, y, c.getZ() + dz);
                String b = level.getBiome(p).unwrapKey().map(k -> k.toString()).orElse("?");
                if (!b.contains("spelunkery")) continue;
                int d = dx * dx + dz * dz;
                String key = b.replaceAll(".*spelunkery:", "").replace("]", "");
                if (!dist.containsKey(key) || d < dist.get(key)) {
                    dist.put(key, d);
                    nearest.put(key, p.getX() + " " + p.getZ());
                }
            }
        }
        Playtest.note("biomes: " + nearest);
    }

    /** "radius": finds the cave structures around the player by a block only each one uses. */
    public static void structs(ServerPlayer player, String args) {
        int r = Integer.parseInt(args.trim());
        ServerLevel level = (ServerLevel) player.level();
        BlockPos c = player.blockPosition();
        Map<String, String> found = new TreeMap<>();
        Map<String, Integer> counts = new TreeMap<>();
        for (BlockPos p : BlockPos.betweenClosed(c.getX() - r, -60, c.getZ() - r, c.getX() + r, 150, c.getZ() + r)) {
            String id = id(level.getBlockState(p));
            String kind = id.contains("lectern") && p.getY() < 50 ? "hut" : id.contains("lava_cauldron") ? "smelter" : id.contains("sea_pickle") && p.getY() < 50 ? "ruin"
                    : id.contains("stripped_spruce_log") ? "shaft" : id.contains("damaged_invar_anvil") ? "camp" : null;
            if (kind == null) continue;
            String at = p.getX() + " " + p.getY() + " " + p.getZ();
            if (kind.equals("shaft")) {
                // count each shaft once by its column
                String col = "shaft@" + (p.getX() >> 3) + "," + (p.getZ() >> 3);
                if (found.containsKey(col)) continue;
                found.put(col, at);
                counts.merge(kind, 1, Integer::sum);
                continue;
            }
            counts.merge(kind, 1, Integer::sum);
            found.merge(kind, at, (o, n) -> o.length() > 120 ? o : o + " | " + n);
        }
        Playtest.note("structures within " + r + ": " + counts + " " + found);
    }

    /** "kind x y z ox oy oz": finds the structure's middle by its main block near x y z, then looks at it from that offset. */
    public static void shot(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        String sig = switch (a[0]) { case "hut" -> "mushroom_stem"; case "smelter" -> "cinder_bricks"; case "ruin" -> "spelunkery:marble_tiles"; case "shaftb" -> "spelunkery:rope"; default -> "minecraft:stripped_spruce_log"; };
        int x = Integer.parseInt(a[1]), y = Integer.parseInt(a[2]), z = Integer.parseInt(a[3]);
        int down = a[0].equals("shaft") ? 0 : 8, up = a[0].equals("shaft") ? 160 : 8;
        boolean shaft = a[0].startsWith("shaft");
        if (shaft) down = 90;
        long sx = 0, sy = 0, sz = 0, n = 0;
        int minY = 999, maxY = -999;
        for (BlockPos p : BlockPos.betweenClosed(x - 8, y - down, z - 8, x + 8, shaft ? up : y + up, z + 8)) {
            if (id(level.getBlockState(p)).contains(sig)) { sx += p.getX(); sy += p.getY(); sz += p.getZ(); n++; minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY()); }
        }
        if (n == 0) { Playtest.note("shot: no " + sig + " near " + x + " " + y + " " + z); return; }
        double cx = sx / (double) n + 0.5, cy = a[0].equals("shaft") ? maxY + 3 : a[0].equals("shaftb") ? minY : sy / (double) n, cz = sz / (double) n + 0.5;
        double ox, oy, oz;
        Playtest.note("shot " + a[0] + " y " + minY + ".." + maxY + String.format(java.util.Locale.ROOT, " middle %.1f %.1f %.1f", cx, cy, cz) + " (" + n + ")");
        if (a[4].equals("auto")) {
            // a camera spot in open cave air that can see the middle: the farthest one, or the farthest well round from it
            int k = Integer.parseInt(a[5]);
            Vec3 centre = new Vec3(cx, cy + 1.5, cz);
            java.util.List<double[]> spots = new java.util.ArrayList<>();
            for (int ang = 0; ang < 360; ang += 15) {
                double rad = Math.toRadians(ang);
                search:
                for (int dist : new int[] {13, 11, 9, 7, 5}) {
                    for (int h : new int[] {4, 6, 2, 8, 1}) {
                        Vec3 eye = new Vec3(cx + Math.cos(rad) * dist, cy + h, cz + Math.sin(rad) * dist);
                        BlockPos at = BlockPos.containing(eye);
                        if (!level.getBlockState(at).isAir() || !level.getBlockState(at.above()).isAir() || !level.getBlockState(at.below()).isAir()) continue;
                        BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(eye, centre, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
                        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS && hit.getLocation().distanceTo(centre) > 4.5) continue;
                        spots.add(new double[] {ang, dist, eye.x - cx, eye.y - cy, eye.z - cz});
                        break search;
                    }
                }
            }
            if (spots.isEmpty()) { Playtest.note("shot: no open view of " + a[0]); return; }
            spots.sort((p1, p2) -> Double.compare(p2[1], p1[1]));
            double[] pick = spots.get(0);
            if (k == 1) {
                for (double[] sp : spots) {
                    double diff = Math.abs(((sp[0] - spots.get(0)[0]) % 360 + 540) % 360 - 180);
                    if (diff >= 100) { pick = sp; break; }
                }
            }
            ox = pick[2]; oy = pick[3]; oz = pick[4];
        } else {
            ox = Double.parseDouble(a[4]); oy = Double.parseDouble(a[5]); oz = Double.parseDouble(a[6]);
        }
        double ex = cx + ox, ey = cy + oy, ez = cz + oz;
        float yaw = (ox == 0 && oz == 0) ? 0 : (float) Math.toDegrees(Math.atan2(-(cx - ex), cz - ez));
        float pitch = (ox == 0 && oz == 0) ? 15 : (float) Math.toDegrees(Math.atan2(ey - cy - 1, Math.sqrt(ox * ox + oz * oz)));
        String tp = String.format(java.util.Locale.ROOT, "tp @s %.2f %.2f %.2f %.1f %.1f", ex, ey, ez, yaw, pitch);
        level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), tp);
        Playtest.note("shot " + a[0] + " y " + minY + ".." + maxY + " centre " + String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", cx, cy, cz) + " (" + n + " blocks)");
    }
}
