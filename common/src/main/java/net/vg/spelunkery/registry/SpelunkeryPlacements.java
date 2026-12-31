package net.vg.spelunkery.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.worldgen.ConfigGatePlacement;

public final class SpelunkeryPlacements {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS = DeferredRegister.create(Spelunkery.MOD_ID, Registries.PLACEMENT_MODIFIER_TYPE);
    public static final RegistrySupplier<PlacementModifierType<ConfigGatePlacement>> CONFIG_GATE = PLACEMENTS.register("config_gate", () -> () -> ConfigGatePlacement.CODEC);

    private SpelunkeryPlacements() {
    }

    public static void init() {
        PLACEMENTS.register();
    }
}
