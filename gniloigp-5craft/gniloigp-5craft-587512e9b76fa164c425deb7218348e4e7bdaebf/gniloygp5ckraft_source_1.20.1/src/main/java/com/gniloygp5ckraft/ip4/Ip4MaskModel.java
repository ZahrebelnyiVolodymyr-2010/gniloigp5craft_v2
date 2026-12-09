package com.gniloygp5ckraft.ip4;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class Ip4MaskModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation("gniloygp5ckraft", "ip4_mask"), "main");

    private boolean hasOzkHood = false;

    public Ip4MaskModel(ModelPart root) {
        super(root);
        this.body.visible = false;
        this.rightArm.visible = false;
        this.leftArm.visible = false;
        this.rightLeg.visible = false;
        this.leftLeg.visible = false;
        this.hat.visible = false;
    }

    public void setOzkHood(boolean hasOzkHood) {
        this.hasOzkHood = hasOzkHood;
        updateHood();
    }

    private void updateHood() {
        head.getChild("ozk_top").visible = hasOzkHood;
        head.getChild("ozk_back").visible = hasOzkHood;
        head.getChild("ozk_left").visible = hasOzkHood;
        head.getChild("ozk_right").visible = hasOzkHood;
        head.getChild("ozk_cape").visible = hasOzkHood;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9, 9, 9), PartPose.ZERO);
        head.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 20).addBox(-4.5F, -8.0F, 1.5F, 9, 8, 4), PartPose.ZERO);
        head.addOrReplaceChild("face", CubeListBuilder.create().texOffs(28, 0).addBox(-3.6F, -6.2F, -6.2F, 7.2F, 6.2F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 44).addBox(-1.8F, -0.8F, -6.8F, 3.6F, 1.8F, 2.2F), PartPose.ZERO);

        head.addOrReplaceChild("rim_l", CubeListBuilder.create().texOffs(12, 36).addBox(-4.1F, -7.2F, -6.4F, 3.0F, 3.0F, 0.9F), PartPose.ZERO);
        head.addOrReplaceChild("rim_r", CubeListBuilder.create().texOffs(12, 36).addBox(1.1F, -7.2F, -6.4F, 3.0F, 3.0F, 0.9F), PartPose.ZERO);
        head.addOrReplaceChild("glass_l", CubeListBuilder.create().texOffs(40, 20).addBox(-3.6F, -6.7F, -6.6F, 2.0F, 2.0F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("glass_r", CubeListBuilder.create().texOffs(40, 20).addBox(1.6F, -6.7F, -6.6F, 2.0F, 2.0F, 0.4F), PartPose.ZERO);

        head.addOrReplaceChild("valve", CubeListBuilder.create().texOffs(12, 36).addBox(-1.5F, -0.4F, -7.2F, 3.0F, 2.2F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("hose_1", CubeListBuilder.create().texOffs(48, 36).addBox(-1.2F, 1.8F, -6.6F, 2.4F, 2.8F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("hose_rib1", CubeListBuilder.create().texOffs(12, 36).addBox(-1.45F, 2.8F, -6.85F, 2.9F, 0.6F, 2.9F), PartPose.ZERO);
        head.addOrReplaceChild("hose_2", CubeListBuilder.create().texOffs(48, 36).addBox(-1.2F, 4.6F, -5.9F, 2.4F, 2.8F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("hose_rib2", CubeListBuilder.create().texOffs(12, 36).addBox(-1.45F, 5.6F, -6.15F, 2.9F, 0.6F, 2.9F), PartPose.ZERO);
        head.addOrReplaceChild("hose_3", CubeListBuilder.create().texOffs(48, 36).addBox(-1.2F, 7.4F, -5.2F, 2.4F, 2.6F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("hose_end", CubeListBuilder.create().texOffs(12, 36).addBox(-1.35F, 10.0F, -5.1F, 2.7F, 1.4F, 2.7F), PartPose.ZERO);

        head.addOrReplaceChild("ozk_top", CubeListBuilder.create().texOffs(28, 42).addBox(-4.9F, -9.2F, -4.6F, 9.8F, 1.3F, 10.0F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_back", CubeListBuilder.create().texOffs(28, 42).addBox(-4.9F, -8.2F, 3.8F, 9.8F, 9.4F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_left", CubeListBuilder.create().texOffs(28, 42).addBox(-5.0F, -8.2F, -3.6F, 0.9F, 9.0F, 7.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_right", CubeListBuilder.create().texOffs(28, 42).addBox(4.1F, -8.2F, -3.6F, 0.9F, 9.0F, 7.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_cape", CubeListBuilder.create().texOffs(28, 42).addBox(-5.4F, 0.4F, -2.2F, 10.8F, 1.8F, 7.8F), PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        updateHood();
    }
}
