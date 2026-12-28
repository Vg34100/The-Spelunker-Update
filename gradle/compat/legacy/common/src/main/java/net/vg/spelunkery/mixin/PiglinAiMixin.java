package net.vg.spelunkery.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Before 26.1 piglins only check for the gold armor material; rose gold armor (piglin_safe_armor tag) counts too. */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
    private static final TagKey<Item> SPELUNKERY$SAFE_ARMOR = TagKey.create(Registries.ITEM, ResourceLocation.withDefaultNamespace("piglin_safe_armor"));

    @Inject(method = "isWearingGold", at = @At("HEAD"), cancellable = true)
    private static void spelunkery$roseGoldCounts(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        for (ItemStack stack : entity.getArmorSlots()) {
            if (stack.is(SPELUNKERY$SAFE_ARMOR)) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
