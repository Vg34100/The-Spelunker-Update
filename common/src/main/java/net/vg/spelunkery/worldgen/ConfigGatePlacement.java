package net.vg.spelunkery.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.vg.spelunkery.config.SpelunkeryConfig;
import net.vg.spelunkery.registry.SpelunkeryPlacements;

import java.util.stream.Stream;

/**
 * First step of a gated placed feature: {@code {"type": "spelunkery:config_gate", "option": "ore.tin"}}.
 * Passes the origin through as many times as the config rate says (1.0 = once, 0.0 = never,
 * 2.5 = twice plus a 50% chance of a third), so the steps after it run that many times.
 */
public final class ConfigGatePlacement extends PlacementModifier {
    public static final MapCodec<ConfigGatePlacement> CODEC = Codec.STRING.fieldOf("option").xmap(ConfigGatePlacement::new, gate -> gate.option);

    private final String option;

    public ConfigGatePlacement(String option) {
        this.option = option;
    }

    /** How many times the feature's own placement runs. A whole-number rate uses no randomness. */
    int copies(RandomSource random) {
        double rate = SpelunkeryConfig.rate(option);
        int whole = (int) Math.floor(rate);
        double part = rate - whole;
        return part > 0.0D && random.nextDouble() < part ? whole + 1 : whole;
    }

    // placement-api:start
    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int copies = copies(random);
        return copies == 1 ? Stream.of(pos) : Stream.generate(() -> pos).limit(copies);
    }

    @Override
    public PlacementModifierType<?> type() {
        return SpelunkeryPlacements.CONFIG_GATE.get();
    }
    // placement-api:end
}
