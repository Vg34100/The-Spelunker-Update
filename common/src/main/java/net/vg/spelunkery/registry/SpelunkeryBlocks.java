package net.vg.spelunkery.registry;

import net.vg.spelunkery.block.BuddingGemBlock;
import net.vg.spelunkery.block.PewterDecorBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.material.PushReaction;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.block.CrucibleBlock;
import net.vg.spelunkery.block.FoundryBlock;
import net.vg.spelunkery.block.FungalMatBlock;
import net.vg.spelunkery.block.GlowcapBlock;
import net.vg.spelunkery.block.InvarAnvilBlock;
import net.vg.spelunkery.block.RopeBlock;
import net.vg.spelunkery.block.ScorchedDripstoneBlock;
import net.vg.spelunkery.block.SpelunkeryPointedDripstoneBlock;

import java.util.function.Supplier;

public final class SpelunkeryBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Spelunkery.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> TIN_ORE = registerBlock(
            "tin_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("tin_ore")))
    );

    public static final RegistrySupplier<Block> DEEPSLATE_TIN_ORE = registerBlock(
            "deepslate_tin_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 3), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE).setId(blockKey("deepslate_tin_ore")))
    );

    public static final RegistrySupplier<Block> RAW_TIN_BLOCK = registerBlock(
            "raw_tin_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("raw_tin_block")))
    );

    public static final RegistrySupplier<Block> TIN_BLOCK = registerBlock(
            "tin_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("tin_block")))
    );

    public static final RegistrySupplier<Block> NICKEL_ORE = registerBlock(
            "nickel_ore",
            () -> new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("nickel_ore")))
    );

    public static final RegistrySupplier<Block> DEEPSLATE_NICKEL_ORE = registerBlock(
            "deepslate_nickel_ore",
            () -> new DropExperienceBlock(UniformInt.of(1, 5), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(5.0F, 4.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE).setId(blockKey("deepslate_nickel_ore")))
    );

    public static final RegistrySupplier<Block> RAW_NICKEL_BLOCK = registerBlock(
            "raw_nickel_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("raw_nickel_block")))
    );

    public static final RegistrySupplier<Block> NICKEL_BLOCK = registerBlock(
            "nickel_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("nickel_block")))
    );

    public static final RegistrySupplier<Block> SILVER_ORE = registerBlock(
            "silver_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.5F, 3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("silver_ore")))
    );

    public static final RegistrySupplier<Block> DEEPSLATE_SILVER_ORE = registerBlock(
            "deepslate_silver_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 3), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 4.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE).setId(blockKey("deepslate_silver_ore")))
    );

    public static final RegistrySupplier<Block> RAW_SILVER_BLOCK = registerBlock(
            "raw_silver_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("raw_silver_block")))
    );

    public static final RegistrySupplier<Block> SILVER_BLOCK = registerBlock(
            "silver_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("silver_block")))
    );

    public static final RegistrySupplier<Block> TOPAZ_BLOCK = registerBlock(
            "topaz_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(1.5F, 1.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 5).setId(blockKey("topaz_block")))
    );

    public static final RegistrySupplier<Block> RUBY_BLOCK = registerBlock(
            "ruby_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.7F, 1.8F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 5).setId(blockKey("ruby_block")))
    );

    public static final RegistrySupplier<Block> SAPPHIRE_BLOCK = registerBlock(
            "sapphire_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.7F, 1.8F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 5).setId(blockKey("sapphire_block")))
    );

    // Geode gems: budding blocks grow buds into clusters, like amethyst.
    public static final RegistrySupplier<Block> SMALL_RUBY_BUD = registerBlock(
            "small_ruby_bud",
            () -> new AmethystClusterBlock(3, 4, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.SMALL_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 1)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("small_ruby_bud")))
    );
    public static final RegistrySupplier<Block> MEDIUM_RUBY_BUD = registerBlock(
            "medium_ruby_bud",
            () -> new AmethystClusterBlock(4, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.MEDIUM_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 2)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("medium_ruby_bud")))
    );
    public static final RegistrySupplier<Block> LARGE_RUBY_BUD = registerBlock(
            "large_ruby_bud",
            () -> new AmethystClusterBlock(5, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.LARGE_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 4)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("large_ruby_bud")))
    );
    public static final RegistrySupplier<Block> RUBY_CLUSTER = registerBlock(
            "ruby_cluster",
            () -> new AmethystClusterBlock(7, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .strength(1.5F)
                    .lightLevel(state -> 5)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("ruby_cluster")))
    );
    public static final RegistrySupplier<Block> BUDDING_RUBY = registerBlock(
            "budding_ruby",
            () -> new BuddingGemBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .randomTicks()
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("budding_ruby")),
                    SMALL_RUBY_BUD, MEDIUM_RUBY_BUD, LARGE_RUBY_BUD, RUBY_CLUSTER)
    );
    public static final RegistrySupplier<Block> SMALL_SAPPHIRE_BUD = registerBlock(
            "small_sapphire_bud",
            () -> new AmethystClusterBlock(3, 4, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.SMALL_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 1)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("small_sapphire_bud")))
    );
    public static final RegistrySupplier<Block> MEDIUM_SAPPHIRE_BUD = registerBlock(
            "medium_sapphire_bud",
            () -> new AmethystClusterBlock(4, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.MEDIUM_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 2)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("medium_sapphire_bud")))
    );
    public static final RegistrySupplier<Block> LARGE_SAPPHIRE_BUD = registerBlock(
            "large_sapphire_bud",
            () -> new AmethystClusterBlock(5, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.LARGE_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 4)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("large_sapphire_bud")))
    );
    public static final RegistrySupplier<Block> SAPPHIRE_CLUSTER = registerBlock(
            "sapphire_cluster",
            () -> new AmethystClusterBlock(7, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .strength(1.5F)
                    .lightLevel(state -> 5)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("sapphire_cluster")))
    );
    public static final RegistrySupplier<Block> BUDDING_SAPPHIRE = registerBlock(
            "budding_sapphire",
            () -> new BuddingGemBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .randomTicks()
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("budding_sapphire")),
                    SMALL_SAPPHIRE_BUD, MEDIUM_SAPPHIRE_BUD, LARGE_SAPPHIRE_BUD, SAPPHIRE_CLUSTER)
    );
    public static final RegistrySupplier<Block> SMALL_TOPAZ_BUD = registerBlock(
            "small_topaz_bud",
            () -> new AmethystClusterBlock(3, 4, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.SMALL_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 1)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("small_topaz_bud")))
    );
    public static final RegistrySupplier<Block> MEDIUM_TOPAZ_BUD = registerBlock(
            "medium_topaz_bud",
            () -> new AmethystClusterBlock(4, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.MEDIUM_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 2)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("medium_topaz_bud")))
    );
    public static final RegistrySupplier<Block> LARGE_TOPAZ_BUD = registerBlock(
            "large_topaz_bud",
            () -> new AmethystClusterBlock(5, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.LARGE_AMETHYST_BUD)
                    .strength(1.5F)
                    .lightLevel(state -> 4)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("large_topaz_bud")))
    );
    public static final RegistrySupplier<Block> TOPAZ_CLUSTER = registerBlock(
            "topaz_cluster",
            () -> new AmethystClusterBlock(7, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .noOcclusion()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .strength(1.5F)
                    .lightLevel(state -> 5)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("topaz_cluster")))
    );
    public static final RegistrySupplier<Block> BUDDING_TOPAZ = registerBlock(
            "budding_topaz",
            () -> new BuddingGemBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .randomTicks()
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("budding_topaz")),
                    SMALL_TOPAZ_BUD, MEDIUM_TOPAZ_BUD, LARGE_TOPAZ_BUD, TOPAZ_CLUSTER)
    );

    // Pewter (prototype): tin + a little copper, made into tableware.
    public static final RegistrySupplier<Block> PEWTER_BLOCK = registerBlock(
            "pewter_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("pewter_block")))
    );
    public static final RegistrySupplier<Block> PEWTER_PLATE = registerBlock(
            "pewter_plate",
            () -> new net.vg.spelunkery.block.PewterPlateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL).setId(blockKey("pewter_plate")))
    );
    public static final RegistrySupplier<Block> PEWTER_TANKARD = registerBlock(
            "pewter_tankard",
            () -> new PewterDecorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL).setId(blockKey("pewter_tankard")), PewterDecorBlock.TANKARD)
    );
    public static final RegistrySupplier<Block> PEWTER_GOBLET = registerBlock(
            "pewter_goblet",
            () -> new PewterDecorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL).setId(blockKey("pewter_goblet")), PewterDecorBlock.GOBLET)
    );
    public static final RegistrySupplier<Block> PEWTER_PITCHER = registerBlock(
            "pewter_pitcher",
            () -> new PewterDecorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL).setId(blockKey("pewter_pitcher")), PewterDecorBlock.PITCHER)
    );
    public static final RegistrySupplier<Block> PEWTER_CANDLESTICK = registerBlock(
            "pewter_candlestick",
            () -> new PewterDecorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 12).setId(blockKey("pewter_candlestick")), PewterDecorBlock.CANDLESTICK)
    );

    public static final RegistrySupplier<Block> GEM_POCKET = registerBlock(
            "gem_pocket",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(2.4F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 4).setId(blockKey("gem_pocket")))
    );

    public static final RegistrySupplier<Block> MARBLE = registerBlock(
            "marble",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.TUFF).setId(blockKey("marble")))
    );

    public static final RegistrySupplier<Block> MARBLE_STAIRS = registerBlock(
            "marble_stairs",
            () -> new StairBlock(MARBLE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).setId(blockKey("marble_stairs")))
    );

    public static final RegistrySupplier<Block> MARBLE_SLAB = registerBlock(
            "marble_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).setId(blockKey("marble_slab")))
    );

    public static final RegistrySupplier<Block> MARBLE_WALL = registerBlock(
            "marble_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).forceSolidOn().setId(blockKey("marble_wall")))
    );

    public static final RegistrySupplier<Block> POLISHED_MARBLE = registerBlock(
            "polished_marble",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).sound(SoundType.POLISHED_DEEPSLATE).setId(blockKey("polished_marble")))
    );

    public static final RegistrySupplier<Block> POLISHED_MARBLE_STAIRS = registerBlock(
            "polished_marble_stairs",
            () -> new StairBlock(POLISHED_MARBLE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(POLISHED_MARBLE.get()).setId(blockKey("polished_marble_stairs")))
    );

    public static final RegistrySupplier<Block> POLISHED_MARBLE_SLAB = registerBlock(
            "polished_marble_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MARBLE.get()).setId(blockKey("polished_marble_slab")))
    );

    public static final RegistrySupplier<Block> POLISHED_MARBLE_WALL = registerBlock(
            "polished_marble_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MARBLE.get()).forceSolidOn().setId(blockKey("polished_marble_wall")))
    );

    public static final RegistrySupplier<Block> MARBLE_BRICKS = registerBlock(
            "marble_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).sound(SoundType.DEEPSLATE_BRICKS).setId(blockKey("marble_bricks")))
    );

    public static final RegistrySupplier<Block> MARBLE_BRICK_STAIRS = registerBlock(
            "marble_brick_stairs",
            () -> new StairBlock(MARBLE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARBLE_BRICKS.get()).setId(blockKey("marble_brick_stairs")))
    );

    public static final RegistrySupplier<Block> MARBLE_BRICK_SLAB = registerBlock(
            "marble_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE_BRICKS.get()).setId(blockKey("marble_brick_slab")))
    );

    public static final RegistrySupplier<Block> MARBLE_BRICK_WALL = registerBlock(
            "marble_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE_BRICKS.get()).forceSolidOn().setId(blockKey("marble_brick_wall")))
    );

    public static final RegistrySupplier<Block> MARBLE_TILES = registerBlock(
            "marble_tiles",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(MARBLE.get()).sound(SoundType.DEEPSLATE_TILES).setId(blockKey("marble_tiles")))
    );

    public static final RegistrySupplier<Block> MARBLE_TILE_STAIRS = registerBlock(
            "marble_tile_stairs",
            () -> new StairBlock(MARBLE_TILES.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARBLE_TILES.get()).setId(blockKey("marble_tile_stairs")))
    );

    public static final RegistrySupplier<Block> MARBLE_TILE_SLAB = registerBlock(
            "marble_tile_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE_TILES.get()).setId(blockKey("marble_tile_slab")))
    );

    public static final RegistrySupplier<Block> MARBLE_TILE_WALL = registerBlock(
            "marble_tile_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARBLE_TILES.get()).forceSolidOn().setId(blockKey("marble_tile_wall")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_STONE = registerBlock(
            "prismatic_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.8F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 4).setId(blockKey("prismatic_stone")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_STONE_STAIRS = registerBlock(
            "prismatic_stone_stairs",
            () -> new StairBlock(PRISMATIC_STONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).setId(blockKey("prismatic_stone_stairs")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_STONE_SLAB = registerBlock(
            "prismatic_stone_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).setId(blockKey("prismatic_stone_slab")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_STONE_WALL = registerBlock(
            "prismatic_stone_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).forceSolidOn().setId(blockKey("prismatic_stone_wall")))
    );

    public static final RegistrySupplier<Block> POLISHED_PRISMATIC_STONE = registerBlock(
            "polished_prismatic_stone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).sound(SoundType.AMETHYST_CLUSTER).setId(blockKey("polished_prismatic_stone")))
    );

    public static final RegistrySupplier<Block> POLISHED_PRISMATIC_STONE_STAIRS = registerBlock(
            "polished_prismatic_stone_stairs",
            () -> new StairBlock(POLISHED_PRISMATIC_STONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(POLISHED_PRISMATIC_STONE.get()).setId(blockKey("polished_prismatic_stone_stairs")))
    );

    public static final RegistrySupplier<Block> POLISHED_PRISMATIC_STONE_SLAB = registerBlock(
            "polished_prismatic_stone_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_PRISMATIC_STONE.get()).setId(blockKey("polished_prismatic_stone_slab")))
    );

    public static final RegistrySupplier<Block> POLISHED_PRISMATIC_STONE_WALL = registerBlock(
            "polished_prismatic_stone_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_PRISMATIC_STONE.get()).forceSolidOn().setId(blockKey("polished_prismatic_stone_wall")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_BRICKS = registerBlock(
            "prismatic_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).sound(SoundType.AMETHYST).setId(blockKey("prismatic_bricks")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_BRICK_STAIRS = registerBlock(
            "prismatic_brick_stairs",
            () -> new StairBlock(PRISMATIC_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(PRISMATIC_BRICKS.get()).setId(blockKey("prismatic_brick_stairs")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_BRICK_SLAB = registerBlock(
            "prismatic_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_BRICKS.get()).setId(blockKey("prismatic_brick_slab")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_BRICK_WALL = registerBlock(
            "prismatic_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_BRICKS.get()).forceSolidOn().setId(blockKey("prismatic_brick_wall")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_TILES = registerBlock(
            "prismatic_tiles",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_STONE.get()).sound(SoundType.AMETHYST).setId(blockKey("prismatic_tiles")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_TILE_STAIRS = registerBlock(
            "prismatic_tile_stairs",
            () -> new StairBlock(PRISMATIC_TILES.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(PRISMATIC_TILES.get()).setId(blockKey("prismatic_tile_stairs")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_TILE_SLAB = registerBlock(
            "prismatic_tile_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_TILES.get()).setId(blockKey("prismatic_tile_slab")))
    );

    public static final RegistrySupplier<Block> PRISMATIC_TILE_WALL = registerBlock(
            "prismatic_tile_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(PRISMATIC_TILES.get()).forceSolidOn().setId(blockKey("prismatic_tile_wall")))
    );

    public static final RegistrySupplier<Block> BLUE_CRYSTAL = registerBlock(
            "blue_crystal",
            () -> new SpelunkeryPointedDripstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .randomTicks()
                    .noOcclusion()
                    .lightLevel(state -> 4).setId(blockKey("blue_crystal")))
    );

    public static final RegistrySupplier<Block> GREEN_CRYSTAL = registerBlock(
            "green_crystal",
            () -> new SpelunkeryPointedDripstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .randomTicks()
                    .noOcclusion()
                    .lightLevel(state -> 4).setId(blockKey("green_crystal")))
    );

    public static final RegistrySupplier<Block> RED_CRYSTAL = registerBlock(
            "red_crystal",
            () -> new SpelunkeryPointedDripstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .randomTicks()
                    .noOcclusion()
                    .lightLevel(state -> 4).setId(blockKey("red_crystal")))
    );

    public static final RegistrySupplier<Block> YELLOW_CRYSTAL = registerBlock(
            "yellow_crystal",
            () -> new SpelunkeryPointedDripstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .randomTicks()
                    .noOcclusion()
                    .lightLevel(state -> 4).setId(blockKey("yellow_crystal")))
    );

    public static final RegistrySupplier<Block> CINDER_ROCK = registerBlock(
            "cinder_rock",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.7F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.TUFF).setId(blockKey("cinder_rock")))
    );

    public static final RegistrySupplier<Block> CINDER_ROCK_STAIRS = registerBlock(
            "cinder_rock_stairs",
            () -> new StairBlock(CINDER_ROCK.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).setId(blockKey("cinder_rock_stairs")))
    );

    public static final RegistrySupplier<Block> CINDER_ROCK_SLAB = registerBlock(
            "cinder_rock_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).setId(blockKey("cinder_rock_slab")))
    );

    public static final RegistrySupplier<Block> CINDER_ROCK_WALL = registerBlock(
            "cinder_rock_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).forceSolidOn().setId(blockKey("cinder_rock_wall")))
    );

    public static final RegistrySupplier<Block> POLISHED_CINDER = registerBlock(
            "polished_cinder",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).sound(SoundType.POLISHED_DEEPSLATE).setId(blockKey("polished_cinder")))
    );

    public static final RegistrySupplier<Block> POLISHED_CINDER_STAIRS = registerBlock(
            "polished_cinder_stairs",
            () -> new StairBlock(POLISHED_CINDER.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(POLISHED_CINDER.get()).setId(blockKey("polished_cinder_stairs")))
    );

    public static final RegistrySupplier<Block> POLISHED_CINDER_SLAB = registerBlock(
            "polished_cinder_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_CINDER.get()).setId(blockKey("polished_cinder_slab")))
    );

    public static final RegistrySupplier<Block> POLISHED_CINDER_WALL = registerBlock(
            "polished_cinder_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_CINDER.get()).forceSolidOn().setId(blockKey("polished_cinder_wall")))
    );

    public static final RegistrySupplier<Block> CINDER_BRICKS = registerBlock(
            "cinder_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).sound(SoundType.DEEPSLATE_BRICKS).setId(blockKey("cinder_bricks")))
    );

    public static final RegistrySupplier<Block> CINDER_BRICK_STAIRS = registerBlock(
            "cinder_brick_stairs",
            () -> new StairBlock(CINDER_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CINDER_BRICKS.get()).setId(blockKey("cinder_brick_stairs")))
    );

    public static final RegistrySupplier<Block> CINDER_BRICK_SLAB = registerBlock(
            "cinder_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_BRICKS.get()).setId(blockKey("cinder_brick_slab")))
    );

    public static final RegistrySupplier<Block> CINDER_BRICK_WALL = registerBlock(
            "cinder_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_BRICKS.get()).forceSolidOn().setId(blockKey("cinder_brick_wall")))
    );

    public static final RegistrySupplier<Block> CINDER_TILES = registerBlock(
            "cinder_tiles",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(CINDER_ROCK.get()).sound(SoundType.DEEPSLATE_TILES).setId(blockKey("cinder_tiles")))
    );

    public static final RegistrySupplier<Block> CINDER_TILE_STAIRS = registerBlock(
            "cinder_tile_stairs",
            () -> new StairBlock(CINDER_TILES.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CINDER_TILES.get()).setId(blockKey("cinder_tile_stairs")))
    );

    public static final RegistrySupplier<Block> CINDER_TILE_SLAB = registerBlock(
            "cinder_tile_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_TILES.get()).setId(blockKey("cinder_tile_slab")))
    );

    public static final RegistrySupplier<Block> CINDER_TILE_WALL = registerBlock(
            "cinder_tile_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CINDER_TILES.get()).forceSolidOn().setId(blockKey("cinder_tile_wall")))
    );

    public static final RegistrySupplier<Block> ASHEN_DIRT = registerBlock(
            "ashen_dirt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.6F)
                    .sound(SoundType.ROOTED_DIRT).setId(blockKey("ashen_dirt")))
    );

    public static final RegistrySupplier<Block> SCORCHED_DRIPSTONE = registerBlock(
            "scorched_dripstone",
            () -> new ScorchedDripstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.5F)
                    .sound(SoundType.POINTED_DRIPSTONE)
                    .randomTicks()
                    .noOcclusion().setId(blockKey("scorched_dripstone")))
    );

    public static final RegistrySupplier<Block> CHARRED_BONES = registerBlock(
            "charred_bones",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BONE_BLOCK).setId(blockKey("charred_bones")))
    );

    public static final RegistrySupplier<Block> MYCELIUM_MUD = registerBlock(
            "mycelium_mud",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.6F)
                    .sound(SoundType.MUD).setId(blockKey("mycelium_mud")))
    );

    public static final RegistrySupplier<Block> MYCELIUM_MUD_BRICKS = registerBlock(
            "mycelium_mud_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(MYCELIUM_MUD.get()).requiresCorrectToolForDrops().sound(SoundType.MUD_BRICKS).setId(blockKey("mycelium_mud_bricks")))
    );

    public static final RegistrySupplier<Block> MYCELIUM_MUD_BRICK_STAIRS = registerBlock(
            "mycelium_mud_brick_stairs",
            () -> new StairBlock(MYCELIUM_MUD_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MYCELIUM_MUD_BRICKS.get()).setId(blockKey("mycelium_mud_brick_stairs")))
    );

    public static final RegistrySupplier<Block> MYCELIUM_MUD_BRICK_SLAB = registerBlock(
            "mycelium_mud_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MYCELIUM_MUD_BRICKS.get()).setId(blockKey("mycelium_mud_brick_slab")))
    );

    public static final RegistrySupplier<Block> MYCELIUM_MUD_BRICK_WALL = registerBlock(
            "mycelium_mud_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MYCELIUM_MUD_BRICKS.get()).forceSolidOn().setId(blockKey("mycelium_mud_brick_wall")))
    );

    public static final RegistrySupplier<Block> FUNGAL_MAT = registerBlock(
            "fungal_mat",
            () -> new FungalMatBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.1F)
                    .noCollision()
                    .noOcclusion()
                    .sound(SoundType.MOSS).setId(blockKey("fungal_mat")))
    );

    public static final RegistrySupplier<Block> BIOLUMINESCENT_MOSS = registerBlock(
            "bioluminescent_moss",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_CYAN)
                    .strength(0.2F)
                    .sound(SoundType.MOSS)
                    .lightLevel(state -> 8).setId(blockKey("bioluminescent_moss")))
    );

    public static final RegistrySupplier<Block> GLOWCAP = registerBlock(
            "glowcap",
            () -> new GlowcapBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_CYAN)
                    .noCollision()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.FUNGUS)
                    .lightLevel(state -> 10).setId(blockKey("glowcap")))
    );

    public static final RegistrySupplier<Block> BLUE_MUSHROOM_BLOCK = registerBlock(
            "blue_mushroom_block",
            () -> new HugeMushroomBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(0.2F)
                    .sound(SoundType.WOOD).setId(blockKey("blue_mushroom_block")))
    );

    public static final RegistrySupplier<Block> BRONZE_BLOCK = registerBlock(
            "bronze_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("bronze_block")))
    );

    public static final RegistrySupplier<Block> BRONZE_TILES = registerBlock(
            "bronze_tiles",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("bronze_tiles")))
    );

    public static final RegistrySupplier<Block> BRONZE_BARS = registerBlock(
            "bronze_bars",
            () -> new IronBarsBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CHAIN)
                    .noOcclusion().setId(blockKey("bronze_bars")))
    );

    public static final RegistrySupplier<Block> BRONZE_CHAIN = registerBlock(
            "bronze_chain",
            () -> new ChainBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CHAIN)
                    .noOcclusion().setId(blockKey("bronze_chain")))
    );

    public static final RegistrySupplier<Block> BRONZE_DOOR = registerBlock(
            "bronze_door",
            () -> new net.minecraft.world.level.block.DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.COPPER, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("bronze_door")))
    );

    public static final RegistrySupplier<Block> BRONZE_TRAPDOOR = registerBlock(
            "bronze_trapdoor",
            () -> new net.minecraft.world.level.block.TrapDoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.COPPER, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false).setId(blockKey("bronze_trapdoor")))
    );

    /** Signal 1 per 2 entities, full at 30 (between gold's 15 and iron's 150). */
    public static final RegistrySupplier<Block> SILVER_PRESSURE_PLATE = registerBlock(
            "silver_weighted_pressure_plate",
            () -> new net.minecraft.world.level.block.WeightedPressurePlateBlock(30, net.minecraft.world.level.block.state.properties.BlockSetType.GOLD, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .noCollision()
                    .strength(0.5F)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("silver_weighted_pressure_plate")))
    );

    /** Signal 1 per 4 entities, full at 60. */
    public static final RegistrySupplier<Block> ELECTRUM_PRESSURE_PLATE = registerBlock(
            "electrum_weighted_pressure_plate",
            () -> new net.minecraft.world.level.block.WeightedPressurePlateBlock(60, net.minecraft.world.level.block.state.properties.BlockSetType.IRON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .noCollision()
                    .strength(0.5F)
                    .pushReaction(PushReaction.DESTROY).setId(blockKey("electrum_weighted_pressure_plate")))
    );


    public static final RegistrySupplier<Block> BRONZE_LANTERN = registerBlock(
            "bronze_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .noOcclusion()
                    .lightLevel(state -> 15).setId(blockKey("bronze_lantern")))
    );

    public static final RegistrySupplier<Block> INVAR_BLOCK = registerBlock(
            "invar_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.5F, 6.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("invar_block")))
    );

    public static final RegistrySupplier<Block> INVAR_TILES = registerBlock(
            "invar_tiles",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.5F, 6.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("invar_tiles")))
    );

    public static final RegistrySupplier<Block> DAMAGED_INVAR_ANVIL = registerBlock(
            "damaged_invar_anvil",
            () -> new InvarAnvilBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(6.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.ANVIL).setId(blockKey("damaged_invar_anvil")), null)
    );

    public static final RegistrySupplier<Block> CHIPPED_INVAR_ANVIL = registerBlock(
            "chipped_invar_anvil",
            () -> new InvarAnvilBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(6.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.ANVIL).setId(blockKey("chipped_invar_anvil")), DAMAGED_INVAR_ANVIL::get)
    );

    public static final RegistrySupplier<Block> INVAR_ANVIL = registerBlock(
            "invar_anvil",
            () -> new InvarAnvilBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(6.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.ANVIL).setId(blockKey("invar_anvil")), CHIPPED_INVAR_ANVIL::get)
    );

    public static final RegistrySupplier<Block> ROSE_GOLD_BLOCK = registerBlock(
            "rose_gold_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("rose_gold_block")))
    );

    public static final RegistrySupplier<Block> ROSE_GOLD_TILES = registerBlock(
            "rose_gold_tiles",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("rose_gold_tiles")))
    );

    public static final RegistrySupplier<Block> ELECTRUM_BLOCK = registerBlock(
            "electrum_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("electrum_block")))
    );

    public static final RegistrySupplier<Block> ELECTRUM_TILES = registerBlock(
            "electrum_tiles",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).setId(blockKey("electrum_tiles")))
    );

    public static final RegistrySupplier<Block> ROPE = registerBlockWithoutItem(
            "rope",
            () -> new RopeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOL)
                    .strength(0.3F)
                    .sound(SoundType.CHAIN)
                    .noCollision()
                    .noOcclusion().setId(blockKey("rope")))
    );

    public static final RegistrySupplier<Block> CRUCIBLE = registerBlock(
            "crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("crucible")))
    );

    public static final RegistrySupplier<Block> FOUNDRY = registerBlock(
            "foundry",
            () -> new FoundryBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).setId(blockKey("foundry")))
    );

    private static boolean initialized;

    private SpelunkeryBlocks() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        initialized = true;
        BLOCKS.register();
    }


    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, name));
    }

    private static <T extends Block> RegistrySupplier<T> registerBlock(String name, Supplier<T> supplier) {
        RegistrySupplier<T> block = BLOCKS.register(name, supplier);
        SpelunkeryItems.registerBlockItem(name, block::get);
        return block;
    }

    private static <T extends Block> RegistrySupplier<T> registerBlockWithoutItem(String name, Supplier<T> supplier) {
        return BLOCKS.register(name, supplier);
    }
}
