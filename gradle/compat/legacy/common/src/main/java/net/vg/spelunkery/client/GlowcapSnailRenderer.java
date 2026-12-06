package net.vg.spelunkery.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.client.model.GlowcapSnailModel;
import net.vg.spelunkery.entity.GlowcapSnail;

/** Draws the glowcap snail with one of four shell variants, each with its own model, texture and glow layer (pre-26 renderer API). */
public class GlowcapSnailRenderer extends MobRenderer<GlowcapSnail, GlowcapSnailModel> {
    private static final String[] NAMES = {"glowcap_snail", "glowcap_snail_tidy", "glowcap_snail_coiled", "glowcap_snail_pebble"};
    private final GlowcapSnailModel[] models;
    private final Identifier[] textures = new Identifier[4];
    private final RenderType[] glows = new RenderType[4];

    public GlowcapSnailRenderer(EntityRendererProvider.Context context) {
        super(context, new GlowcapSnailModel(context.bakeLayer(GlowcapSnailModel.LAYER)), 0.25F);
        this.models = new GlowcapSnailModel[] {
                this.model,
                new GlowcapSnailModel(context.bakeLayer(GlowcapSnailModel.LAYER_TIDY)),
                new GlowcapSnailModel(context.bakeLayer(GlowcapSnailModel.LAYER_COILED)),
                new GlowcapSnailModel(context.bakeLayer(GlowcapSnailModel.LAYER_PEBBLE))};
        for (int i = 0; i < 4; i++) {
            textures[i] = Spelunkery.id("textures/entity/" + NAMES[i] + ".png");
            glows[i] = RenderType.eyes(Spelunkery.id("textures/entity/" + NAMES[i] + "_glow.png"));
        }
        this.addLayer(new RenderLayer<GlowcapSnail, GlowcapSnailModel>(this) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffers, int light, GlowcapSnail snail, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
                this.getParentModel().renderToBuffer(poseStack, buffers.getBuffer(glows[variant(snail)]), 15728640, OverlayTexture.NO_OVERLAY);
            }
        });
    }

    private static int variant(GlowcapSnail snail) {
        return Math.floorMod(snail.getVariant(), 4);
    }

    @Override
    public void render(GlowcapSnail snail, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        this.model = models[variant(snail)];
        super.render(snail, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    public Identifier getTextureLocation(GlowcapSnail snail) {
        return textures[variant(snail)];
    }
}
