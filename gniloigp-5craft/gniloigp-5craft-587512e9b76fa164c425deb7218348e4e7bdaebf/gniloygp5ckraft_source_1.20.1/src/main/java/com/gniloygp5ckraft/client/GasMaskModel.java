package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class GasMaskModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(GniloyGp5cKraft.MODID, "gas_mask"), "main");

    private final ModelPart maskRoot;
    private final ModelPart ozkHood;
    private final ModelPart gp5Goggles;
    private final ModelPart gp5Snout;
    private final ModelPart gp5Filter;
    private final ModelPart gp4uHose;
    private final ModelPart gp4uFilter;
    private final ModelPart pbfCheeks;
    private final ModelPart pbfValves;
    private final ModelPart shmsGlasses;
    private final ModelPart shmsSnout;
    private final ModelPart shmsFilter;
    private final ModelPart pmgGlasses;
    private final ModelPart pmgSnout;
    private final ModelPart pmgFilter;
    private final ModelPart kremniyVisor;
    private final ModelPart kremniySnout;
    private final ModelPart kremniyCheek;
    private final ModelPart sangurParts;

    public GasMaskModel(ModelPart root) {
        super(root);
        this.maskRoot = root.getChild("head").getChild("gas_mask_root");
        this.ozkHood = this.maskRoot.getChild("ozk_hood");
        this.gp5Goggles = this.maskRoot.getChild("gp5_goggles");
        this.gp5Snout = this.maskRoot.getChild("gp5_snout");
        this.gp5Filter = this.maskRoot.getChild("gp5_filter");
        this.gp4uHose = this.maskRoot.getChild("gp4u_hose");
        this.gp4uFilter = this.maskRoot.getChild("gp4u_filter");
        this.pbfCheeks = this.maskRoot.getChild("pbf_cheeks");
        this.pbfValves = this.maskRoot.getChild("pbf_valves");
        this.shmsGlasses = this.maskRoot.getChild("shms_glasses");
        this.shmsSnout = this.maskRoot.getChild("shms_snout");
        this.shmsFilter = this.maskRoot.getChild("shms_filter");
        this.pmgGlasses = this.maskRoot.getChild("pmg_glasses");
        this.pmgSnout = this.maskRoot.getChild("pmg_snout");
        this.pmgFilter = this.maskRoot.getChild("pmg_filter");
        this.kremniyVisor = this.maskRoot.getChild("kremniy_visor");
        this.kremniySnout = this.maskRoot.getChild("kremniy_snout");
        this.kremniyCheek = this.maskRoot.getChild("kremniy_cheek");
        this.sangurParts = this.maskRoot.getChild("sangur_parts");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");

        PartDefinition mr = head.addOrReplaceChild("gas_mask_root",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -8.35F, -4.35F, 8.7F, 8.7F, 8.7F),
                PartPose.ZERO);

        mr.addOrReplaceChild("ozk_hood",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-4.8F, -8.9F, -4.5F, 9.6F, 2.3F, 9.3F)
                        .texOffs(26, 0).addBox(-4.8F, -6.6F, -1.0F, 9.6F, 9.2F, 5.8F)
                        .texOffs(26, 0).addBox(-4.8F, -6.6F, -4.5F, 1.4F, 9.2F, 3.5F)
                        .texOffs(26, 0).addBox(3.4F, -6.6F, -4.5F, 1.4F, 9.2F, 3.5F),
                PartPose.ZERO);

        mr.addOrReplaceChild("gp5_goggles",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-3.75F, -5.65F, -5.35F, 3.1F, 3.1F, 1.3F)
                        .texOffs(12, 18).addBox(0.65F, -5.65F, -5.35F, 3.1F, 3.1F, 1.3F)
                        .texOffs(40, 10).addBox(-3.2F, -5.1F, -5.55F, 2.0F, 2.0F, 0.4F)
                        .texOffs(40, 10).addBox(1.2F, -5.1F, -5.55F, 2.0F, 2.0F, 0.4F),
                PartPose.ZERO);

        mr.addOrReplaceChild("gp5_snout",
                CubeListBuilder.create()
                        .texOffs(28, 18).addBox(-1.5F, -2.6F, -6.4F, 3.0F, 2.7F, 2.3F)
                        .texOffs(12, 18).addBox(-1.1F, -0.3F, -5.8F, 2.2F, 1.3F, 1.6F),
                PartPose.ZERO);

        mr.addOrReplaceChild("gp5_filter",
                CubeListBuilder.create().texOffs(20, 21).addBox(-2.2F, -2.8F, -9.1F, 4.4F, 4.4F, 2.9F),
                PartPose.ZERO);

        mr.addOrReplaceChild("gp4u_hose",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-1.3F, -2.5F, -5.8F, 2.6F, 2.4F, 1.7F)
                        .texOffs(0, 18).addBox(-1.05F, -0.4F, -6.1F, 2.1F, 3.2F, 2.0F)
                        .texOffs(0, 18).addBox(-1.05F, 2.6F, -5.5F, 2.1F, 2.8F, 2.0F),
                PartPose.ZERO);

        mr.addOrReplaceChild("gp4u_filter",
                CubeListBuilder.create().texOffs(20, 21).addBox(-2.4F, 4.8F, -6.5F, 4.8F, 3.4F, 3.6F),
                PartPose.ZERO);

        mr.addOrReplaceChild("pbf_cheeks",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.8F, -3.8F, -3.9F, 1.7F, 3.8F, 4.8F)
                        .texOffs(0, 0).addBox(4.1F, -3.8F, -3.9F, 1.7F, 3.8F, 4.8F),
                PartPose.ZERO);

        mr.addOrReplaceChild("pbf_valves",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-1.5F, -2.9F, -5.6F, 3.0F, 2.9F, 1.5F)
                        .texOffs(28, 18).addBox(-1.05F, -0.3F, -5.4F, 2.1F, 1.6F, 1.2F),
                PartPose.ZERO);

        mr.addOrReplaceChild("shms_glasses",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-3.65F, -5.5F, -5.5F, 2.9F, 2.9F, 1.4F)
                        .texOffs(12, 18).addBox(0.75F, -5.5F, -5.5F, 2.9F, 2.9F, 1.4F)
                        .texOffs(40, 10).addBox(-3.1F, -4.95F, -5.7F, 1.8F, 1.8F, 0.4F)
                        .texOffs(40, 10).addBox(1.3F, -4.95F, -5.7F, 1.8F, 1.8F, 0.4F),
                PartPose.ZERO);

        mr.addOrReplaceChild("shms_snout",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-1.7F, -2.7F, -6.8F, 3.4F, 3.1F, 2.7F)
                        .texOffs(28, 18).addBox(-1.2F, 0.2F, -6.2F, 2.4F, 1.6F, 2.0F),
                PartPose.ZERO);

        mr.addOrReplaceChild("shms_filter",
                CubeListBuilder.create().texOffs(20, 21).addBox(-2.2F, -2.8F, -9.4F, 4.4F, 4.4F, 2.8F),
                PartPose.ZERO);

        mr.addOrReplaceChild("pmg_glasses",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-3.85F, -5.75F, -5.4F, 3.2F, 3.2F, 1.3F)
                        .texOffs(12, 18).addBox(0.65F, -5.75F, -5.4F, 3.2F, 3.2F, 1.3F)
                        .texOffs(40, 10).addBox(-3.3F, -5.2F, -5.6F, 2.1F, 2.1F, 0.4F)
                        .texOffs(40, 10).addBox(1.2F, -5.2F, -5.6F, 2.1F, 2.1F, 0.4F),
                PartPose.ZERO);

        mr.addOrReplaceChild("pmg_snout",
                CubeListBuilder.create().texOffs(12, 18).addBox(-1.35F, -2.4F, -6.0F, 2.7F, 2.5F, 1.9F),
                PartPose.ZERO);

        mr.addOrReplaceChild("pmg_filter",
                CubeListBuilder.create().texOffs(48, 18).addBox(2.0F, -3.2F, -7.1F, 3.7F, 3.7F, 2.8F),
                PartPose.ZERO);

        mr.addOrReplaceChild("kremniy_visor",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-3.95F, -5.65F, -5.35F, 7.9F, 3.1F, 1.3F)
                        .texOffs(40, 10).addBox(-3.4F, -5.1F, -5.55F, 6.8F, 2.0F, 0.4F),
                PartPose.ZERO);

        mr.addOrReplaceChild("kremniy_snout",
                CubeListBuilder.create().texOffs(28, 18).addBox(-1.45F, -2.4F, -6.1F, 2.9F, 2.5F, 2.0F),
                PartPose.ZERO);

        mr.addOrReplaceChild("kremniy_cheek",
                CubeListBuilder.create().texOffs(48, 18).addBox(-6.0F, -3.8F, -3.9F, 1.9F, 3.8F, 4.8F),
                PartPose.ZERO);

        mr.addOrReplaceChild("sangur_parts",
                CubeListBuilder.create()
                        .texOffs(12, 18).addBox(-1.8F, -3.4F, -6.1F, 3.6F, 3.2F, 1.9F)
                        .texOffs(48, 18).addBox(-1.4F, -0.3F, -5.9F, 2.8F, 1.2F, 2.2F)
                        .texOffs(0, 18).addBox(-1.25F, 0.8F, -5.7F, 2.5F, 1.5F, 2.0F)
                        .texOffs(0, 18).addBox(-3.4F, -1.8F, -5.4F, 1.7F, 0.6F, 0.6F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }
    public void setupMaskState(int maskType, boolean hasOzk, int filterColor, int filterCount) {
        this.ozkHood.visible = hasOzk;

        this.gp5Goggles.visible = false;
        this.gp5Snout.visible = false;
        this.gp5Filter.visible = false;
        this.gp4uHose.visible = false;
        this.gp4uFilter.visible = false;
        this.pbfCheeks.visible = false;
        this.pbfValves.visible = false;
        this.shmsGlasses.visible = false;
        this.shmsSnout.visible = false;
        this.shmsFilter.visible = false;
        this.pmgGlasses.visible = false;
        this.pmgSnout.visible = false;
        this.pmgFilter.visible = false;
        this.kremniyVisor.visible = false;
        this.kremniySnout.visible = false;
        this.kremniyCheek.visible = false;
        this.sangurParts.visible = false;

        boolean hasFilter = filterColor != 0 || filterCount != 0;

        switch (maskType) {
            case 0, 2 -> {
                this.gp5Goggles.visible = true;
                this.pbfCheeks.visible = true;
                this.pbfValves.visible = true;
            }
            case 1 -> {
                this.gp5Goggles.visible = true;
                this.gp5Snout.visible = true;
                this.gp5Filter.visible = hasFilter;
            }
            case 3 -> {
                this.gp5Goggles.visible = true;
                this.gp4uHose.visible = true;
                this.gp4uFilter.visible = hasFilter;
            }
            case 4 -> {
                this.shmsGlasses.visible = true;
                this.shmsSnout.visible = true;
                this.shmsFilter.visible = hasFilter;
            }
            case 5 -> {
                this.pmgGlasses.visible = true;
                this.pmgSnout.visible = true;
                this.pmgFilter.visible = hasFilter;
            }
            case 6 -> {
                this.kremniyVisor.visible = true;
                this.kremniySnout.visible = true;
                this.kremniyCheek.visible = true;
            }
            default -> {
                this.gp5Goggles.visible = true;
                this.pbfCheeks.visible = true;
                this.sangurParts.visible = true;
            }
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        this.maskRoot.copyFrom(this.head);
        this.maskRoot.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
