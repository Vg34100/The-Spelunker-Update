package net.vg.spelunkery.mixin;

import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

/** Rose gold filigree raises an armor piece's enchantability (26.x does this with the enchantable component). */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Unique
    private static final ThreadLocal<ItemStack> spelunkery$stack = new ThreadLocal<>();

    @Inject(method = "getEnchantmentCost", at = @At("HEAD"))
    private static void spelunkery$rememberCost(RandomSource random, int slot, int bookshelves, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        spelunkery$stack.set(stack);
    }

    @Inject(method = "selectEnchantment", at = @At("HEAD"))
    private static void spelunkery$rememberSelect(RandomSource random, ItemStack stack, int level, Stream<Holder<Enchantment>> possible, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        spelunkery$stack.set(stack);
    }

    /* vanilla and Fabric read the item's value */
    @Redirect(method = {"getEnchantmentCost", "selectEnchantment"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getEnchantmentValue()I"), require = 0)
    private static int spelunkery$itemValue(Item item) {
        return item.getEnchantmentValue() + ArmorUpgradeHelper.enchantabilityBonus(spelunkery$stack.get());
    }

    /* NeoForge and Forge read it through the stack */
    @Redirect(method = {"getEnchantmentCost", "selectEnchantment"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentValue()I"), require = 0)
    private static int spelunkery$stackValue(ItemStack stack) {
        return stack.getItem().getEnchantmentValue() + ArmorUpgradeHelper.enchantabilityBonus(stack);
    }
}
