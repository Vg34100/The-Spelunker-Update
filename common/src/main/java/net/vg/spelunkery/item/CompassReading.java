package net.vg.spelunkery.item;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.vg.spelunkery.Spelunkery;

/** What the Bronze Compass reads out: depth, the Spelunkery cave biome you are in, and the way to the nearest other one. */
public final class CompassReading {
    private static final String[] CAVES = {"fungal_grottos", "magma_vaults", "crystal_caverns", "marble_caves"};
    private static final String[] DIRECTIONS = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
    private static final int SEARCH_RADIUS = 1024;

    private CompassReading() {
    }

    private static String caveOf(Holder<Biome> biome) {
        for (String cave : CAVES) {
            if (biome.is(ResourceKey.create(Registries.BIOME, Spelunkery.id(cave)))) {
                return cave;
            }
        }
        return null;
    }

    private static Component name(String cave) {
        return Component.translatable("biome.spelunkery." + cave);
    }

    public static Component read(ServerLevel level, Player player) {
        BlockPos pos = player.blockPosition();
        MutableComponent text = Component.literal("Depth: Y " + pos.getY());
        String here = caveOf(level.getBiome(pos));
        if (here != null) {
            text.append(" · In the ").append(name(here));
        }
        Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(biome -> {
            String cave = caveOf(biome);
            return cave != null && !cave.equals(here);
        }, pos, SEARCH_RADIUS, 32, 64);
        if (found == null) {
            return text.append(" · No other caves nearby");
        }
        BlockPos target = found.getFirst();
        int dx = target.getX() - pos.getX();
        int dz = target.getZ() - pos.getZ();
        int distance = (int) Math.sqrt((double) dx * dx + (double) dz * dz);
        // yaw-style angle: 0 = south, growing clockwise through west
        double angle = Math.toDegrees(Math.atan2(-dx, dz));
        int sector = (int) Math.floorMod(Math.round(angle / 45.0D), 8);
        return text.append(" · ").append(name(caveOf(found.getSecond()))).append(" " + distance + "m " + DIRECTIONS[sector]);
    }
}
