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

/** Prototype cave mobs. Each layer matches its Blockbench model (cinder_beetle, prism_crab, cave_olm, lumen_moth, gloomcrawler). */
public final class CaveMobModels {
    public static final ModelLayerLocation CINDER_BEETLE = layer("cinder_beetle");
    public static final ModelLayerLocation PRISM_CRAB = layer("prism_crab");
    public static final ModelLayerLocation CAVE_OLM = layer("cave_olm");
    public static final ModelLayerLocation LUMEN_MOTH = layer("lumen_moth");
    public static final ModelLayerLocation GLOOMCRAWLER = layer("gloomcrawler");

    private CaveMobModels() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Spelunkery.id(name), "main");
    }

    public static LayerDefinition createCinderBeetleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -5F, -4F, 8F, 5F, 9F), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(-4.5F, 21F, -2.5F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(4.5F, 21F, -2.5F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(-4.5F, 21F, 0.5F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(4.5F, 21F, 0.5F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(-4.5F, 21F, 3.5F));
        root.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F), PartPose.offset(4.5F, 21F, 3.5F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-2.5F, -2F, -3F, 5F, 3F, 3F)
                .texOffs(16, 14).addBox(-2F, 0F, -5F, 1F, 1F, 2F)
                .texOffs(16, 14).addBox(1F, 0F, -5F, 1F, 1F, 2F), PartPose.offset(0F, -1F, -4F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createPrismCrabLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -3F, -4F, 5F, 3F, 8F)
                .texOffs(26, 0).addBox(-1F, -6F, -2F, 2F, 3F, 2F)
                .texOffs(34, 0).addBox(0.5F, -5F, 1F, 1F, 2F, 1F)
                .texOffs(34, 0).addBox(-1.5F, -4F, 2F, 1F, 1F, 1F)
                .texOffs(38, 0).addBox(-3.5F, -4F, -2F, 1F, 2F, 1F)
                .texOffs(38, 0).addBox(-3.5F, -4F, 1F, 1F, 2F, 1F), PartPose.offset(0F, 22F, 0F));
        root.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(-1F, 22F, -3.5F, -0.6F, 0F, 0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(1F, 22F, -3.5F, -0.6F, 0F, 0F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(-1F, 22F, 3.5F, 0.6F, 0F, 0F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(1F, 22F, 3.5F, 0.6F, 0F, 0F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(2F, 22F, -3.5F, -0.6F, 0F, 0F));
        root.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(2F, 22F, 3.5F, 0.6F, 0F, 0F));
        body.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-3F, -1F, -1F, 3F, 2F, 2F), PartPose.offset(-2.5F, -1F, -3F));
        body.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-3F, -1F, -1F, 3F, 2F, 2F), PartPose.offset(-2.5F, -1F, 3F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createCaveOlmLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -2F, -4.5F, 3F, 2F, 9F), PartPose.offset(0F, 22F, 0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-2F, -2F, -3F, 4F, 2F, 3F)
                .texOffs(14, 11).addBox(-3F, -3F, -2F, 1F, 2F, 1F)
                .texOffs(14, 11).addBox(2F, -3F, -2F, 1F, 2F, 1F), PartPose.offset(0F, 0F, -4.5F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-0.5F, -2.5F, 0F, 1F, 3F, 7F), PartPose.offset(0F, 0F, 4.5F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offsetAndRotation(-1.5F, 0F, -3F, 0F, 0F, -0.4F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offsetAndRotation(1.5F, 0F, -3F, 0F, 0F, 0.4F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offsetAndRotation(-1.5F, 0F, 3F, 0F, 0F, -0.4F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offsetAndRotation(1.5F, 0F, 3F, 0F, 0F, 0.4F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createLumenMothLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -1F, -2F, 2F, 2F, 4F), PartPose.offset(0F, 18F, 0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-1F, -1F, -2F, 2F, 2F, 2F)
                .texOffs(8, 6).addBox(0.5F, -3F, -2.5F, 1F, 2F, 0F)
                .texOffs(8, 6).addBox(-1.5F, -3F, -2.5F, 1F, 2F, 0F), PartPose.offset(0F, 0F, -2F));
        body.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 12).addBox(0F, 0F, -3F, 7F, 0F, 6F), PartPose.offset(1F, -1F, 0F));
        body.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(26, 12).addBox(-7F, 0F, -3F, 7F, 0F, 6F), PartPose.offset(-1F, -1F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createGloomcrawlerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -3F, -3F, 5F, 3F, 3F)
                .texOffs(16, 0).addBox(-2F, -1F, -4F, 1F, 1F, 1F)
                .texOffs(16, 0).addBox(1F, -1F, -4F, 1F, 1F, 1F)
                .texOffs(20, 0).addBox(-2.5F, -4F, -5F, 1F, 1F, 3F)
                .texOffs(20, 0).addBox(1.5F, -4F, -5F, 1F, 1F, 3F), PartPose.offset(0F, 22F, -6F));
        root.addOrReplaceChild("seg0", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-2F, -3F, 0F, 4F, 3F, 3F), PartPose.offset(0F, 22F, -6F));
        root.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-2F, -3F, 0F, 4F, 3F, 3F), PartPose.offset(0F, 22F, -3F));
        root.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-2F, -3F, 0F, 4F, 3F, 3F), PartPose.offset(0F, 22F, 0F));
        root.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-2F, -3F, 0F, 4F, 3F, 3F), PartPose.offset(0F, 22F, 3F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(14, 6).addBox(-1.5F, -2F, 0F, 3F, 2F, 3F), PartPose.offset(0F, 22F, 6F));
        root.addOrReplaceChild("leg0l", CubeListBuilder.create()
                .texOffs(28, 0).addBox(0F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(2F, 21F, -4.5F, 0F, 0F, 0.75F));
        root.addOrReplaceChild("leg0r", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(-2F, 21F, -4.5F, 0F, 0F, -0.75F));
        root.addOrReplaceChild("leg1l", CubeListBuilder.create()
                .texOffs(28, 0).addBox(0F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(2F, 21F, -1.5F, 0F, 0F, 0.75F));
        root.addOrReplaceChild("leg1r", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(-2F, 21F, -1.5F, 0F, 0F, -0.75F));
        root.addOrReplaceChild("leg2l", CubeListBuilder.create()
                .texOffs(28, 0).addBox(0F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(2F, 21F, 1.5F, 0F, 0F, 0.75F));
        root.addOrReplaceChild("leg2r", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(-2F, 21F, 1.5F, 0F, 0F, -0.75F));
        root.addOrReplaceChild("leg3l", CubeListBuilder.create()
                .texOffs(28, 0).addBox(0F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(2F, 21F, 4.5F, 0F, 0F, 0.75F));
        root.addOrReplaceChild("leg3r", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-3F, 0F, -0.5F, 3F, 1F, 1F), PartPose.offsetAndRotation(-2F, 21F, 4.5F, 0F, 0F, -0.75F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static float walk(LegacyAnimState s) {
        return s.walkAnimationPos;
    }

    private static float speed(LegacyAnimState s) {
        return Math.min(1.0F, s.walkAnimationSpeed * 2.0F);
    }

    public static class CinderBeetle<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;

        @Override
        public ModelPart root() {
            return this.root;
        }

        private final ModelPart head;
        private final ModelPart[] legs = new ModelPart[6];

        public CinderBeetle(ModelPart root) {
            this.root = root;
            this.head = root.getChild("body").getChild("head");
            for (int i = 0; i < 6; i++) legs[i] = root.getChild("leg" + i);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            LegacyAnimState s = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
            head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5F;
            for (int i = 0; i < 6; i++) {
                // tripod gait: legs 0,3,4 swing against 1,2,5
                float phase = (i == 0 || i == 3 || i == 4) ? 0.0F : Mth.PI;
                legs[i].xRot += Mth.cos(walk(s) * 1.6F + phase) * 0.7F * speed(s);
            }
        }
    }

    public static class PrismCrab<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;

        @Override
        public ModelPart root() {
            return this.root;
        }

        private final ModelPart clawL;
        private final ModelPart clawR;
        private final ModelPart[] legs = new ModelPart[6];

        public PrismCrab(ModelPart root) {
            this.root = root;
            ModelPart body = root.getChild("body");
            this.clawL = body.getChild("claw_l");
            this.clawR = body.getChild("claw_r");
            for (int i = 0; i < 6; i++) legs[i] = root.getChild("leg" + i);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            LegacyAnimState s = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float snap = Mth.sin(s.ageInTicks * 0.15F);
            clawL.zRot += Math.max(0.0F, snap) * 0.25F;
            clawR.zRot += Math.max(0.0F, -snap) * 0.25F;
            for (int i = 0; i < 6; i++) {
                legs[i].xRot += Mth.cos(walk(s) * 2.2F + i * 1.3F) * 0.35F * speed(s);
            }
        }
    }

    public static class CaveOlm<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;

        @Override
        public ModelPart root() {
            return this.root;
        }

        private final ModelPart head;
        private final ModelPart tail;
        private final ModelPart[] legs = new ModelPart[4];

        public CaveOlm(ModelPart root) {
            this.root = root;
            ModelPart body = root.getChild("body");
            this.head = body.getChild("head");
            this.tail = body.getChild("tail");
            for (int i = 0; i < 4; i++) legs[i] = body.getChild("leg" + i);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            LegacyAnimState s = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float swim = s.ageInTicks * (0.15F + speed(s) * 0.3F);
            tail.yRot += Mth.sin(swim) * (0.25F + speed(s) * 0.35F);
            head.yRot += -Mth.sin(swim) * 0.12F;
            for (int i = 0; i < 4; i++) legs[i].xRot += Mth.sin(swim + i) * 0.4F;
        }
    }

    public static class LumenMoth<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;

        @Override
        public ModelPart root() {
            return this.root;
        }

        private final ModelPart body;
        private final ModelPart wingL;
        private final ModelPart wingR;

        public LumenMoth(ModelPart root) {
            this.root = root;
            this.body = root.getChild("body");
            this.wingL = body.getChild("wing_l");
            this.wingR = body.getChild("wing_r");
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            LegacyAnimState s = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float flap = Mth.cos(s.ageInTicks * 1.7F) * 0.9F;
            wingL.zRot += flap;
            wingR.zRot -= flap;
            body.y += Mth.sin(s.ageInTicks * 0.2F) * 0.8F;
        }
    }

    public static class Gloomcrawler<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;

        @Override
        public ModelPart root() {
            return this.root;
        }

        private final ModelPart head;
        private final ModelPart[] segs = new ModelPart[5];
        private final ModelPart[] legs = new ModelPart[8];

        public Gloomcrawler(ModelPart root) {
            this.root = root;
            this.head = root.getChild("head");
            for (int i = 0; i < 4; i++) segs[i] = root.getChild("seg" + i);
            segs[4] = root.getChild("tail");
            for (int i = 0; i < 4; i++) {
                legs[i * 2] = root.getChild("leg" + i + "l");
                legs[i * 2 + 1] = root.getChild("leg" + i + "r");
            }
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            LegacyAnimState s = new LegacyAnimState(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float t = s.walkAnimationPos * 1.4F + s.ageInTicks * 0.05F;
            float amp = 0.3F + speed(s) * 0.7F;
            // the body ripples side to side, front to back
            head.x += Mth.sin(t) * 0.6F * amp;
            head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3F;
            for (int i = 0; i < 5; i++) segs[i].x += Mth.sin(t - (i + 1) * 0.8F) * 0.6F * amp;
            for (int i = 0; i < 8; i++) {
                int seg = i / 2;
                legs[i].x += Mth.sin(t - (seg + 1) * 0.8F) * 0.6F * amp;
                legs[i].xRot += Mth.cos(s.walkAnimationPos * 2.5F + seg * 1.2F + (i % 2) * Mth.PI) * 0.6F * speed(s);
            }
        }
    }
}
