package net.vg.spelunkery.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.recipe.ArmorUpgradeSmithingRecipe;
import net.vg.spelunkery.recipe.FoundryRecipe;
import net.vg.spelunkery.registry.SpelunkeryBlocks;
import net.vg.spelunkery.registry.SpelunkeryItems;

import java.util.List;

@JeiPlugin
public class SpelunkeryJeiPlugin implements IModPlugin {
    private static final Identifier PLUGIN_ID = Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new FoundryCategory(guiHelper));
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getSmithingCategory().addExtension(ArmorUpgradeSmithingRecipe.class, new ArmorUpgradeSmithingExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registerFoundryRecipes(registration);
        registerBrewingRecipes(registration);
        registerSmithingRecipes(registration);
        registerInfo(registration);
    }

    /** Info pages for things the game never explains on its own. */
    private void registerInfo(IRecipeRegistration registration) {
        info(registration, SpelunkeryItems.EMBER.get(),
                "Throw coal or charcoal to a Cinder Beetle in the Magma Vaults. It eats it and drops an Ember about 30 seconds later.",
                "An Ember smelts 12 items in a furnace, and adds one lava use to a Crucible.");
        info(registration, SpelunkeryItems.GLOW_MUCUS.get(),
                "Glowcap Snails leave a glob of Glow Mucus behind every few minutes.",
                "It works like a glow ink sac: use it on a sign to make the text glow, or craft it with an item frame.");
        info(registration, SpelunkeryItems.CAVE_OLM_BUCKET.get(),
                "Catch a Cave Olm with a water bucket. Olms swim away from light and feel hostile mobs moving within 16 blocks.",
                "When one does, it twitches and sends out a vibration: keep an olm in a tank next to a sculk sensor for a mob alarm.");
        info(registration, SpelunkeryBlocks.BUDDING_RUBY.get().asItem(),
                "Found in ruby geodes in the Magma Vaults. Like budding amethyst, it slowly grows ruby buds into clusters. Mine a cluster with a pickaxe for rubies.");
        info(registration, SpelunkeryBlocks.BUDDING_SAPPHIRE.get().asItem(),
                "Found in sapphire geodes in the Marble Caves. Like budding amethyst, it slowly grows sapphire buds into clusters. Mine a cluster with a pickaxe for sapphires.");
        info(registration, SpelunkeryBlocks.BUDDING_TOPAZ.get().asItem(),
                "Found in topaz geodes in the Crystal Caverns. Like budding amethyst, it slowly grows topaz buds into clusters. Mine a cluster with a pickaxe for topaz shards.");
        info(registration, SpelunkeryItems.LUMEN_MOTH_SPAWN_EGG.get(),
                "Lumen Moths fly to the nearest bright light and circle it. They drop glowstone dust.");
        info(registration, SpelunkeryItems.GLOOMCRAWLER_SPAWN_EGG.get(),
                "Gloomcrawlers climb walls, hunt players standing in the dark and snuff out torches. Their bite brings Darkness.");
        info(registration, SpelunkeryItems.PRISM_CRAB_SPAWN_EGG.get(),
                "Prism Crabs scuttle away from players in the Crystal Caverns and drop topaz shards.");
        info(registration, SpelunkeryItems.GLOWCAP_STEW.get(),
                "A mushroom stew made with glowcaps from the Fungal Grottos. Eating it gives 30 seconds of Night Vision.");
    }

    private static void info(IRecipeRegistration registration, net.minecraft.world.item.Item item, String... lines) {
        net.minecraft.network.chat.Component[] text = new net.minecraft.network.chat.Component[lines.length];
        for (int i = 0; i < lines.length; i++) text[i] = net.minecraft.network.chat.Component.literal(lines[i]);
        registration.addItemStackInfo(new ItemStack(item), text);
    }

    private void registerFoundryRecipes(IRecipeRegistration registration) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return;

        List<FoundryRecipe> foundryRecipes = server.getRecipeManager().getRecipes().stream()
                .filter(h -> h.value() instanceof FoundryRecipe)
                .map(h -> (FoundryRecipe) h.value())
                .toList();
        if (!foundryRecipes.isEmpty()) {
            registration.addRecipes(FoundryCategory.TYPE, foundryRecipes);
        }
    }

    private void registerBrewingRecipes(IRecipeRegistration registration) {
        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        ItemStack thickPotion = PotionContents.createItemStack(Items.POTION, Potions.THICK);

        List<IJeiBrewingRecipe> brewingRecipes = List.of(
                factory.createBrewingRecipe(
                        List.of(new ItemStack(SpelunkeryItems.TOPAZ_SHARD.get())),
                        thickPotion,
                        new ItemStack(SpelunkeryItems.SPELUNKERS_BREW.get()),
                        Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, "brewing/spelunkers_brew")
                ),
                factory.createBrewingRecipe(
                        List.of(new ItemStack(SpelunkeryItems.BAT_WING.get())),
                        thickPotion,
                        new ItemStack(SpelunkeryItems.DANGERSENSE_TONIC.get()),
                        Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, "brewing/dangersense_tonic")
                ),
                factory.createBrewingRecipe(
                        List.of(new ItemStack(Items.IRON_INGOT)),
                        thickPotion,
                        new ItemStack(SpelunkeryItems.MINERS_TONIC.get()),
                        Identifier.fromNamespaceAndPath(Spelunkery.MOD_ID, "brewing/miners_tonic")
                )
        );
        registration.addRecipes(RecipeTypes.BREWING, brewingRecipes);
    }

    @SuppressWarnings("unchecked")
    private void registerSmithingRecipes(IRecipeRegistration registration) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return;

        List<RecipeHolder<SmithingRecipe>> holders = server.getRecipeManager().getRecipes().stream()
                .filter(h -> h.value() instanceof ArmorUpgradeSmithingRecipe)
                .map(h -> (RecipeHolder<SmithingRecipe>) (RecipeHolder<?>) h)
                .toList();
        if (!holders.isEmpty()) {
            registration.addRecipes(RecipeTypes.SMITHING, holders);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(SpelunkeryBlocks.FOUNDRY.get()), FoundryCategory.TYPE);
    }
}
