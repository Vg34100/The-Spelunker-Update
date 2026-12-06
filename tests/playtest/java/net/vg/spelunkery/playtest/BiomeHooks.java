package net.vg.spelunkery.playtest;
/* 26.x-only hooks (used by the 26.x art and worldgen scenarios) */
//#if >=26.1

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.biome.Biome;
import net.vg.playtest.Playtest;

/** Finds a Spelunkery cave biome and puts the player in its most open spot (test only). */
public final class BiomeHooks {
    private BiomeHooks() {}

    /** "biome [k] [ox oz]": the k-th most open spot (spots 14+ blocks apart) of the biome patch nearest to (ox, oz). */
    public static void go(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        Identifier id = Identifier.parse(a[0]);
        int k = a.length > 1 ? Integer.parseInt(a[1]) : 0;
        int ox = a.length > 3 ? Integer.parseInt(a[2]) : 0, oz = a.length > 3 ? Integer.parseInt(a[3]) : 0;
        ServerLevel level = (ServerLevel) player.level();
        Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(h -> h.is(id), new BlockPos(ox, 0, oz), 6400, 32, 32);
        if (found == null) {
            Playtest.note("biome " + id + " not found");
            return;
        }
        BlockPos c = found.getFirst();
        java.util.List<Object[]> spots = new java.util.ArrayList<>();
        for (int dx = -40; dx <= 40; dx += 2) for (int dz = -40; dz <= 40; dz += 2) for (int dy = -24; dy <= 24; dy++) {
            BlockPos p = c.offset(dx, dy, dz);
            if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir() || level.getBlockState(p.below()).isAir()) continue;
            if (!level.getBiome(p).is(id)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int n = 0;
                for (int s2 = 1; s2 <= 20; s2++) { if (level.getBlockState(p.relative(d, s2).above()).isAir()) n++; else break; }
                int up = 0;
                for (int s2 = 2; s2 <= 12; s2++) { if (level.getBlockState(p.above(s2)).isAir()) up++; else break; }
                spots.add(new Object[]{p, d, n * 2 + up});
            }
        }
        spots.sort((x, y) -> Integer.compare((int) y[2], (int) x[2]));
        java.util.List<Object[]> picked = new java.util.ArrayList<>();
        for (Object[] s2 : spots) {
            BlockPos p = (BlockPos) s2[0];
            if (picked.stream().anyMatch(q -> ((BlockPos) q[0]).distSqr(p) < 14 * 14)) continue;
            picked.add(s2);
            if (picked.size() > k) break;
        }
        if (picked.size() <= k) { Playtest.note("biome " + id + " has only " + picked.size() + " open spots"); if (picked.isEmpty()) return; k = picked.size() - 1; }
        BlockPos best = (BlockPos) picked.get(k)[0]; Direction dir = (Direction) picked.get(k)[1];
        player.teleportTo(level, best.getX() + 0.5, best.getY() + 0.2, best.getZ() + 0.5, Set.<Relative>of(), dir.toYRot(), 8F, true);
        Playtest.note("biome " + id + " spot " + k + " at " + best + " facing " + dir + " score " + picked.get(k)[2]);
    }
}
//#endif
