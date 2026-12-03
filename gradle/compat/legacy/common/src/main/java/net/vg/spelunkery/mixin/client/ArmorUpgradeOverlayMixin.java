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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the armor upgrade (nickel rim, silver lining, rose gold filigree) over any worn armor piece. */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorUpgradeOverlayMixin {
    private static final String PIECE = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V";
    // NeoForge renders through this overload instead.
    private static final String NEO_PIECE = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V";

    @Inject(method = PIECE, at = @At("RETURN"), require = 0)
    private void spelunkery$upgradeOverlay(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        spelunkery$draw(poseStack, buffers, entity, slot, light, model);
    }

    @Inject(method = NEO_PIECE, at = @At("RETURN"), require = 0)
    private void spelunkery$upgradeOverlayNeo(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model,
                                             float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        spelunkery$draw(poseStack, buffers, entity, slot, light, model);
    }

    private static void spelunkery$draw(PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty()) return;
        ArmorUpgrade upgrade = ArmorUpgradeHelper.getUpgrade(stack);
        if (upgrade == null) return;
        String layer = slot == EquipmentSlot.LEGS ? "1" : "0";
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("spelunkery", "textures/equipment/upgrade_" + upgrade.id() + "_layer_" + layer + ".png");
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, -1);
    }
}
