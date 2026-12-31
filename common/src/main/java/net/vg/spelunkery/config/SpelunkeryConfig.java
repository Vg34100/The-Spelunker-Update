package net.vg.spelunkery.config;

import dev.architectury.platform.Platform;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * config/spelunkeryconfig.properties. Every default equals the behaviour before the file existed.
 * The file is read on both sides; the server's copy decides world generation, spawning and the foundry.
 */
public final class SpelunkeryConfig {
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("spelunkery");
    public static final String FILE = "spelunkeryconfig";

    private static final ModConfigProvider PROVIDER = new ModConfigProvider(
            "The Spelunker Update settings\n"
                    + "Lines starting with # are comments. A value that cannot be read, or is outside its range,\n"
                    + "falls back to its default and logs a warning. World generation settings only affect new chunks.");

    /** Rates of the placed features gated by {@code spelunkery:config_gate}, keyed by the gate's option name. */
    private static final Map<String, ConfigSpec.Key<Double>> RATES = new LinkedHashMap<>();

    // World generation: biomes
    public static final ConfigSpec.Key<Boolean> BIOME_CRYSTAL_CAVERNS = biome("crystal_caverns", "Crystal Caverns");
    public static final ConfigSpec.Key<Boolean> BIOME_MARBLE_CAVES = biome("marble_caves", "Marble Caves");
    public static final ConfigSpec.Key<Boolean> BIOME_MAGMA_VAULTS = biome("magma_vaults", "Magma Vaults");
    public static final ConfigSpec.Key<Boolean> BIOME_FUNGAL_GROTTOS = biome("fungal_grottos", "Fungal Grottos");

    // World generation: ores, gems and structures. 1.0 is the normal amount, 0.0 turns it off.
    static {
        rate("ore.tin", "Tin ore veins in every overworld biome.");
        rate("ore.nickel", "Nickel ore veins in every overworld biome.");
        rate("ore.silver", "Silver ore veins in every overworld biome.");
        rate("ore.tin_vein", "Large mixed tin veins (tin ore, granite and raw tin blocks), between Y -24 and 40.");
        rate("ore.nickel_vein", "Large mixed nickel veins (nickel ore, tuff and raw nickel blocks), between Y -56 and 8.");
        rate("gem.topaz", "Topaz geodes, in every overworld biome and the extra ones in the Crystal Caverns.");
        rate("gem.ruby", "Ruby pockets, in every overworld biome and the extra geodes in the Magma Vaults.");
        rate("gem.sapphire", "Sapphire pockets, in every overworld biome and the extra geodes in the Marble Caves.");
        rate("gem.gem_pocket", "Gem pocket ore in the Crystal Caverns.");
        rate("stone.marble_patch", "Marble patches in every overworld biome.");
        rate("structure.prospector_shaft", "Prospector shafts in the four Spelunkery cave biomes.");
        rate("structure.miner_camp", "Miner's camps in the four Spelunkery cave biomes.");
        rate("structure.mycologist_hut", "Mycologist huts in the Fungal Grottos.");
        rate("structure.flooded_ruin", "Flooded ruins in the Marble Caves.");
        rate("structure.collapsed_smelter", "Collapsed smelters in the Magma Vaults.");
    }

    // Cave life
    public static final ConfigSpec.Key<Boolean> CAVE_LIFE_SPAWNING = PROVIDER.bool("cave_life.spawning", true, String.join("\n",
            "Spawn glowcap snails, cinder beetles, prism crabs and lumen moths in the Spelunkery cave biomes.",
            "They have their own limit and do not take space from bats or monsters.",
            "Cave olms, gloomcrawlers and lost miners use normal biome spawning and are not affected.",
            "Server-side. Default: true"));
    public static final ConfigSpec.Key<Integer> CAVE_LIFE_CAP = PROVIDER.integer("cave_life.cap", 10, 0, 64, String.join("\n",
            "Most cave critters kept within 48 blocks of each player.",
            "Server-side. Default: 10. Range: 0 to 64"));
    public static final ConfigSpec.Key<Integer> CAVE_LIFE_INTERVAL = PROVIDER.integer("cave_life.interval", 100, 20, 2400, String.join("\n",
            "Ticks between spawn attempts for each player (20 ticks = 1 second).",
            "Server-side. Default: 100. Range: 20 to 2400"));

