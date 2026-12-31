package net.vg.spelunkery.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.item.BronzeCompassItem;
import net.vg.spelunkery.item.BronzeShieldItem;
import net.vg.spelunkery.item.ElectrumBowItem;
import net.vg.spelunkery.item.MinerHelmetItem;
import net.vg.spelunkery.item.ProspectorLensItem;
import net.vg.spelunkery.item.RopeBlockItem;
import net.vg.spelunkery.item.RopeBundleItem;
import net.vg.spelunkery.item.SilverArrowItem;
import net.vg.spelunkery.item.SilverSwordItem;
import net.vg.spelunkery.item.TonicItem;
import net.vg.spelunkery.item.TorchLauncherItem;

import java.util.function.Supplier;

public final class SpelunkeryItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Spelunkery.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> RAW_TIN = registerSimpleItem("raw_tin");
    public static final RegistrySupplier<Item> TIN_INGOT = registerSimpleItem("tin_ingot");
    public static final RegistrySupplier<Item> RAW_NICKEL = registerSimpleItem("raw_nickel");
    public static final RegistrySupplier<Item> NICKEL_INGOT = registerSimpleItem("nickel_ingot");
    public static final RegistrySupplier<Item> RAW_SILVER = registerSimpleItem("raw_silver");
    public static final RegistrySupplier<Item> SILVER_INGOT = registerSimpleItem("silver_ingot");
    public static final RegistrySupplier<Item> SILVER_ARROW = ITEMS.register("silver_arrow", () -> new SilverArrowItem(props("silver_arrow")));
    public static final RegistrySupplier<Item> TOPAZ_SHARD = ITEMS.register("topaz_shard", () -> new Item(props("topaz_shard").trimMaterial(trimMaterial("topaz"))));
    public static final RegistrySupplier<Item> RUBY = ITEMS.register("ruby", () -> new Item(props("ruby").trimMaterial(trimMaterial("ruby"))));
    public static final RegistrySupplier<Item> SAPPHIRE = ITEMS.register("sapphire", () -> new Item(props("sapphire").trimMaterial(trimMaterial("sapphire"))));
    public static final RegistrySupplier<Item> BRONZE_INGOT = registerSimpleItem("bronze_ingot");
    public static final RegistrySupplier<Item> INVAR_INGOT = registerSimpleItem("invar_ingot");
    public static final RegistrySupplier<Item> ROSE_GOLD_INGOT = registerSimpleItem("rose_gold_ingot");
    public static final RegistrySupplier<Item> ELECTRUM_INGOT = registerSimpleItem("electrum_ingot");
    public static final RegistrySupplier<Item> NICKEL_PLATING = registerSimpleItem("nickel_plating");
    public static final RegistrySupplier<Item> SILVER_LINING = registerSimpleItem("silver_lining");
    public static final RegistrySupplier<Item> ROSE_GOLD_FILIGREE = registerSimpleItem("rose_gold_filigree");
    public static final RegistrySupplier<Item> BAT_WING = registerSimpleItem("bat_wing");
    public static final RegistrySupplier<Item> CAVE_OLM_BUCKET = ITEMS.register("cave_olm_bucket", () -> new net.minecraft.world.item.MobBucketItem(
            SpelunkeryEntities.CAVE_OLM.get(), net.minecraft.world.level.material.Fluids.WATER, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_AXOLOTL,
            props("cave_olm_bucket").stacksTo(1).component(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA, net.minecraft.world.item.component.CustomData.EMPTY)));
    public static final RegistrySupplier<Item> EMBER = registerSimpleItem("ember");
    public static final RegistrySupplier<Item> PEWTER_INGOT = registerSimpleItem("pewter_ingot");
    public static final RegistrySupplier<Item> BRONZE_NUGGET = registerSimpleItem("bronze_nugget");
    public static final RegistrySupplier<Item> SILVER_NUGGET = registerSimpleItem("silver_nugget");
    public static final RegistrySupplier<Item> INVAR_NUGGET = registerSimpleItem("invar_nugget");
    public static final RegistrySupplier<Item> ROSE_GOLD_NUGGET = registerSimpleItem("rose_gold_nugget");
    // glowcap stew: a mushroom stew that lets you see in the dark for half a minute
    public static final RegistrySupplier<Item> GLOWCAP_STEW = ITEMS.register("glowcap_stew", () -> new Item(props("glowcap_stew").stacksTo(1)
            .food(net.minecraft.world.food.Foods.MUSHROOM_STEW, net.minecraft.world.item.component.Consumables.defaultFood()
                    .onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 600)))
                    .build())
            .usingConvertsTo(Items.BOWL)));
    public static final RegistrySupplier<Item> GLOWCAP_SNAIL_SPAWN_EGG = ITEMS.register("glowcap_snail_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("glowcap_snail_spawn_egg").spawnEgg(SpelunkeryEntities.GLOWCAP_SNAIL.get())));
    public static final RegistrySupplier<Item> CINDER_BEETLE_SPAWN_EGG = ITEMS.register("cinder_beetle_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("cinder_beetle_spawn_egg").spawnEgg(SpelunkeryEntities.CINDER_BEETLE.get())));
    public static final RegistrySupplier<Item> PRISM_CRAB_SPAWN_EGG = ITEMS.register("prism_crab_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("prism_crab_spawn_egg").spawnEgg(SpelunkeryEntities.PRISM_CRAB.get())));
    public static final RegistrySupplier<Item> CAVE_OLM_SPAWN_EGG = ITEMS.register("cave_olm_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("cave_olm_spawn_egg").spawnEgg(SpelunkeryEntities.CAVE_OLM.get())));
    public static final RegistrySupplier<Item> LUMEN_MOTH_SPAWN_EGG = ITEMS.register("lumen_moth_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("lumen_moth_spawn_egg").spawnEgg(SpelunkeryEntities.LUMEN_MOTH.get())));
    public static final RegistrySupplier<Item> GLOOMCRAWLER_SPAWN_EGG = ITEMS.register("gloomcrawler_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("gloomcrawler_spawn_egg").spawnEgg(SpelunkeryEntities.GLOOMCRAWLER.get())));
    public static final RegistrySupplier<Item> LOST_MINER_SPAWN_EGG = ITEMS.register("lost_miner_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(props("lost_miner_spawn_egg").spawnEgg(SpelunkeryEntities.LOST_MINER.get())));
    public static final RegistrySupplier<Item> GLOW_MUCUS = ITEMS.register("glow_mucus", () -> new net.vg.spelunkery.item.GlowMucusItem(props("glow_mucus")));
    public static final RegistrySupplier<Item> BRONZE_COMPASS = ITEMS.register("bronze_compass", () -> new BronzeCompassItem(props("bronze_compass").stacksTo(1)));
    public static final RegistrySupplier<Item> BRONZE_SHIELD = ITEMS.register("bronze_shield", () -> new BronzeShieldItem(props("bronze_shield").durability(448)
            // Same blocking behaviour as the vanilla shield; without it the item cannot block on 26.x.
            .delayedComponent(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS, context -> new net.minecraft.world.item.component.BlocksAttacks(
                    0.25F, 1.0F,
                    java.util.List.of(new net.minecraft.world.item.component.BlocksAttacks.DamageReduction(90.0F, java.util.Optional.empty(), 0.0F, 1.0F)),
                    new net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                    java.util.Optional.of(context.getOrThrow(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)),
                    java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK),
                    java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BREAK)))
            .component(net.minecraft.core.component.DataComponents.BREAK_SOUND, net.minecraft.sounds.SoundEvents.SHIELD_BREAK)));
    public static final RegistrySupplier<Item> PROSPECTOR_LENS = ITEMS.register("prospector_lens", () -> new ProspectorLensItem(props("prospector_lens").stacksTo(1)));
    public static final RegistrySupplier<Item> TORCH_LAUNCHER = ITEMS.register("torch_launcher", () -> new TorchLauncherItem(props("torch_launcher").stacksTo(1).durability(384)));
    public static final RegistrySupplier<Item> SPELUNKERS_BREW = ITEMS.register("spelunkers_brew", () -> new TonicItem(net.vg.spelunkery.gameplay.SpelunkeryGameplayHelper.holder(SpelunkeryEffects.SPELUNKING.get()), 20 * 180, 0, props("spelunkers_brew").stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final RegistrySupplier<Item> DANGERSENSE_TONIC = ITEMS.register("dangersense_tonic", () -> new TonicItem(net.vg.spelunkery.gameplay.SpelunkeryGameplayHelper.holder(SpelunkeryEffects.DANGER_SENSE.get()), 20 * 180, 0, props("dangersense_tonic").stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final RegistrySupplier<Item> MINERS_TONIC = ITEMS.register("miners_tonic", () -> new TonicItem(net.vg.spelunkery.gameplay.SpelunkeryGameplayHelper.holder(SpelunkeryEffects.MINERS_FOCUS.get()), 20 * 180, 0, props("miners_tonic").stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final RegistrySupplier<Item> MINERS_HELMET = ITEMS.register(
            "miners_helmet",
            () -> new MinerHelmetItem(props("miners_helmet")
                    .humanoidArmor(SpelunkeryEquipmentMaterials.MINERS_HELMET_ARMOR, ArmorType.HELMET)
                    .durability(192))
    );
    public static final RegistrySupplier<Item> SILVER_SWORD = ITEMS.register(
            "silver_sword",
            () -> new SilverSwordItem(props("silver_sword").sword(SpelunkeryEquipmentMaterials.SILVER_TIER, 3, -2.4F))
    );
    public static final RegistrySupplier<Item> ELECTRUM_BOW = ITEMS.register("electrum_bow", () -> new ElectrumBowItem(props("electrum_bow").durability(512)));
    public static final RegistrySupplier<Item> ROPE = ITEMS.register("rope", () -> new RopeBlockItem(SpelunkeryBlocks.ROPE.get(), props("rope")));
    public static final RegistrySupplier<Item> ROPE_BUNDLE = ITEMS.register("rope_bundle", () -> new RopeBundleItem(props("rope_bundle").stacksTo(16)));

    public static final RegistrySupplier<Item> BRONZE_SWORD = ITEMS.register("bronze_sword", () -> sword("bronze_sword", SpelunkeryEquipmentMaterials.BRONZE_TIER, 3));
    public static final RegistrySupplier<Item> BRONZE_PICKAXE = ITEMS.register("bronze_pickaxe", () -> new Item(props("bronze_pickaxe").pickaxe(SpelunkeryEquipmentMaterials.BRONZE_TIER, 1.0F, -2.8F)));
    public static final RegistrySupplier<Item> BRONZE_AXE = ITEMS.register("bronze_axe", () -> new AxeItem(SpelunkeryEquipmentMaterials.BRONZE_TIER, 4.0F, -3.0F, props("bronze_axe")));
    public static final RegistrySupplier<Item> BRONZE_SHOVEL = ITEMS.register("bronze_shovel", () -> new ShovelItem(SpelunkeryEquipmentMaterials.BRONZE_TIER, 1.5F, -3.0F, props("bronze_shovel")));
    public static final RegistrySupplier<Item> BRONZE_HOE = ITEMS.register("bronze_hoe", () -> new HoeItem(SpelunkeryEquipmentMaterials.BRONZE_TIER, 0.0F, -3.0F, props("bronze_hoe")));
    public static final RegistrySupplier<Item> BRONZE_HELMET = ITEMS.register("bronze_helmet", () -> new Item(props("bronze_helmet").humanoidArmor(SpelunkeryEquipmentMaterials.BRONZE_ARMOR, ArmorType.HELMET)));
    public static final RegistrySupplier<Item> BRONZE_CHESTPLATE = ITEMS.register("bronze_chestplate", () -> new Item(props("bronze_chestplate").humanoidArmor(SpelunkeryEquipmentMaterials.BRONZE_ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistrySupplier<Item> BRONZE_LEGGINGS = ITEMS.register("bronze_leggings", () -> new Item(props("bronze_leggings").humanoidArmor(SpelunkeryEquipmentMaterials.BRONZE_ARMOR, ArmorType.LEGGINGS)));
    public static final RegistrySupplier<Item> BRONZE_BOOTS = ITEMS.register("bronze_boots", () -> new Item(props("bronze_boots").humanoidArmor(SpelunkeryEquipmentMaterials.BRONZE_ARMOR, ArmorType.BOOTS)));

    public static final RegistrySupplier<Item> SILVER_PICKAXE = ITEMS.register("silver_pickaxe", () -> new Item(props("silver_pickaxe").pickaxe(SpelunkeryEquipmentMaterials.SILVER_TIER, 1.0F, -2.8F)));
    public static final RegistrySupplier<Item> SILVER_AXE = ITEMS.register("silver_axe", () -> new AxeItem(SpelunkeryEquipmentMaterials.SILVER_TIER, 4.0F, -3.0F, props("silver_axe")));
    public static final RegistrySupplier<Item> SILVER_SHOVEL = ITEMS.register("silver_shovel", () -> new ShovelItem(SpelunkeryEquipmentMaterials.SILVER_TIER, 1.5F, -3.0F, props("silver_shovel")));
    public static final RegistrySupplier<Item> SILVER_HOE = ITEMS.register("silver_hoe", () -> new HoeItem(SpelunkeryEquipmentMaterials.SILVER_TIER, 0.0F, -3.0F, props("silver_hoe")));
    public static final RegistrySupplier<Item> SILVER_HELMET = ITEMS.register("silver_helmet", () -> new Item(props("silver_helmet").humanoidArmor(SpelunkeryEquipmentMaterials.SILVER_ARMOR, ArmorType.HELMET)));
    public static final RegistrySupplier<Item> SILVER_CHESTPLATE = ITEMS.register("silver_chestplate", () -> new Item(props("silver_chestplate").humanoidArmor(SpelunkeryEquipmentMaterials.SILVER_ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistrySupplier<Item> SILVER_LEGGINGS = ITEMS.register("silver_leggings", () -> new Item(props("silver_leggings").humanoidArmor(SpelunkeryEquipmentMaterials.SILVER_ARMOR, ArmorType.LEGGINGS)));
    public static final RegistrySupplier<Item> SILVER_BOOTS = ITEMS.register("silver_boots", () -> new Item(props("silver_boots").humanoidArmor(SpelunkeryEquipmentMaterials.SILVER_ARMOR, ArmorType.BOOTS)));

    public static final RegistrySupplier<Item> INVAR_SWORD = ITEMS.register("invar_sword", () -> sword("invar_sword", SpelunkeryEquipmentMaterials.INVAR_TIER, 3));
    public static final RegistrySupplier<Item> INVAR_PICKAXE = ITEMS.register("invar_pickaxe", () -> new Item(props("invar_pickaxe").pickaxe(SpelunkeryEquipmentMaterials.INVAR_TIER, 1.0F, -2.8F)));
    public static final RegistrySupplier<Item> INVAR_AXE = ITEMS.register("invar_axe", () -> new AxeItem(SpelunkeryEquipmentMaterials.INVAR_TIER, 5.0F, -3.0F, props("invar_axe")));
    public static final RegistrySupplier<Item> INVAR_SHOVEL = ITEMS.register("invar_shovel", () -> new ShovelItem(SpelunkeryEquipmentMaterials.INVAR_TIER, 1.5F, -3.0F, props("invar_shovel")));
    public static final RegistrySupplier<Item> INVAR_HOE = ITEMS.register("invar_hoe", () -> new HoeItem(SpelunkeryEquipmentMaterials.INVAR_TIER, 0.0F, -3.0F, props("invar_hoe")));
    public static final RegistrySupplier<Item> INVAR_HELMET = ITEMS.register("invar_helmet", () -> new Item(props("invar_helmet").humanoidArmor(SpelunkeryEquipmentMaterials.INVAR_ARMOR, ArmorType.HELMET)));
    public static final RegistrySupplier<Item> INVAR_CHESTPLATE = ITEMS.register("invar_chestplate", () -> new Item(props("invar_chestplate").humanoidArmor(SpelunkeryEquipmentMaterials.INVAR_ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistrySupplier<Item> INVAR_LEGGINGS = ITEMS.register("invar_leggings", () -> new Item(props("invar_leggings").humanoidArmor(SpelunkeryEquipmentMaterials.INVAR_ARMOR, ArmorType.LEGGINGS)));
    public static final RegistrySupplier<Item> INVAR_BOOTS = ITEMS.register("invar_boots", () -> new Item(props("invar_boots").humanoidArmor(SpelunkeryEquipmentMaterials.INVAR_ARMOR, ArmorType.BOOTS)));

    public static final RegistrySupplier<Item> ROSE_GOLD_SWORD = ITEMS.register("rose_gold_sword", () -> sword("rose_gold_sword", SpelunkeryEquipmentMaterials.ROSE_GOLD_TIER, 3));
    public static final RegistrySupplier<Item> ROSE_GOLD_PICKAXE = ITEMS.register("rose_gold_pickaxe", () -> new Item(props("rose_gold_pickaxe").pickaxe(SpelunkeryEquipmentMaterials.ROSE_GOLD_TIER, 1.0F, -2.8F)));
    public static final RegistrySupplier<Item> ROSE_GOLD_AXE = ITEMS.register("rose_gold_axe", () -> new AxeItem(SpelunkeryEquipmentMaterials.ROSE_GOLD_TIER, 4.0F, -2.5F, props("rose_gold_axe")));
    public static final RegistrySupplier<Item> ROSE_GOLD_SHOVEL = ITEMS.register("rose_gold_shovel", () -> new ShovelItem(SpelunkeryEquipmentMaterials.ROSE_GOLD_TIER, 1.5F, -3.0F, props("rose_gold_shovel")));
    public static final RegistrySupplier<Item> ROSE_GOLD_HOE = ITEMS.register("rose_gold_hoe", () -> new HoeItem(SpelunkeryEquipmentMaterials.ROSE_GOLD_TIER, 0.0F, -3.0F, props("rose_gold_hoe")));
    public static final RegistrySupplier<Item> ROSE_GOLD_HELMET = ITEMS.register("rose_gold_helmet", () -> new Item(props("rose_gold_helmet").humanoidArmor(SpelunkeryEquipmentMaterials.ROSE_GOLD_ARMOR, ArmorType.HELMET)));
    public static final RegistrySupplier<Item> ROSE_GOLD_CHESTPLATE = ITEMS.register("rose_gold_chestplate", () -> new Item(props("rose_gold_chestplate").humanoidArmor(SpelunkeryEquipmentMaterials.ROSE_GOLD_ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistrySupplier<Item> ROSE_GOLD_LEGGINGS = ITEMS.register("rose_gold_leggings", () -> new Item(props("rose_gold_leggings").humanoidArmor(SpelunkeryEquipmentMaterials.ROSE_GOLD_ARMOR, ArmorType.LEGGINGS)));
    public static final RegistrySupplier<Item> ROSE_GOLD_BOOTS = ITEMS.register("rose_gold_boots", () -> new Item(props("rose_gold_boots").humanoidArmor(SpelunkeryEquipmentMaterials.ROSE_GOLD_ARMOR, ArmorType.BOOTS)));
    public static final RegistrySupplier<Item> BRONZE_HORSE_ARMOR = ITEMS.register("bronze_horse_armor", () -> new Item(props("bronze_horse_armor").horseArmor(SpelunkeryEquipmentMaterials.BRONZE_ARMOR)));
    public static final RegistrySupplier<Item> SILVER_HORSE_ARMOR = ITEMS.register("silver_horse_armor", () -> new Item(props("silver_horse_armor").horseArmor(SpelunkeryEquipmentMaterials.SILVER_ARMOR)));

    private static boolean initialized;

    private SpelunkeryItems() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        initialized = true;
        ITEMS.register();
        // a coal-fed cinder beetle's ember smelts 12 items (coal: 8)
        EMBER.listen(item -> dev.architectury.registry.fuel.FuelRegistry.register(2400, item));
    }

    public static void registerBlockItem(String name, Supplier<? extends Block> blockSupplier) {
        ITEMS.register(name, () -> new BlockItem(blockSupplier.get(), props(name).useBlockDescriptionPrefix()));
    }

    private static RegistrySupplier<Item> registerSimpleItem(String name) {
        return ITEMS.register(name, () -> new Item(props(name)));
    }

    private static Item sword(String name, ToolMaterial material, int attackDamageBonus) {
        return new Item(props(name).sword(material, attackDamageBonus, -2.4F));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(itemKey(name));
    }

    // gems double as armor trim materials (data/spelunkery/trim_material)
    private static ResourceKey<net.minecraft.world.item.equipment.trim.TrimMaterial> trimMaterial(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, name));
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, name));
    }
}
