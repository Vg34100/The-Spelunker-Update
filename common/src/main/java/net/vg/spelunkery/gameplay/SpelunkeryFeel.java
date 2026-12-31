package net.vg.spelunkery.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Small sounds and particles: foundry at work, gems ringing when broken, the helmet lamp switching on. */
public final class SpelunkeryFeel {
    private static final Map<UUID, String> LAMPS = new HashMap<>();

    private SpelunkeryFeel() {
    }

    /** Every tick a foundry is smelting: lava bubbles now and then, with a little smoke from the top. */
    public static void foundryWorking(Level level, BlockPos pos, int progress) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        RandomSource random = level.getRandom();
        if (progress % 20 == 0 && random.nextInt(3) > 0) {
            level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.FOUNDRY_BUBBLE.get(), SoundSource.BLOCKS, 0.8F + random.nextFloat() * 0.4F, 0.9F + random.nextFloat() * 0.2F);
            server.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D, 2, 0.2D, 0.0D, 0.2D, 0.01D);
        }
        if (progress % 80 == 40) {
            level.playSound(null, pos, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.25F, 0.9F + random.nextFloat() * 0.2F);
        }
    }

    /** A batch is done: the metal hisses as it pours into the mould and the ingots clink out. */
    public static void foundryPoured(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        RandomSource random = level.getRandom();
        level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.FOUNDRY_POUR.get(), SoundSource.BLOCKS, 1.0F, 0.95F + random.nextFloat() * 0.1F);
        level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.FOUNDRY_CLINK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 6, 0.25D, 0.05D, 0.25D, 0.02D);
    }

    /** Client: a crucible with lava in it bubbles and spits the odd lava drop. */
    public static void crucibleTick(int lavaLevel, Level level, BlockPos pos, RandomSource random) {
        if (lavaLevel <= 0 || random.nextInt(12 - lavaLevel * 2) != 0) {
            return;
        }
        double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
        double y = pos.getY() + 1.0D;
        double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
        level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D);
        level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
    }

    /** Server: gem clusters and buds ring when broken, each gem at its own pitch. */
    public static void gemMined(Level level, BlockPos pos, BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        float pitch;
        if (path.contains("ruby")) {
            pitch = 0.75F;
        } else if (path.contains("topaz")) {
            pitch = 1.05F;
        } else if (path.contains("sapphire")) {
            pitch = 1.4F;
        } else {
            return;
        }
        if (!(path.endsWith("_cluster") || path.endsWith("_bud") || path.endsWith("_block"))) {
            return;
        }
        float volume = path.endsWith("_cluster") || path.endsWith("_block") ? 1.0F : 0.5F;
        level.playSound(null, pos, net.vg.spelunkery.registry.SpelunkerySounds.GEM_CLUSTER_RING.get(), SoundSource.BLOCKS, volume, pitch);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, volume * 0.6F, pitch * 1.5F);
    }

    /** Server, every tick: click when a socketed miner's helmet goes on (lamp on) or comes off (lamp off). */
    public static void helmetLamp(Player player, String gemId) {
        if (player.level().isClientSide()) {
            return;
        }
        String before = gemId == null ? LAMPS.remove(player.getUUID()) : LAMPS.put(player.getUUID(), gemId);
        if (gemId != null && gemId.equals(before) || gemId == null && before == null) {
            return;
        }
        boolean on = gemId != null;
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), net.vg.spelunkery.registry.SpelunkerySounds.MINERS_HELMET_LAMP.get(), SoundSource.PLAYERS, 1.0F, on ? 1.0F : 0.75F);
        if (on) {
            player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
    }
}
