package net.vg.spelunkery.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.vg.spelunkery.Spelunkery;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Map;

/** Client side: what our ores and gem clusters drop, what budding gems grow, and that buds are not ripe yet. */
public enum BlockHintTooltip implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = Spelunkery.id("block_hints");
    private static final Map<String, String> DROPS = Map.of(
            "tin_ore", "raw_tin", "deepslate_tin_ore", "raw_tin",
            "nickel_ore", "raw_nickel", "deepslate_nickel_ore", "raw_nickel",
            "silver_ore", "raw_silver", "deepslate_silver_ore", "raw_silver",
            "ruby_cluster", "ruby", "sapphire_cluster", "sapphire", "topaz_cluster", "topaz_shard");
    private static final Map<String, String> GEMS = Map.of("ruby", "ruby", "sapphire", "sapphire", "topaz", "topaz_shard");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(accessor.getBlockState().getBlock());
        if (!Spelunkery.MOD_ID.equals(id.getNamespace())) return;
        String path = id.getPath();
        String drop = DROPS.get(path);
        if (drop != null) {
            line(tooltip, "jade.spelunkery.drops", drop);
            return;
        }
        if (path.startsWith("budding_")) {
            String gem = GEMS.get(path.substring("budding_".length()));
            if (gem != null) line(tooltip, "jade.spelunkery.budding", gem);
            return;
        }
        if (path.endsWith("_bud")) {
            tooltip.add(Component.translatable("jade.spelunkery.bud").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void line(ITooltip tooltip, String key, String itemPath) {
        ItemStack stack = BuiltInRegistries.ITEM.getOptional(Spelunkery.id(itemPath)).map(ItemStack::new).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) return;
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        JadeCompat.appendItem(tooltip, stack);
        tooltip.append(stack.getHoverName().copy().withStyle(ChatFormatting.WHITE));
    }
}
