package net.vg.spelunkery.playtest;
/* 26.x-only hooks (used by the 26.x art and worldgen scenarios) */
//#if >=26.3

import com.mojang.datafixers.util.Pair;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.playtest.Playtest;

/** Biome showcase camera: the biggest cavern in the middle of a biome patch (test only). */
public final class CavernHooks {
    private CavernHooks() {}

    private static final int R = 36, H = 26;
    private static List<BlockPos> cavern = List.of();
    private static ServerLevel cavernLevel;

    private static net.minecraft.world.level.biome.BiomeResolver resolver;

    private static boolean in(ServerLevel level, Identifier id, int x, int y, int z) {
        if (resolver == null) resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
        return resolver.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(id);
    }

    /** "biome ox oz": find the patch nearest (ox, oz), move to its middle, flood the biggest air pocket. */
    public static void find(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        Identifier id = Identifier.parse(a[0]);
        int ox = a.length > 2 ? Integer.parseInt(a[1]) : 0, oz = a.length > 2 ? Integer.parseInt(a[2]) : 0;
        ServerLevel level = (ServerLevel) player.level();
        Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(h -> h.is(id), new BlockPos(ox, 0, oz), 6400, 32, 32);
        if (found == null) { Playtest.note("biome " + id + " not found"); return; }
        BlockPos c = found.getFirst();
        /* walk to the middle of the patch: centroid of in-biome noise samples, twice */
        for (int pass = 0; pass < 3; pass++) {
            long sx = 0, sy = 0, sz = 0, n = 0;
            for (int dx = -128; dx <= 128; dx += 8) for (int dz = -128; dz <= 128; dz += 8) for (int dy = -40; dy <= 40; dy += 8) {
                int x = c.getX() + dx, y = c.getY() + dy, z = c.getZ() + dz;
                if (y < level.getMinY() + 4) continue;
                if (in(level, id, x, y, z)) { sx += x; sy += y; sz += z; n++; }
            }
            if (n == 0) break;
            c = new BlockPos((int) (sx / n), (int) (sy / n), (int) (sz / n));
        }
        List<BlockPos> best = new ArrayList<>();
        for (int[] o : new int[][]{{0, 0, 0}, {40, 0, 0}, {-40, 0, 0}, {0, 0, 40}, {0, 0, -40}, {0, 20, 0}, {0, -20, 0}, {40, 0, 40}, {-40, 0, -40}}) {
            List<BlockPos> got = flood(level, id, c.offset(o[0], o[1], o[2]));
            if (got.size() > best.size()) best = got;
            if (best.size() > 5000) break;
        }
        cavern = best; cavernLevel = level;
        Playtest.note("biome " + id + " middle " + c + " cavern " + best.size() + " air blocks");
    }