    // Foundry
    public static final ConfigSpec.Key<Double> FOUNDRY_SPEED = PROVIDER.decimal("foundry.speed", 1.0D, 0.1D, 10.0D, String.join("\n",
            "How fast the foundry works. 2.0 halves every recipe's time, 0.5 doubles it.",
            "Server-side. Default: 1.0. Range: 0.1 to 10.0"));
    public static final ConfigSpec.Key<Double> FOUNDRY_LAVA_COST = PROVIDER.decimal("foundry.lava_cost", 1.0D, 0.0D, 4.0D, String.join("\n",
            "Multiplier on the crucible lava each recipe uses, rounded to whole uses.",
            "0.0 makes recipes free; the crucible below still needs lava in it to give heat.",
            "Server-side. Default: 1.0. Range: 0.0 to 4.0"));

    public static final ConfigSpec.Key<Boolean> FOUNDRY_ORE_DOUBLING = PROVIDER.bool("foundry.ore_doubling", true, String.join("\n",
            "Foundry recipes that melt 2 raw ore (tin, nickel, silver, copper, iron, gold) into 3 ingots.",
            "When false, only the alloy recipes (two or more ingredients) work.",
            "Server-side. Default: true"));

    // Villagers
    public static final ConfigSpec.Key<Boolean> VILLAGER_TRADES = PROVIDER.bool("villagers.trades", true, String.join("\n",
            "Armorers, toolsmiths, masons and clerics buy and sell Spelunkery items.",
            "Read at startup: restart the game or server after changing it.",
            "Server-side. Default: true"));

    // Gameplay
    public static final ConfigSpec.Key<Double> BAT_WING_CHANCE = PROVIDER.decimal("gameplay.bat_wing_chance", 0.67D, 0.0D, 1.0D, String.join("\n",
            "Chance that a bat drops a bat wing (used for the Dangersense Tonic).",
            "Server-side. Default: 0.67. Range: 0.0 to 1.0"));
    public static final ConfigSpec.Key<Integer> DANGER_SENSE_RADIUS = PROVIDER.integer("gameplay.danger_sense_radius", 18, 4, 64, String.join("\n",
            "Blocks around the player in which Danger Sense makes monsters glow.",
            "Server-side. Default: 18. Range: 4 to 64"));
    public static final ConfigSpec.Key<Boolean> ORE_BONUS_XP = PROVIDER.bool("gameplay.ore_bonus_xp", true, String.join("\n",
            "Rose gold filigree armor and Miner's Focus give extra experience when mining ores and gem clusters.",
            "Server-side. Default: true"));

    public static final ConfigSpec.Key<Boolean> ARCHAEOLOGY = PROVIDER.bool("gameplay.archaeology", true, String.join("\n",
            "Flooded ruins and collapsed smelters get suspicious gravel to brush, in newly generated chunks.",
            "Server-side. Default: true"));

    private static SimpleConfig config;

    // Values read by game code. Plain fields: worldgen threads read them without locking.
    public static boolean crystalCaverns = true, marbleCaves = true, magmaVaults = true, fungalGrottos = true;
    public static boolean caveLifeSpawning = true;
    public static int caveLifeCap = 10, caveLifeInterval = 100;
    public static double foundrySpeed = 1.0D, foundryLavaCost = 1.0D;
    public static boolean foundryOreDoubling = true, villagerTrades = true;
    public static double batWingChance = 0.67D;
    public static int dangerSenseRadius = 18;
    public static boolean oreBonusXp = true, archaeology = true;
    private static final Map<String, Double> rateValues = new LinkedHashMap<>();

