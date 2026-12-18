package com.gniloygp5ckraft.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class GasMaskModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation("gniloygp5ckraft", "gas_mask"), "main");
    public static final ModelLayerLocation LAYER_LOCATION = LAYER;

    private int maskType;
    private int installedFilters;
    private boolean hasOzkHood;
    private int filterStyle;

    public GasMaskModel(ModelPart root) {
        this(root, 1, 0, false, 1);
    }

    public GasMaskModel(ModelPart root, int maskType, int installedFilters, boolean hasOzkHood, int filterStyle) {
        super(root);
        this.maskType = maskType;
        this.installedFilters = installedFilters;
        this.hasOzkHood = hasOzkHood;
        this.filterStyle = filterStyle;
        this.body.visible = false;
        this.rightArm.visible = false;
        this.leftArm.visible = false;
        this.rightLeg.visible = false;
        this.leftLeg.visible = false;
        this.hat.visible = false;
        updatePartVisibility();
    }

    public void setupMaskState(int maskType, boolean hasOzkHood, int filterColor, int filterCount) {
        this.maskType = maskType;
        this.hasOzkHood = hasOzkHood;
        this.filterStyle = (filterColor >= 2 && filterColor <= 5) ? filterColor : 1;
        this.installedFilters = filterCount;
        updatePartVisibility();
    }

    private void updatePartVisibility() {
        boolean isPbf1 = (maskType == 0);
        boolean isGp5 = (maskType == 1);
        boolean isPbf2 = (maskType == 2);
        boolean isGp4u = (maskType == 3);
        boolean isShms = (maskType == 4);
        boolean isPmg = (maskType == 5);
        boolean isKremniy = (maskType == 6);
        boolean isSangur = (maskType == 7);
        boolean isPpm88 = (maskType == 8);
        boolean isPbf2OrSangur = isPbf2 || isSangur;

        boolean has1Filter = (installedFilters >= 1);
        boolean has2Filters = (installedFilters >= 2);
        boolean isPpmGreen = has1Filter && filterStyle == 3;
        boolean isPpmYellow = has1Filter && filterStyle == 4;
        boolean isPpmWhite = has1Filter && filterStyle == 5;
        boolean isAnyPpm = isPpmGreen || isPpmYellow || isPpmWhite;

        head.getChild("helmet_dome").visible = !isGp4u && !isPmg && !isKremniy && !isPpm88;
        head.getChild("hood_back").visible = !isGp4u && !isPmg && !isKremniy && !isPpm88;
        head.getChild("facepiece").visible = !isGp4u && !isShms && !isPmg && !isKremniy && !isPpm88;
        head.getChild("lens_rim_-1").visible = !isShms && !isPmg && !isKremniy && !isPpm88;
        head.getChild("lens_rim_1").visible = !isShms && !isPmg && !isKremniy && !isPpm88;
        head.getChild("lens_glass_-1").visible = !isShms && !isPmg && !isKremniy && !isPpm88;
        head.getChild("lens_glass_1").visible = !isShms && !isPmg && !isKremniy && !isPpm88;

        head.getChild("ozk_hood_top").visible = hasOzkHood;
        head.getChild("ozk_hood_back").visible = hasOzkHood;
        head.getChild("ozk_hood_left").visible = hasOzkHood;
        head.getChild("ozk_hood_right").visible = hasOzkHood;
        head.getChild("ozk_hood_cape").visible = hasOzkHood;

        head.getChild("pmg_top_hood").visible = isPmg;
        head.getChild("pmg_forehead").visible = isPmg;
        head.getChild("pmg_back_strip").visible = isPmg;
        head.getChild("pmg_neck_strap").visible = isPmg;
        head.getChild("pmg_neck_buckle").visible = isPmg;
        head.getChild("pmg_face").visible = isPmg;
        head.getChild("pmg_eye_rim_l").visible = isPmg;
        head.getChild("pmg_eye_rim_r").visible = isPmg;
        head.getChild("pmg_eye_glass_l").visible = isPmg;
        head.getChild("pmg_eye_glass_r").visible = isPmg;
        head.getChild("pmg_talker_ring").visible = isPmg;
        head.getChild("pmg_talker_mesh").visible = isPmg;
        head.getChild("pmg_bottom_valve").visible = isPmg;
        head.getChild("pmg_side_socket").visible = isPmg;
        head.getChild("pmg_filter_green").visible = isPmg && has1Filter && filterStyle == 1;
        head.getChild("pmg_filter_turq").visible = isPmg && has1Filter && filterStyle == 2;
        head.getChild("pmg_filter_sock").visible = false;
        head.getChild("pmg_ppm_body").visible = isPmg && isAnyPpm;
        head.getChild("pmg_ppm_green").visible = isPmg && isPpmGreen;
        head.getChild("pmg_ppm_yellow").visible = isPmg && isPpmYellow;
        head.getChild("pmg_ppm_white").visible = isPmg && isPpmWhite;

        head.getChild("pbf_filter").visible = isPbf1;
        head.getChild("side_valve_left").visible = isPbf1;
        head.getChild("side_valve_right").visible = isPbf1;
        head.getChild("pbf1_black_filter_l").visible = isPbf1 && has1Filter;
        head.getChild("pbf1_black_filter_r").visible = isPbf1 && has2Filters;

        head.getChild("gp5_neck").visible = isGp5;
        head.getChild("gp5_filter").visible = isGp5 && has1Filter && !isAnyPpm;
        head.getChild("gp5_filter_rim").visible = isGp5 && has1Filter && !isAnyPpm;
        head.getChild("gp5_ppm_body").visible = isGp5 && isAnyPpm;
        head.getChild("gp5_ppm_green").visible = isGp5 && isPpmGreen;
        head.getChild("gp5_ppm_yellow").visible = isGp5 && isPpmYellow;
        head.getChild("gp5_ppm_white").visible = isGp5 && isPpmWhite;

        head.getChild("pbf2_cheek_left").visible = isPbf2OrSangur;
        head.getChild("pbf2_cheek_right").visible = isPbf2OrSangur;
        head.getChild("pbf2_cheek_outer_l").visible = isPbf2OrSangur && has1Filter;
        head.getChild("pbf2_cheek_outer_r").visible = isPbf2OrSangur && has2Filters;
        head.getChild("pbf2_cap_left").visible = isPbf2OrSangur && has1Filter;
        head.getChild("pbf2_cap_right").visible = isPbf2OrSangur && has2Filters;
        head.getChild("pbf2_brow_bridge").visible = isPbf2OrSangur;
        head.getChild("pbf2_goggle_rim_l").visible = isPbf2OrSangur;
        head.getChild("pbf2_goggle_rim_r").visible = isPbf2OrSangur;
        head.getChild("pbf2_chin").visible = isPbf2OrSangur;
        head.getChild("pbf2_snout_base").visible = isPbf2OrSangur;
        head.getChild("pbf2_front_valve_main").visible = isPbf2;
        head.getChild("pbf2_front_valve_cap").visible = isPbf2;

        head.getChild("sangur_talker_ring").visible = isSangur;
        head.getChild("sangur_talker_mesh").visible = isSangur;
        head.getChild("sangur_wire").visible = isSangur;
        head.getChild("sangur_red_collar").visible = isSangur;
        head.getChild("sangur_bottom_cap").visible = isSangur;

        head.getChild("ppm88_face_frame").visible = isPpm88;
        head.getChild("ppm88_forehead").visible = isPpm88;
        head.getChild("ppm88_visor_glass").visible = isPpm88;
        head.getChild("ppm88_inner_mask").visible = isPpm88;
        head.getChild("ppm88_front_valve").visible = isPpm88;
        head.getChild("ppm88_side_valve").visible = isPpm88;
        head.getChild("ppm88_side_clamp").visible = isPpm88;
        head.getChild("ppm88_strap_left").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_strap_right").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_strap_top_l").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_strap_top_r").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_strap_back").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_strap_crown").visible = isPpm88 && !hasOzkHood;
        head.getChild("ppm88_filter").visible = isPpm88 && has1Filter;
        head.getChild("ppm88_filter_stripe").visible = isPpm88 && has1Filter && !isAnyPpm;
        head.getChild("ppm88_ppm_green").visible = isPpm88 && isPpmGreen;
        head.getChild("ppm88_ppm_yellow").visible = isPpm88 && isPpmYellow;
        head.getChild("ppm88_ppm_white").visible = isPpm88 && isPpmWhite;
        head.getChild("gp4u_face_mask").visible = isGp4u;
        head.getChild("gp4u_forehead").visible = isGp4u;
        head.getChild("gp4u_goggle_rim_l").visible = isGp4u;
        head.getChild("gp4u_goggle_rim_r").visible = isGp4u;
        head.getChild("gp4u_valve_box").visible = isGp4u;
        head.getChild("gp4u_valve_cap").visible = isGp4u;
        head.getChild("gp4u_strap_left").visible = isGp4u;
        head.getChild("gp4u_strap_right").visible = isGp4u;
        head.getChild("gp4u_strap_top_l").visible = isGp4u;
        head.getChild("gp4u_strap_top_r").visible = isGp4u;
        head.getChild("gp4u_strap_back_upper").visible = isGp4u;
        head.getChild("gp4u_strap_back_lower").visible = isGp4u;
        head.getChild("gp4u_strap_crown").visible = isGp4u;
        head.getChild("gp4u_hose_top").visible = isGp4u;
        head.getChild("gp4u_hose_rib1").visible = isGp4u;
        head.getChild("gp4u_hose_mid1").visible = isGp4u;
        head.getChild("gp4u_hose_rib2").visible = isGp4u;
        head.getChild("gp4u_hose_mid2").visible = isGp4u;
        head.getChild("gp4u_hose_rib3").visible = isGp4u;
        head.getChild("gp4u_hose_end").visible = isGp4u;
        head.getChild("gp4u_attached_filter").visible = isGp4u && has1Filter && !isAnyPpm;
        head.getChild("gp4u_attached_filter_rim").visible = isGp4u && has1Filter && !isAnyPpm;
        head.getChild("gp4u_ppm_body").visible = isGp4u && isAnyPpm;
        head.getChild("gp4u_ppm_green").visible = isGp4u && isPpmGreen;
        head.getChild("gp4u_ppm_yellow").visible = isGp4u && isPpmYellow;
        head.getChild("gp4u_ppm_white").visible = isGp4u && isPpmWhite;

        head.getChild("shms_crown_top").visible = isShms;
        head.getChild("shms_ear_l").visible = isShms;
        head.getChild("shms_ear_r").visible = isShms;
        head.getChild("shms_snout_upper").visible = isShms;
        head.getChild("shms_snout_lower").visible = isShms;
        head.getChild("shms_ridge_l").visible = isShms;
        head.getChild("shms_ridge_r").visible = isShms;
        head.getChild("shms_cheek_channel_l").visible = isShms;
        head.getChild("shms_cheek_channel_r").visible = isShms;
        head.getChild("shms_eye_l").visible = isShms;
        head.getChild("shms_eye_r").visible = isShms;
        head.getChild("shms_talker_ring").visible = isShms;
        head.getChild("shms_talker_cap").visible = isShms;
        head.getChild("shms_valve_collar").visible = isShms;
        head.getChild("shms_valve_neck").visible = isShms;
        head.getChild("shms_valve_thread").visible = isShms;
        head.getChild("shms_attached_filter").visible = isShms && has1Filter && !isAnyPpm;
        head.getChild("shms_attached_filter_rim").visible = isShms && has1Filter && !isAnyPpm;
        head.getChild("shms_ppm_body").visible = isShms && isAnyPpm;
        head.getChild("shms_ppm_green").visible = isShms && isPpmGreen;
        head.getChild("shms_ppm_yellow").visible = isShms && isPpmYellow;
        head.getChild("shms_ppm_white").visible = isShms && isPpmWhite;

        head.getChild("kremniy_face_mask").visible = isKremniy;
        head.getChild("kremniy_forehead").visible = isKremniy;
        head.getChild("kremniy_eye_rim_l").visible = isKremniy;
        head.getChild("kremniy_eye_rim_r").visible = isKremniy;
        head.getChild("kremniy_eye_glass_top_l").visible = isKremniy;
        head.getChild("kremniy_eye_glass_bot_l").visible = isKremniy;
        head.getChild("kremniy_eye_glass_top_r").visible = isKremniy;
        head.getChild("kremniy_eye_glass_bot_r").visible = isKremniy;
        head.getChild("kremniy_talker").visible = isKremniy;
        head.getChild("kremniy_valve_body").visible = isKremniy;
        head.getChild("kremniy_valve_green").visible = isKremniy;
        head.getChild("kremniy_drink_tube").visible = isKremniy;
        head.getChild("kremniy_cheek_socket").visible = isKremniy;
        head.getChild("kremniy_strap_left").visible = isKremniy && !hasOzkHood;
        head.getChild("kremniy_strap_right").visible = isKremniy && !hasOzkHood;
        head.getChild("kremniy_strap_back").visible = isKremniy && !hasOzkHood;
        head.getChild("kremniy_strap_crown").visible = isKremniy && !hasOzkHood;
        for (int i = 0; i < 8; i++) {
            head.getChild("kremniy_filter_" + i).visible = isKremniy && (installedFilters > i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer();
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("helmet_dome", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9, 9, 9), PartPose.ZERO);
        head.addOrReplaceChild("hood_back", CubeListBuilder.create().texOffs(0, 20).addBox(-4.5F, -8.0F, 1.5F, 9, 8, 4), PartPose.ZERO);
        head.addOrReplaceChild("facepiece", CubeListBuilder.create().texOffs(28, 0).addBox(-3.5F, -6.0F, -6.2F, 7, 6, 2.4F), PartPose.ZERO);

        head.addOrReplaceChild("ozk_hood_top", CubeListBuilder.create().texOffs(28, 42).addBox(-4.9F, -9.2F, -4.6F, 9.8F, 1.3F, 10.0F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_hood_back", CubeListBuilder.create().texOffs(28, 42).addBox(-4.9F, -8.2F, 3.8F, 9.8F, 9.4F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_hood_left", CubeListBuilder.create().texOffs(28, 42).addBox(-5.0F, -8.2F, -3.6F, 0.9F, 9.0F, 7.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_hood_right", CubeListBuilder.create().texOffs(28, 42).addBox(4.1F, -8.2F, -3.6F, 0.9F, 9.0F, 7.6F), PartPose.ZERO);
        head.addOrReplaceChild("ozk_hood_cape", CubeListBuilder.create().texOffs(28, 42).addBox(-5.4F, 0.4F, -2.2F, 10.8F, 1.8F, 7.8F), PartPose.ZERO);

        for (int side : new int[]{-1, 1}) {
            head.addOrReplaceChild("lens_rim_" + side, CubeListBuilder.create().texOffs(28, 20).addBox(side < 0 ? -4.0F : 1.2F, -7.1F, -5.9F, 2.8F, 2.8F, 1.2F), PartPose.ZERO);
            head.addOrReplaceChild("lens_glass_" + side, CubeListBuilder.create().texOffs(40, 20).addBox(side < 0 ? -3.6F : 1.6F, -6.7F, -6.35F, 2.0F, 2.0F, 0.5F), PartPose.ZERO);
        }
        head.addOrReplaceChild("pmg_top_hood", CubeListBuilder.create().texOffs(0, 0).addBox(-4.4F, -8.6F, -4.4F, 8.8F, 3.2F, 8.8F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_forehead", CubeListBuilder.create().texOffs(0, 20).addBox(-4.3F, -5.4F, -4.6F, 8.6F, 5.2F, 3.2F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_back_strip", CubeListBuilder.create().texOffs(0, 20).addBox(-2.0F, -5.4F, 2.8F, 4.0F, 5.2F, 1.7F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_neck_strap", CubeListBuilder.create().texOffs(40, 20).addBox(-4.5F, -1.2F, -2.2F, 9.0F, 1.0F, 6.8F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_neck_buckle", CubeListBuilder.create().texOffs(12, 36).addBox(4.1F, -1.5F, 1.2F, 0.7F, 1.6F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_face", CubeListBuilder.create().texOffs(28, 0).addBox(-3.8F, -6.6F, -6.4F, 7.6F, 6.6F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_eye_rim_l", CubeListBuilder.create().texOffs(0, 20).addBox(-3.8F, -6.9F, -6.8F, 3.1F, 3.1F, 0.8F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_eye_rim_r", CubeListBuilder.create().texOffs(0, 20).addBox(0.7F, -6.9F, -6.8F, 3.1F, 3.1F, 0.8F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_eye_glass_l", CubeListBuilder.create().texOffs(40, 20).addBox(-3.3F, -6.4F, -7.0F, 2.1F, 2.1F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_eye_glass_r", CubeListBuilder.create().texOffs(40, 20).addBox(1.2F, -6.4F, -7.0F, 2.1F, 2.1F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_talker_ring", CubeListBuilder.create().texOffs(12, 36).addBox(-1.7F, -3.5F, -7.6F, 3.4F, 3.4F, 1.3F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_talker_mesh", CubeListBuilder.create().texOffs(40, 20).addBox(-1.3F, -3.1F, -7.9F, 2.6F, 2.6F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_bottom_valve", CubeListBuilder.create().texOffs(0, 20).addBox(-1.3F, 0.0F, -6.5F, 2.6F, 1.8F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_side_socket", CubeListBuilder.create().texOffs(12, 36).addBox(3.7F, -3.6F, -5.6F, 1.4F, 2.8F, 2.8F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_filter_green", CubeListBuilder.create().texOffs(28, 42).addBox(5.1F, -4.4F, -6.6F, 3.8F, 4.4F, 4.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_filter_turq", CubeListBuilder.create().texOffs(48, 36).addBox(5.1F, -4.4F, -6.6F, 3.8F, 4.4F, 4.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_filter_sock", CubeListBuilder.create().texOffs(0, 0).addBox(5.0F, -4.5F, -6.7F, 4.0F, 4.6F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_ppm_body", CubeListBuilder.create().texOffs(0, 36).addBox(5.1F, -4.4F, -6.6F, 3.8F, 4.4F, 4.4F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_ppm_green", CubeListBuilder.create().texOffs(0, 55).addBox(5.0F, -2.7F, -6.7F, 4.0F, 1.0F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_ppm_yellow", CubeListBuilder.create().texOffs(21, 55).addBox(5.0F, -2.7F, -6.7F, 4.0F, 1.0F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("pmg_ppm_white", CubeListBuilder.create().texOffs(42, 55).addBox(5.0F, -2.7F, -6.7F, 4.0F, 1.0F, 4.6F), PartPose.ZERO);

        head.addOrReplaceChild("side_valve_left", CubeListBuilder.create().texOffs(0, 36).addBox(-5.0F, -2.8F, -3.2F, 1.2F, 2.2F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("side_valve_right", CubeListBuilder.create().texOffs(0, 36).addBox(3.8F, -2.8F, -3.2F, 1.2F, 2.2F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("pbf_filter", CubeListBuilder.create().texOffs(12, 36).addBox(-1.8F, -3.3F, -8.0F, 3.6F, 3.6F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("pbf1_black_filter_l", CubeListBuilder.create().texOffs(0, 36).addBox(-6.2F, -3.8F, -4.4F, 1.6F, 3.4F, 3.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf1_black_filter_r", CubeListBuilder.create().texOffs(0, 36).addBox(4.6F, -3.8F, -4.4F, 1.6F, 3.4F, 3.6F), PartPose.ZERO);

        head.addOrReplaceChild("gp5_neck", CubeListBuilder.create().texOffs(0, 44).addBox(-1.6F, -1.0F, -7.0F, 3.2F, 2.0F, 2.0F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_filter", CubeListBuilder.create().texOffs(20, 42).addBox(-2.7F, 0.2F, -8.0F, 5.4F, 4.2F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_filter_rim", CubeListBuilder.create().texOffs(40, 42).addBox(-2.9F, 0.0F, -8.3F, 5.8F, 0.7F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_ppm_body", CubeListBuilder.create().texOffs(0, 36).addBox(-2.7F, 0.2F, -8.0F, 5.4F, 4.2F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_ppm_green", CubeListBuilder.create().texOffs(0, 55).addBox(-2.85F, 1.8F, -8.15F, 5.7F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_ppm_yellow", CubeListBuilder.create().texOffs(21, 55).addBox(-2.85F, 1.8F, -8.15F, 5.7F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp5_ppm_white", CubeListBuilder.create().texOffs(42, 55).addBox(-2.85F, 1.8F, -8.15F, 5.7F, 1.0F, 4.5F), PartPose.ZERO);

        head.addOrReplaceChild("pbf2_cheek_left", CubeListBuilder.create().texOffs(0, 20).addBox(-5.8F, -4.3F, -5.2F, 2.4F, 4.2F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_cheek_right", CubeListBuilder.create().texOffs(0, 20).addBox(3.4F, -4.3F, -5.2F, 2.4F, 4.2F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_cheek_outer_l", CubeListBuilder.create().texOffs(0, 36).addBox(-6.6F, -3.9F, -4.8F, 1.0F, 3.4F, 3.8F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_cheek_outer_r", CubeListBuilder.create().texOffs(0, 36).addBox(5.6F, -3.9F, -4.8F, 1.0F, 3.4F, 3.8F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_cap_left", CubeListBuilder.create().texOffs(12, 36).addBox(-6.9F, -2.9F, -3.8F, 0.4F, 1.6F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_cap_right", CubeListBuilder.create().texOffs(12, 36).addBox(6.5F, -2.9F, -3.8F, 0.4F, 1.6F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_brow_bridge", CubeListBuilder.create().texOffs(0, 20).addBox(-1.3F, -6.5F, -6.5F, 2.6F, 1.4F, 0.8F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_goggle_rim_l", CubeListBuilder.create().texOffs(28, 20).addBox(-4.2F, -7.3F, -6.3F, 3.1F, 3.1F, 0.8F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_goggle_rim_r", CubeListBuilder.create().texOffs(28, 20).addBox(1.1F, -7.3F, -6.3F, 3.1F, 3.1F, 0.8F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_chin", CubeListBuilder.create().texOffs(0, 20).addBox(-2.8F, -0.4F, -6.2F, 5.6F, 1.2F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_snout_base", CubeListBuilder.create().texOffs(28, 0).addBox(-2.2F, -4.3F, -7.4F, 4.4F, 4.6F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_front_valve_main", CubeListBuilder.create().texOffs(12, 36).addBox(-1.8F, -3.9F, -8.3F, 3.6F, 4.3F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("pbf2_front_valve_cap", CubeListBuilder.create().texOffs(12, 36).addBox(-1.4F, -3.5F, -8.7F, 2.8F, 3.5F, 0.6F), PartPose.ZERO);

        head.addOrReplaceChild("sangur_talker_ring", CubeListBuilder.create().texOffs(12, 36).addBox(-1.9F, -4.1F, -8.5F, 3.8F, 3.8F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("sangur_talker_mesh", CubeListBuilder.create().texOffs(40, 20).addBox(-1.5F, -3.7F, -8.8F, 3.0F, 3.0F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("sangur_wire", CubeListBuilder.create().texOffs(0, 36).addBox(-3.6F, -2.5F, -7.8F, 1.8F, 0.6F, 0.6F), PartPose.ZERO);
        head.addOrReplaceChild("sangur_red_collar", CubeListBuilder.create().texOffs(48, 36).addBox(-1.5F, -0.3F, -7.9F, 3.0F, 1.3F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("sangur_bottom_cap", CubeListBuilder.create().texOffs(0, 36).addBox(-1.3F, 1.0F, -7.7F, 2.6F, 1.4F, 2.0F), PartPose.ZERO);

        head.addOrReplaceChild("ppm88_face_frame", CubeListBuilder.create().texOffs(0, 0).addBox(-4.3F, -7.8F, -5.3F, 8.6F, 7.9F, 2.3F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_forehead", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -8.35F, -4.9F, 7.0F, 0.7F, 1.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_visor_glass", CubeListBuilder.create().texOffs(40, 20).addBox(-3.7F, -7.2F, -5.65F, 7.4F, 4.4F, 0.5F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_inner_mask", CubeListBuilder.create().texOffs(0, 36).addBox(-2.2F, -4.5F, -5.45F, 4.4F, 2.6F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_front_valve", CubeListBuilder.create().texOffs(12, 36).addBox(-1.4F, -2.5F, -6.3F, 2.8F, 2.4F, 1.2F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_side_valve", CubeListBuilder.create().texOffs(0, 36).addBox(-5.3F, -3.5F, -5.0F, 1.2F, 2.4F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_side_clamp", CubeListBuilder.create().texOffs(12, 36).addBox(-4.4F, -3.7F, -5.2F, 0.4F, 2.8F, 2.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_left", CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -4.6F, -3.5F, 0.35F, 0.8F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_right", CubeListBuilder.create().texOffs(0, 0).addBox(4.0F, -4.6F, -3.5F, 0.35F, 0.8F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_top_l", CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -7.0F, -3.5F, 0.35F, 0.7F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_top_r", CubeListBuilder.create().texOffs(0, 0).addBox(4.0F, -7.0F, -3.5F, 0.35F, 0.7F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -6.8F, 4.0F, 8.7F, 2.8F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_strap_crown", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -8.35F, -4.2F, 1.0F, 0.35F, 8.55F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_filter", CubeListBuilder.create().texOffs(0, 36).addBox(-2.2F, -2.5F, -8.8F, 4.4F, 4.2F, 2.7F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_filter_stripe", CubeListBuilder.create().texOffs(48, 36).addBox(-2.3F, -1.0F, -8.1F, 4.6F, 0.8F, 1.2F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_ppm_green", CubeListBuilder.create().texOffs(0, 55).addBox(-2.35F, -1.1F, -8.2F, 4.7F, 1.0F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_ppm_yellow", CubeListBuilder.create().texOffs(21, 55).addBox(-2.35F, -1.1F, -8.2F, 4.7F, 1.0F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("ppm88_ppm_white", CubeListBuilder.create().texOffs(42, 55).addBox(-2.35F, -1.1F, -8.2F, 4.7F, 1.0F, 1.4F), PartPose.ZERO);

        head.addOrReplaceChild("gp4u_face_mask", CubeListBuilder.create().texOffs(20, 42).addBox(-4.2F, -7.6F, -5.3F, 8.4F, 7.6F, 2.3F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_forehead", CubeListBuilder.create().texOffs(20, 42).addBox(-3.2F, -8.2F, -4.9F, 6.4F, 0.8F, 1.4F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_goggle_rim_l", CubeListBuilder.create().texOffs(0, 36).addBox(-4.2F, -7.3F, -6.2F, 3.1F, 3.1F, 1.1F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_goggle_rim_r", CubeListBuilder.create().texOffs(0, 36).addBox(1.1F, -7.3F, -6.2F, 3.1F, 3.1F, 1.1F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_valve_box", CubeListBuilder.create().texOffs(20, 42).addBox(-1.6F, -0.5F, -6.8F, 3.2F, 2.4F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_valve_cap", CubeListBuilder.create().texOffs(0, 36).addBox(-1.4F, 1.8F, -6.6F, 2.8F, 0.6F, 2.0F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_left", CubeListBuilder.create().texOffs(0, 36).addBox(-4.35F, -4.8F, -3.5F, 0.35F, 0.8F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_right", CubeListBuilder.create().texOffs(0, 36).addBox(4.0F, -4.8F, -3.5F, 0.35F, 0.8F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_top_l", CubeListBuilder.create().texOffs(0, 36).addBox(-4.35F, -7.2F, -3.5F, 0.35F, 0.7F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_top_r", CubeListBuilder.create().texOffs(0, 36).addBox(4.0F, -7.2F, -3.5F, 0.35F, 0.7F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_back_upper", CubeListBuilder.create().texOffs(0, 36).addBox(-4.35F, -7.2F, 4.0F, 8.7F, 0.8F, 0.35F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_back_lower", CubeListBuilder.create().texOffs(0, 36).addBox(-4.35F, -4.8F, 4.0F, 8.7F, 0.8F, 0.35F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_strap_crown", CubeListBuilder.create().texOffs(0, 36).addBox(-0.4F, -8.35F, -4.2F, 0.8F, 0.35F, 8.55F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_top", CubeListBuilder.create().texOffs(20, 42).addBox(-1.1F, 2.2F, -6.4F, 2.2F, 2.5F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_rib1", CubeListBuilder.create().texOffs(40, 42).addBox(-1.35F, 3.0F, -6.65F, 2.7F, 0.6F, 2.7F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_mid1", CubeListBuilder.create().texOffs(20, 42).addBox(-1.1F, 4.7F, -5.8F, 2.2F, 2.6F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_rib2", CubeListBuilder.create().texOffs(40, 42).addBox(-1.35F, 5.5F, -6.05F, 2.7F, 0.6F, 2.7F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_mid2", CubeListBuilder.create().texOffs(20, 42).addBox(-1.1F, 7.3F, -5.2F, 2.2F, 2.8F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_rib3", CubeListBuilder.create().texOffs(40, 42).addBox(-1.35F, 8.3F, -5.45F, 2.7F, 0.6F, 2.7F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_hose_end", CubeListBuilder.create().texOffs(0, 36).addBox(-1.25F, 10.1F, -5.1F, 2.5F, 1.5F, 2.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_attached_filter", CubeListBuilder.create().texOffs(20, 42).addBox(-2.6F, 11.6F, -6.0F, 5.2F, 4.0F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_attached_filter_rim", CubeListBuilder.create().texOffs(40, 42).addBox(-2.8F, 11.4F, -6.2F, 5.6F, 0.6F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_ppm_body", CubeListBuilder.create().texOffs(0, 36).addBox(-2.6F, 11.6F, -6.0F, 5.2F, 4.0F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_ppm_green", CubeListBuilder.create().texOffs(0, 55).addBox(-2.75F, 13.1F, -6.15F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_ppm_yellow", CubeListBuilder.create().texOffs(21, 55).addBox(-2.75F, 13.1F, -6.15F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("gp4u_ppm_white", CubeListBuilder.create().texOffs(42, 55).addBox(-2.75F, 13.1F, -6.15F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);

        head.addOrReplaceChild("shms_crown_top", CubeListBuilder.create().texOffs(0, 0).addBox(-3.8F, -9.2F, -3.5F, 7.6F, 0.9F, 7.2F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ear_l", CubeListBuilder.create().texOffs(0, 20).addBox(-5.3F, -6.0F, -1.6F, 1.0F, 3.4F, 3.0F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ear_r", CubeListBuilder.create().texOffs(0, 20).addBox(4.3F, -6.0F, -1.6F, 1.0F, 3.4F, 3.0F), PartPose.ZERO);
        head.addOrReplaceChild("shms_snout_upper", CubeListBuilder.create().texOffs(28, 0).addBox(-3.6F, -6.8F, -6.7F, 7.2F, 4.4F, 2.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_snout_lower", CubeListBuilder.create().texOffs(28, 0).addBox(-2.8F, -2.6F, -7.8F, 5.6F, 3.2F, 3.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ridge_l", CubeListBuilder.create().texOffs(0, 20).addBox(-4.5F, -6.5F, -6.2F, 1.2F, 5.2F, 3.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ridge_r", CubeListBuilder.create().texOffs(0, 20).addBox(3.3F, -6.5F, -6.2F, 1.2F, 5.2F, 3.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_cheek_channel_l", CubeListBuilder.create().texOffs(0, 20).addBox(-3.7F, -1.8F, -7.2F, 1.3F, 1.8F, 3.8F), PartPose.ZERO);
        head.addOrReplaceChild("shms_cheek_channel_r", CubeListBuilder.create().texOffs(0, 20).addBox(2.4F, -1.8F, -7.2F, 1.3F, 1.8F, 3.8F), PartPose.ZERO);
        head.addOrReplaceChild("shms_eye_l", CubeListBuilder.create().texOffs(40, 20).addBox(-3.1F, -6.1F, -6.9F, 2.2F, 2.2F, 0.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_eye_r", CubeListBuilder.create().texOffs(40, 20).addBox(0.9F, -6.1F, -6.9F, 2.2F, 2.2F, 0.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_talker_ring", CubeListBuilder.create().texOffs(12, 36).addBox(-1.6F, -3.5F, -8.6F, 3.2F, 3.2F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("shms_talker_cap", CubeListBuilder.create().texOffs(12, 36).addBox(-1.1F, -3.0F, -9.0F, 2.2F, 2.2F, 0.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_valve_collar", CubeListBuilder.create().texOffs(20, 42).addBox(-1.9F, 0.4F, -7.6F, 3.8F, 0.9F, 3.2F), PartPose.ZERO);
        head.addOrReplaceChild("shms_valve_neck", CubeListBuilder.create().texOffs(0, 44).addBox(-1.4F, 1.3F, -7.5F, 2.8F, 1.4F, 2.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_valve_thread", CubeListBuilder.create().texOffs(0, 44).addBox(-1.1F, 2.7F, -7.7F, 2.2F, 1.1F, 2.2F), PartPose.ZERO);
        head.addOrReplaceChild("shms_attached_filter", CubeListBuilder.create().texOffs(28, 36).addBox(-2.6F, 3.8F, -8.7F, 5.2F, 4.0F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("shms_attached_filter_rim", CubeListBuilder.create().texOffs(28, 36).addBox(-2.8F, 3.6F, -8.9F, 5.6F, 0.6F, 4.6F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ppm_body", CubeListBuilder.create().texOffs(0, 36).addBox(-2.6F, 3.8F, -8.7F, 5.2F, 4.0F, 4.2F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ppm_green", CubeListBuilder.create().texOffs(0, 55).addBox(-2.75F, 5.3F, -8.85F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ppm_yellow", CubeListBuilder.create().texOffs(21, 55).addBox(-2.75F, 5.3F, -8.85F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);
        head.addOrReplaceChild("shms_ppm_white", CubeListBuilder.create().texOffs(42, 55).addBox(-2.75F, 5.3F, -8.85F, 5.5F, 1.0F, 4.5F), PartPose.ZERO);

        head.addOrReplaceChild("kremniy_face_mask", CubeListBuilder.create().texOffs(0, 0).addBox(-4.2F, -7.5F, -5.4F, 8.4F, 7.6F, 2.4F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_forehead", CubeListBuilder.create().texOffs(0, 0).addBox(-3.3F, -8.2F, -4.9F, 6.6F, 0.9F, 1.6F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_rim_l", CubeListBuilder.create().texOffs(0, 36).addBox(-4.15F, -7.15F, -6.15F, 3.4F, 2.7F, 0.95F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_rim_r", CubeListBuilder.create().texOffs(0, 36).addBox(0.75F, -7.15F, -6.15F, 3.4F, 2.7F, 0.95F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_glass_top_l", CubeListBuilder.create().texOffs(40, 20).addBox(-3.75F, -6.75F, -6.32F, 2.6F, 1.05F, 0.25F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_glass_bot_l", CubeListBuilder.create().texOffs(40, 20).addBox(-3.45F, -5.70F, -6.32F, 1.85F, 0.85F, 0.25F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_glass_top_r", CubeListBuilder.create().texOffs(40, 20).addBox(1.15F, -6.75F, -6.32F, 2.6F, 1.05F, 0.25F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_eye_glass_bot_r", CubeListBuilder.create().texOffs(40, 20).addBox(1.60F, -5.70F, -6.32F, 1.85F, 0.85F, 0.25F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_talker", CubeListBuilder.create().texOffs(12, 36).addBox(-1.35F, -4.05F, -6.5F, 2.7F, 2.0F, 1.2F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_valve_body", CubeListBuilder.create().texOffs(0, 36).addBox(-1.15F, -1.85F, -6.65F, 2.3F, 1.85F, 1.35F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_valve_green", CubeListBuilder.create().texOffs(28, 36).addBox(-1.28F, -1.45F, -6.82F, 2.56F, 0.65F, 0.45F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_drink_tube", CubeListBuilder.create().texOffs(0, 36).addBox(1.45F, -2.0F, -6.2F, 0.65F, 2.8F, 0.65F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_cheek_socket", CubeListBuilder.create().texOffs(0, 0).addBox(-5.2F, -4.6F, -5.2F, 1.2F, 3.8F, 3.2F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_strap_left", CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -5.6F, -3.5F, 0.35F, 0.9F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_strap_right", CubeListBuilder.create().texOffs(0, 0).addBox(4.0F, -5.6F, -3.5F, 0.35F, 0.9F, 7.8F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_strap_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.35F, -5.6F, 4.0F, 8.7F, 1.1F, 0.4F), PartPose.ZERO);
        head.addOrReplaceChild("kremniy_strap_crown", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -8.35F, -4.2F, 1.0F, 0.35F, 8.55F), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float dz = -4.9F + (i % 4) * 0.72F;
            float dy = -4.2F + (i / 4) * 1.75F;
            head.addOrReplaceChild("kremniy_filter_" + i,
                    CubeListBuilder.create().texOffs(48, 36).addBox(-5.65F, dy, dz, 0.5F, 1.4F, 0.6F),
                    PartPose.ZERO);
        }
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
        updatePartVisibility();
    }
}