    private static List<BlockPos> flood(ServerLevel level, Identifier id, BlockPos c) {
        int W = 2 * R + 1, HH = 2 * H + 1;
        byte[] state = new byte[W * W * HH]; // 0 unknown, 1 air in biome, 2 solid/out, 3 visited
        for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) for (int dy = -H; dy <= H; dy++) {
            BlockPos p = c.offset(dx, dy, dz);
            boolean air = level.getBlockState(p).isAir() && in(level, id, p.getX(), p.getY(), p.getZ());
            state[((dx + R) * W + (dz + R)) * HH + (dy + H)] = (byte) (air ? 1 : 2);
        }
        List<BlockPos> best = new ArrayList<>();
        int[][] nb = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for (int i = 0; i < state.length; i++) {
            if (state[i] != 1) continue;
            List<BlockPos> comp = new ArrayList<>();
            ArrayDeque<int[]> q = new ArrayDeque<>();
            int y0 = i % HH, z0 = (i / HH) % W, x0 = i / HH / W;
            q.add(new int[]{x0, z0, y0}); state[i] = 3;
            while (!q.isEmpty()) {
                int[] v = q.poll();
                comp.add(c.offset(v[0] - R, v[2] - H, v[1] - R));
                for (int[] d : nb) {
                    int x = v[0] + d[0], y = v[2] + d[1], z = v[1] + d[2];
                    if (x < 0 || z < 0 || y < 0 || x >= W || z >= W || y >= HH) continue;
                    int j = (x * W + z) * HH + y;
                    if (state[j] == 1) { state[j] = 3; q.add(new int[]{x, z, y}); }
                }
            }
            if (comp.size() > best.size()) best = comp;
        }
        return best;
    }

    private static Vec3 centroid() {
        double x = 0, y = 0, z = 0;
        for (BlockPos p : cavern) { x += p.getX(); y += p.getY(); z += p.getZ(); }
        return new Vec3(x / cavern.size() + 0.5, y / cavern.size() + 0.5, z / cavern.size() + 0.5);
    }

    private static void look(ServerPlayer player, Vec3 from, Vec3 at) {
        Vec3 d = at.subtract(from);
        float yaw = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))));
        player.teleportTo(cavernLevel, from.x, from.y - player.getEyeHeight(), from.z, Set.<Relative>of(), yaw, pitch, true);
    }

    /** "k": inside view number k: from far, high spots of the cavern with a clear line across it. */
    public static void view(ServerPlayer player, String args) {
        if (cavern.isEmpty()) { Playtest.note("no cavern"); return; }
        int k = args.isBlank() ? 0 : Integer.parseInt(args.trim());
        Vec3 mid = centroid();
        java.util.Random r = new java.util.Random(7);
        List<Object[]> cands = new ArrayList<>();
        for (int i = 0; i < 1500; i++) {
            BlockPos p = cavern.get(r.nextInt(cavern.size()));
            Vec3 eye = Vec3.atCenterOf(p);
            /* look past the middle, a little downwards */
            Vec3 dir = mid.subtract(eye); dir = new Vec3(dir.x, 0, dir.z);
            if (dir.lengthSqr() < 1) continue;
            dir = dir.normalize();
            Vec3 at = eye.add(dir.scale(30)).add(0, -7, 0);
            double clear = 1e9;
            for (double turn : new double[]{0, 0.45, -0.45}) {
                Vec3 dd = at.subtract(eye).yRot((float) turn);
                HitResult hit = cavernLevel.clip(new ClipContext(eye, eye.add(dd), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
                clear = Math.min(clear, hit.getLocation().distanceTo(eye) * (turn == 0 ? 1 : 1.3));
            }
            int ceiling = 0;
            while (ceiling < 4 && cavernLevel.getBlockState(p.above(ceiling + 1)).isAir()) ceiling++;
            cands.add(new Object[]{eye, at, clear + (ceiling >= 1 ? 2 : 0)});
        }
        cands.sort((x, y) -> Double.compare((double) y[2], (double) x[2]));
        List<Object[]> picked = new ArrayList<>();
        for (Object[] cnd : cands) {
            if (picked.stream().anyMatch(q -> ((Vec3) q[0]).distanceTo((Vec3) cnd[0]) < 12)) continue;
            picked.add(cnd);
            if (picked.size() > k) break;
        }
        Object[] s = picked.get(Math.min(k, picked.size() - 1));
        look(player, (Vec3) s[0], (Vec3) s[1]);
        Playtest.note("view " + k + " clear " + s[2]);
    }

    /** "side": take the roof off the cavern and look down into it from one side (0-3). */
    public static void cutaway(ServerPlayer player, String args) {
        if (cavern.isEmpty()) { Playtest.note("no cavern"); return; }
        int side = args.isBlank() ? 0 : Integer.parseInt(args.trim());
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (BlockPos p : cavern) {
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
            maxY = Math.max(maxY, p.getY());
        }
        int cut = (int) Math.floor(centroid().y) + 3;
        int M = 18;
        for (int x = minX - M; x <= maxX + M; x++) for (int z = minZ - M; z <= maxZ + M; z++) {
            for (int y = cut; y < cut + 120 && y < cavernLevel.getMaxY(); y++) {
                BlockPos p = new BlockPos(x, y, z);
                if (!cavernLevel.getBlockState(p).isAir()) cavernLevel.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
        Vec3 mid = new Vec3((minX + maxX) / 2.0 + 0.5, cut - 4, (minZ + maxZ) / 2.0 + 0.5);
        double span = Math.max(maxX - minX, maxZ - minZ);
        double[][] dirs = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        double[] d = dirs[side & 3];
        Vec3 eye = mid.add(d[0] * (span * 0.55 + 8), span * 0.55 + 12, d[1] * (span * 0.55 + 8));
        look(player, eye, mid);
        Playtest.note("cutaway " + (maxX - minX + 1) + "x" + (maxZ - minZ + 1) + " cut at y " + cut);
    }

    public static void fov(Minecraft mc, String args) {
        mc.options.fov().set(Integer.parseInt(args.trim()));
    }
}
//#endif