    private SpelunkeryConfig() {
    }

    private static ConfigSpec.Key<Boolean> biome(String id, String name) {
        return PROVIDER.bool("worldgen.biome." + id, true, String.join("\n",
                "Generate the " + name + " cave biome. When false, that space stays the vanilla cave biome.",
                "Server-side. Default: true"));
    }

    private static void rate(String option, String what) {
        RATES.put(option, PROVIDER.decimal("worldgen." + option, 1.0D, 0.0D, 4.0D, String.join("\n",
                what,
                "Rate: 1.0 is the normal amount, 2.0 twice as many, 0.0 turns it off.",
                "Server-side. Default: 1.0. Range: 0.0 to 4.0")));
    }

    public static List<ConfigSpec.Key<?>> keys() {
        return PROVIDER.spec().keys();
    }

    public static Map<String, ConfigSpec.Key<Double>> rateKeys() {
        return RATES;
    }

    /** Rate for a gated feature; unknown option names log once per load and generate normally. */
    public static double rate(String option) {
        Double value = rateValues.get(option);
        return value == null ? 1.0D : value;
    }

    public static synchronized void load() {
        if (config == null) {
            config = SimpleConfig.of(SimpleConfig.stablePath(Platform.getConfigFolder(), FILE))
                    .provider(PROVIDER).diagnostic(LOGGER::warn).request();
        }
        apply();
    }

    public static <T> T get(ConfigSpec.Key<T> key) {
        return config == null ? key.defaultValue() : config.get(key);
    }

    /** Saves a set of edited values, then applies them. */
    public static synchronized void save(Map<ConfigSpec.Key<?>, Object> edits) throws IOException {
        if (config == null) {
            load();
        }
        for (Map.Entry<ConfigSpec.Key<?>, Object> edit : edits.entrySet()) {
            set(edit.getKey(), edit.getValue());
        }
        config.saveChecked();
        apply();
    }

    @SuppressWarnings("unchecked")
    private static <T> void set(ConfigSpec.Key<T> key, Object value) {
        config.set(key, (T) value);
    }

    private static void apply() {
        crystalCaverns = get(BIOME_CRYSTAL_CAVERNS);
        marbleCaves = get(BIOME_MARBLE_CAVES);
        magmaVaults = get(BIOME_MAGMA_VAULTS);
        fungalGrottos = get(BIOME_FUNGAL_GROTTOS);
        rateValues.clear();
        RATES.forEach((option, key) -> rateValues.put(option, get(key)));
        caveLifeSpawning = get(CAVE_LIFE_SPAWNING);
        caveLifeCap = get(CAVE_LIFE_CAP);
        caveLifeInterval = get(CAVE_LIFE_INTERVAL);
        foundrySpeed = get(FOUNDRY_SPEED);
        foundryLavaCost = get(FOUNDRY_LAVA_COST);
        foundryOreDoubling = get(FOUNDRY_ORE_DOUBLING);
        villagerTrades = get(VILLAGER_TRADES);
        batWingChance = get(BAT_WING_CHANCE);
        dangerSenseRadius = get(DANGER_SENSE_RADIUS);
        oreBonusXp = get(ORE_BONUS_XP);
        archaeology = get(ARCHAEOLOGY);
    }

    /** Foundry recipe time after the speed setting; never below one tick. */
    public static int foundryTime(int recipeTime) {
        return Math.max(1, (int) Math.round(recipeTime / foundrySpeed));
    }

    /** Single-ingredient foundry recipes are the raw ore melting ones; alloys always have two or more. */
    public static boolean foundryRecipeEnabled(int ingredientCount) {
        return ingredientCount > 1 || foundryOreDoubling;
    }

    /** Crucible lava uses after the cost setting. */
    public static int foundryLava(int recipeLava) {
        return (int) Math.round(recipeLava * foundryLavaCost);
    }
}
