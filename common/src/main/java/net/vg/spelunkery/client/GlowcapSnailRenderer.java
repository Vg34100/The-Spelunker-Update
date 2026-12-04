package net.vg.spelunkery.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;
import net.vg.spelunkery.client.model.GlowcapSnailModel;
import net.vg.spelunkery.entity.GlowcapSnail;

public class GlowcapSnailRenderer extends MobRenderer<GlowcapSnail, LivingEntityRenderState, GlowcapSnailModel> {
    private final Identifier texture;

    public GlowcapSnailRenderer(EntityRendererProvider.Context context) {
        this(context, GlowcapSnailModel.LAYER, "glowcap_snail", 0.3F);
    }

    public GlowcapSnailRenderer(EntityRendererProvider.Context context, net.minecraft.client.model.geom.ModelLayerLocation layer, String name, float shadow) {
        super(context, new GlowcapSnailModel(context.bakeLayer(layer)), shadow);
        this.texture = Spelunkery.id("textures/entity/" + name + ".png");
        RenderType glow = RenderTypes.eyes(Spelunkery.id("textures/entity/" + name + "_glow.png"));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return texture;
    }
}
