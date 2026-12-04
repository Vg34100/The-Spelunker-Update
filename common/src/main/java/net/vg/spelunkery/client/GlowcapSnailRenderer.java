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
    private static final Identifier TEXTURE = Spelunkery.id("textures/entity/glowcap_snail.png");
    private static final RenderType GLOW = RenderTypes.eyes(Spelunkery.id("textures/entity/glowcap_snail_glow.png"));

    public GlowcapSnailRenderer(EntityRendererProvider.Context context) {
        super(context, new GlowcapSnailModel(context.bakeLayer(GlowcapSnailModel.LAYER)), 0.3F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
