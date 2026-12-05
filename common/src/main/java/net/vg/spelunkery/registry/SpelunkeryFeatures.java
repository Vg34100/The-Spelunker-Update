package net.vg.spelunkery.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.vg.spelunkery.worldgen.BlobReplaceConfiguration;
import net.vg.spelunkery.worldgen.BlobReplaceFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.worldgen.CrystalSpikesFeature;
import net.vg.spelunkery.worldgen.MinerCampFeature;
import net.vg.spelunkery.worldgen.MycologistHutFeature;
import net.vg.spelunkery.worldgen.CollapsedSmelterFeature;
import net.vg.spelunkery.worldgen.FloodedRuinFeature;
import net.vg.spelunkery.worldgen.ProspectorShaftFeature;
import net.vg.spelunkery.worldgen.FungalOvergrowthFeature;
import net.vg.spelunkery.worldgen.GiantMushroomFeature;
import net.vg.spelunkery.worldgen.ScorchedDripstoneFeature;
import net.minecraft.world.level.block.Blocks;

public final class SpelunkeryFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Spelunkery.MOD_ID, Registries.FEATURE);
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CRYSTAL_SPIKES = FEATURES.register("crystal_spikes", () -> new CrystalSpikesFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SCORCHED_DRIPSTONE = FEATURES.register("scorched_dripstone", () -> new ScorchedDripstoneFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<BlobReplaceConfiguration>> BLOB_REPLACE = FEATURES.register("blob_replace", () -> new BlobReplaceFeature(BlobReplaceConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MINER_CAMP = FEATURES.register("miner_camp", () -> new MinerCampFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MYCOLOGIST_HUT = FEATURES.register("mycologist_hut", () -> new MycologistHutFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> COLLAPSED_SMELTER = FEATURES.register("collapsed_smelter", () -> new CollapsedSmelterFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FLOODED_RUIN = FEATURES.register("flooded_ruin", () -> new FloodedRuinFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> PROSPECTOR_SHAFT = FEATURES.register("prospector_shaft", () -> new ProspectorShaftFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FUNGAL_OVERGROWTH = FEATURES.register("fungal_overgrowth", () -> new FungalOvergrowthFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GIANT_BROWN_MUSHROOM = FEATURES.register("giant_brown_mushroom", () -> new GiantMushroomFeature(NoneFeatureConfiguration.CODEC, () -> Blocks.BROWN_MUSHROOM_BLOCK, GiantMushroomFeature.CapShape.BROWN));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GIANT_RED_MUSHROOM = FEATURES.register("giant_red_mushroom", () -> new GiantMushroomFeature(NoneFeatureConfiguration.CODEC, () -> Blocks.RED_MUSHROOM_BLOCK, GiantMushroomFeature.CapShape.RED));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GIANT_BLUE_MUSHROOM = FEATURES.register("giant_blue_mushroom", () -> new GiantMushroomFeature(NoneFeatureConfiguration.CODEC, SpelunkeryBlocks.BLUE_MUSHROOM_BLOCK, GiantMushroomFeature.CapShape.BLUE));

    private static boolean initialized;

    private SpelunkeryFeatures() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        initialized = true;
        FEATURES.register();
    }
}
