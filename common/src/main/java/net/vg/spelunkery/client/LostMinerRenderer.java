package net.vg.spelunkery.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.vg.spelunkery.Spelunkery;

public class LostMinerRenderer extends ZombieRenderer {
    private static final Identifier TEXTURE = Spelunkery.id("textures/entity/lost_miner.png");

    public LostMinerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
}
