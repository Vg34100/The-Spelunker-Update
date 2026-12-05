package net.vg.spelunkery.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.vg.spelunkery.Spelunkery;

/** Matches glowcap_snail.bbmodel (Blockbench): foot, head with eye stalks, glowcap shell. */
public class GlowcapSnailModel extends HierarchicalModel<net.vg.spelunkery.entity.GlowcapSnail> {
    private final ModelPart root;

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Spelunkery.id("glowcap_snail"), "main");
    // prototype variants for comparison: tidy (refined original), coiled (real shell + sprouts), pebble (tiny)
    public static final ModelLayerLocation LAYER_TIDY = new ModelLayerLocation(Spelunkery.id("glowcap_snail_tidy"), "main");
    public static final ModelLayerLocation LAYER_COILED = new ModelLayerLocation(Spelunkery.id("glowcap_snail_coiled"), "main");
    public static final ModelLayerLocation LAYER_PEBBLE = new ModelLayerLocation(Spelunkery.id("glowcap_snail_pebble"), "main");
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart shell;

    public GlowcapSnailModel(ModelPart root) {
        this.root = root;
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

    public static LayerDefinition createTidyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -2F, -5F, 4F, 2F, 10F), PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-1.5F, -3F, -1F, 3F, 3F, 2F)
                .texOffs(10, 12).addBox(0.5F, -6F, -1F, 1F, 3F, 1F)
                .texOffs(10, 12).addBox(-1.5F, -6F, -1F, 1F, 3F, 1F), PartPose.offset(0F, -2F, -4F));
        body.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(28, 9).addBox(-2F, -2F, -2F, 4F, 2F, 4F)
                .texOffs(28, 0).addBox(-3F, -5F, -3F, 6F, 3F, 6F), PartPose.offset(0F, -2F, 0.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createCoiledLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -2F, -5F, 4F, 2F, 10F), PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-1.5F, -3F, -1F, 3F, 3F, 2F)
                .texOffs(10, 12).addBox(0.5F, -6F, -1F, 1F, 3F, 1F)
                .texOffs(10, 12).addBox(-1.5F, -6F, -1F, 1F, 3F, 1F), PartPose.offset(0F, -2F, -4F));
        body.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2F, -5F, -2F, 4F, 5F, 6F)
                .texOffs(60, 0).addBox(0F, -6F, 1F, 1F, 1F, 1F)
                .texOffs(48, 0).addBox(-1F, -8F, 0F, 3F, 2F, 3F)
                .texOffs(56, 6).addBox(-1F, -6F, -1F, 1F, 1F, 1F)
                .texOffs(48, 6).addBox(-2F, -7F, -2F, 2F, 1F, 2F), PartPose.offset(0F, -2F, 1F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createPebbleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -2F, -4F, 3F, 2F, 7F), PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-1.5F, -2F, -1F, 3F, 2F, 2F)
                .texOffs(10, 9).addBox(0.5F, -4F, -1F, 1F, 2F, 1F)
                .texOffs(10, 9).addBox(-1.5F, -4F, -1F, 1F, 2F, 1F), PartPose.offset(0F, -2F, -3F));
        body.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.5F, -2F, -2.5F, 5F, 2F, 5F)
                .texOffs(40, 0).addBox(-1.5F, -3F, -1.5F, 3F, 1F, 3F), PartPose.offset(0F, -2F, 0.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }
    @Override
    public void setupAnim(net.vg.spelunkery.entity.GlowcapSnail entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        LegacyAnimState state = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float walk = state.walkAnimationPos;
        float speed = Math.min(1.0F, state.walkAnimationSpeed * 4.0F);
        // the foot stretches and squashes as it crawls; the head and cap sway with it
        this.body.zScale = 1.0F + 0.08F * Mth.sin(walk * 0.8F) * speed;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + 0.12F * Mth.sin(state.ageInTicks * 0.08F);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
        this.shell.zRot = 0.06F * Mth.sin(walk * 0.4F) * speed;
    }
}
