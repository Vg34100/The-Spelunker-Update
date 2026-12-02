package net.vg.spelunkery.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.vg.spelunkery.item.MinerHelmetGem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the worn miner's helmet texture for the socketed gem's lamp colour. */
@Mixin(HumanoidArmorLayer.class)
public abstract class MinerHelmetArmorTextureMixin {
    @Unique
    private static MinerHelmetGem spelunkery$wornGem;

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), require = 0)
    private void spelunkery$captureGem(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        spelunkery$wornGem = slot == EquipmentSlot.HEAD ? MinerHelmetHelper.getGem(entity.getItemBySlot(slot)) : null;
    }

    @Inject(method = "renderArmorPiece", at = @At("RETURN"), require = 0)
    private void spelunkery$clearGem(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        spelunkery$wornGem = null;
    }

    @ModifyArg(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"), require = 0)
    private ResourceLocation spelunkery$gemTexture(ResourceLocation texture) {
        MinerHelmetGem gem = spelunkery$wornGem;
        if (gem == null || !texture.getPath().contains("miners_helmet_layer")) {
            return texture;
        }
        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(),
                texture.getPath().replace("miners_helmet_layer", "miners_helmet_" + gem.id() + "_layer"));
    }
}
