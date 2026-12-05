package net.vg.spelunkery.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.vg.spelunkery.Spelunkery;

/** Shared renderer for the cave mobs: one texture plus an optional full-bright glow layer (pre-26 renderer API). */
public class CaveMobRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {
    private final Identifier texture;

    public CaveMobRenderer(EntityRendererProvider.Context context, EntityModel<T> model, String name, float shadow, boolean glow) {
        super(context, model, shadow);
        this.texture = Spelunkery.id("textures/entity/" + name + ".png");
        if (glow) {
            RenderType type = RenderType.eyes(Spelunkery.id("textures/entity/" + name + "_glow.png"));
            this.addLayer(new EyesLayer<T, EntityModel<T>>(this) {
                @Override
                public RenderType renderType() {
                    return type;
                }
            });
        }
    }

    @Override
    public Identifier getTextureLocation(T entity) {
        return texture;
    }
}
