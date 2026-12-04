package net.vg.spelunkery.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.vg.spelunkery.Spelunkery;

/** Matches glowcap_snail.bbmodel (Blockbench): foot, head with eye stalks, glowcap shell. */
public class GlowcapSnailModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Spelunkery.id("glowcap_snail"), "main");
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart shell;

    public GlowcapSnailModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.shell = body.getChild("shell");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -3.0F, -6.0F, 4.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1.5F, -3.0F, -2.0F, 3.0F, 5.0F, 2.0F)
                .texOffs(12, 14).addBox(0.5F, -6.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(12, 14).addBox(-1.5F, -6.0F, -2.0F, 1.0F, 3.0F, 1.0F), PartPose.offset(0.0F, -3.0F, -6.0F));
        body.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(32, 12).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(32, 0).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 4.0F, 8.0F), PartPose.offset(0.0F, -3.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationPos;
        float speed = Math.min(1.0F, state.walkAnimationSpeed * 4.0F);
        // the foot stretches and squashes as it crawls; the head and cap sway with it
        this.body.zScale = 1.0F + 0.08F * Mth.sin(walk * 0.8F) * speed;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + 0.12F * Mth.sin(state.ageInTicks * 0.08F);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
        this.shell.zRot = 0.06F * Mth.sin(walk * 0.4F) * speed;
    }
}
