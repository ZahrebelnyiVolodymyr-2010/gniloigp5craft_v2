package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.entity.SuperSusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SuperSusModel extends EntityModel<SuperSusEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(GniloyGp5cKraft.MODID, "super_sus"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public SuperSusModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        PartDefinition head = part.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        head.addOrReplaceChild("monobrow",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.5F, -5.6F, -4.4F, 7.0F, 1.2F, 0.6F),
                PartPose.ZERO);

        PartDefinition body = part.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-5.5F, 0.0F, -4.0F, 11.0F, 10.0F, 8.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        body.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(38, 16)
                        .addBox(-5.0F, 2.5F, -5.2F, 10.0F, 6.5F, 1.5F, new CubeDeformation(0.1F)),
                PartPose.ZERO);

        part.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 34)
                        .addBox(-3.5F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(-6.0F, 6.0F, 0.0F));

        part.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(16, 34)
                        .addBox(-0.5F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(6.0F, 6.0F, 0.0F));

        part.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(32, 34)
                        .addBox(-2.2F, 0.0F, -2.2F, 4.4F, 9.0F, 4.4F),
                PartPose.offset(-2.6F, 15.0F, 0.0F));

        part.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(32, 34)
                        .addBox(-2.2F, 0.0F, -2.2F, 4.4F, 9.0F, 4.4F),
                PartPose.offset(2.6F, 15.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SuperSusEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.0F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.0F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        ps.pushPose();
        ps.translate(0.0F, 0.33F, 0.0F);
        ps.scale(1.06F, 0.78F, 1.06F);
        this.root.render(ps, vc, light, overlay, r, g, b, a);
        ps.popPose();
    }
}
