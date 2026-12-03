package net.vg.spelunkery.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.item.ArmorUpgrade;
import net.vg.spelunkery.item.ArmorUpgradeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the armor upgrade (nickel rim, silver lining, rose gold filigree) over any worn armor, as an extra equipment layer. */
@Mixin(EquipmentLayerRenderer.class)
public abstract class ArmorUpgradeOverlayMixin {
    @Unique
    private static boolean spelunkery$drawingOverlay;

    @Shadow
    public abstract <S> void renderLayers(EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAssetId, Model<? super S> model, S state,
                                          ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                                          Identifier playerTextureOverride, int outlineColor, int order);

    @Inject(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At("TAIL"), require = 0)
    private <S> void spelunkery$upgradeOverlay(EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAssetId, Model<? super S> model, S state,
                                               ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                                               Identifier playerTextureOverride, int outlineColor, int order, CallbackInfo ci) {
        if (spelunkery$drawingOverlay || itemStack.isEmpty()) return;
        ArmorUpgrade upgrade = ArmorUpgradeHelper.getUpgrade(itemStack);
        // Upgraded iron already wears its own full texture.
        if (upgrade == null || equipmentAssetId.identifier().getPath().equals(upgrade.equipmentAsset())) return;
        spelunkery$drawingOverlay = true;
        try {
            renderLayers(layerType, ResourceKey.create(EquipmentAssets.ROOT_ID, Spelunkery.id("upgrade_" + upgrade.id())), model, state, ItemStack.EMPTY,
                    poseStack, submitNodeCollector, lightCoords, null, outlineColor, order + 8);
        } finally {
            spelunkery$drawingOverlay = false;
        }
    }
}
