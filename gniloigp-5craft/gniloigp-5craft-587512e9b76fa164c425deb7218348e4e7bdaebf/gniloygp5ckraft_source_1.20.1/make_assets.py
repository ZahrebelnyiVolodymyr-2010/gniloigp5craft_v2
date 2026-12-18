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
        boolean isAnyPpmFilter = isPpmGreen || isPpmYellow || isPpmWhite;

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
        head.getChild("pmg_filter_sock").visible = isPmg && isAnyPpmFilter;
        head.getChild("pmg_ppm_green").visible = isPmg && isPpmGreen;
        head.getChild("pmg_ppm_yellow").visible = isPmg && isPpmYellow;
        head.getChild("pmg_ppm_white").visible = isPmg && isPpmWhite;

        head.getChild("pbf_filter").visible = isPbf1;
        head.getChild("side_valve_left").visible = isPbf1;
        head.getChild("side_valve_right").visible = isPbf1;
        head.getChild("pbf1_black_filter_l").visible = isPbf1 && has1Filter;
        head.getChild("pbf1_black_filter_r").visible = isPbf1 && has2Filters;

        head.getChild("gp5_neck").visible = isGp5;
        head.getChild("gp5_filter").visible = isGp5 && has1Filter;
        head.getChild("gp5_filter_rim").visible = isGp5 && has1Filter;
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
        head.getChild("ppm88_filter_stripe").visible = isPpm88 && has1Filter && !isAnyPpmFilter;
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
        head.getChild("gp4u_attached_filter").visible = isGp4u && has1Filter;
        head.getChild("gp4u_attached_filter_rim").visible = isGp4u && has1Filter;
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
        head.getChild("shms_attached_filter").visible = isShms && has1Filter;
        head.getChild("shms_attached_filter_rim").visible = isShms && has1Filter;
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
