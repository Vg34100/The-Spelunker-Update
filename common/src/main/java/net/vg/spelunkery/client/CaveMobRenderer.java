package net.vg.spelunkery.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.vg.spelunkery.Spelunkery;

/** Shared renderer for the prototype cave mobs: one texture plus an optional full-bright glow layer. */
public class CaveMobRenderer<T extends Mob> extends MobRenderer<T, LivingEntityRenderState, EntityModel<LivingEntityRenderState>> {
    private final Identifier texture;

    public CaveMobRenderer(EntityRendererProvider.Context context, EntityModel<LivingEntityRenderState> model, String name, float shadow, boolean glow) {
        super(context, model, shadow);
        this.texture = Spelunkery.id("textures/entity/" + name + ".png");
        if (glow) {
            RenderType type = RenderTypes.eyes(Spelunkery.id("textures/entity/" + name + "_glow.png"));
            this.addLayer(new EyesLayer<>(this) {
                @Override
                public RenderType renderType() {
                    return type;
                }
            });
        }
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
