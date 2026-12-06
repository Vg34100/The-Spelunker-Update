package net.vg.spelunkery.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.client.model.GlowcapSnailModel;
import net.vg.spelunkery.entity.GlowcapSnail;

/** Draws the glowcap snail with one of four shell variants, each with its own model, texture and glow layer. */
public class GlowcapSnailRenderer extends MobRenderer<GlowcapSnail, GlowcapSnailRenderer.State, GlowcapSnailModel> {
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
            glows[i] = RenderTypes.eyes(Spelunkery.id("textures/entity/" + NAMES[i] + "_glow.png"));
        }
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, State state, float yRot, float xRot) {
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, glows[state.variant], light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
            }
        });
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = models[state.variant];
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GlowcapSnail entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.variant = Math.floorMod(entity.getVariant(), 4);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return textures[state.variant];
    }

    public static class State extends LivingEntityRenderState {
        public int variant;
    }
}
