package net.vg.spelunkery.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.vg.spelunkery.item.ArmorUpgrade;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import net.vg.spelunkery.item.MinerHelmetGem;
import net.vg.spelunkery.item.MinerHelmetHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the worn miner's helmet texture for the socketed gem's lamp colour, and draws armor upgrade overlays over any worn piece. */
@Mixin(HumanoidArmorLayer.class)
public abstract class MinerHelmetArmorTextureMixin {
    @Unique
    private static MinerHelmetGem spelunkery$wornGem;

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V", at = @At("HEAD"), require = 0)
    private void spelunkery$captureGem(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        spelunkery$wornGem = slot == EquipmentSlot.HEAD ? MinerHelmetHelper.getGem(entity.getItemBySlot(slot)) : null;
    }

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V", at = @At("RETURN"), require = 0)
    private void spelunkery$clearGem(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        spelunkery$wornGem = null;
        spelunkery$upgradeOverlay(poseStack, buffers, entity, slot, light, model);
    }

    // neoforge-only:start (the build strips this block for Fabric and Forge, where the overload does not exist)
    private static final String NEO_PIECE = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V";

    // NeoForge renders through this overload instead.
    @Inject(method = NEO_PIECE, at = @At("HEAD"), require = 0)
    private void spelunkery$captureGemNeo(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model,
                                          float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        spelunkery$captureGem(poseStack, buffers, entity, slot, light, model, ci);
    }

    @Inject(method = NEO_PIECE, at = @At("RETURN"), require = 0)
    private void spelunkery$clearGemNeo(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model,
                                        float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        spelunkery$wornGem = null;
        spelunkery$upgradeOverlay(poseStack, buffers, entity, slot, light, model);
    }
    // neoforge-only:end

    /** Armor upgrade (nickel rim, silver lining, rose gold filigree) drawn over the piece just rendered. */
    @Unique
    private static void spelunkery$upgradeOverlay(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty()) return;
        ArmorUpgrade upgrade = ArmorUpgradeHelper.getUpgrade(stack);
        if (upgrade == null) return;
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("spelunkery",
                "textures/equipment/upgrade_" + upgrade.id() + "_layer_" + (slot == EquipmentSlot.LEGS ? "1" : "0") + ".png");
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, -1);
    }

    // NeoForge/Forge add a renderModel overload that does the drawing; "*" covers every overload.
    @ModifyArg(method = "renderModel*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"), require = 0)
    private ResourceLocation spelunkery$gemTexture(ResourceLocation texture) {
        MinerHelmetGem gem = spelunkery$wornGem;
        if (gem == null || !texture.getPath().contains("miners_helmet_layer")) {
            return texture;
        }
        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(),
                texture.getPath().replace("miners_helmet_layer", "miners_helmet_" + gem.id() + "_layer"));
    }
}
