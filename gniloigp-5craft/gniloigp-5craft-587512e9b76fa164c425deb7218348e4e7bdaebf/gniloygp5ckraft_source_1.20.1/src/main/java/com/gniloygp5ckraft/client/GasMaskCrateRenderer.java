package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.block.GasMaskCrateBlock;
import com.gniloygp5ckraft.blockentity.GasMaskCrateBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class GasMaskCrateRenderer implements BlockEntityRenderer<GasMaskCrateBlockEntity> {
    private static final ResourceLocation WOOD_TEX =
            new ResourceLocation(GniloyGp5cKraft.MODID, "textures/block/crate_wood.png");
    private static final ResourceLocation PARCHMENT_TEX =
            new ResourceLocation(GniloyGp5cKraft.MODID, "textures/block/crate_parchment.png");

    public GasMaskCrateRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    private void drawBox(PoseStack ps, VertexConsumer vc, int light, int overlay,
                         float x1, float y1, float z1, float x2, float y2, float z2,
                         float u1, float v1, float u2, float v2) {
        Matrix4f m = ps.last().pose();
        vc.vertex(m, x1, y2, z2).color(255,255,255,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(m, x2, y2, z2).color(255,255,255,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(m, x2, y2, z1).color(255,255,255,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(0,1,0).endVertex();
        vc.vertex(m, x1, y2, z1).color(255,255,255,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(0,1,0).endVertex();

        vc.vertex(m, x1, y1, z1).color(210,210,210,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(0,-1,0).endVertex();
        vc.vertex(m, x2, y1, z1).color(210,210,210,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(0,-1,0).endVertex();
        vc.vertex(m, x2, y1, z2).color(210,210,210,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(0,-1,0).endVertex();
        vc.vertex(m, x1, y1, z2).color(210,210,210,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(0,-1,0).endVertex();

        vc.vertex(m, x1, y1, z2).color(240,240,240,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(0,0,1).endVertex();
        vc.vertex(m, x2, y1, z2).color(240,240,240,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(0,0,1).endVertex();
        vc.vertex(m, x2, y2, z2).color(240,240,240,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(0,0,1).endVertex();
        vc.vertex(m, x1, y2, z2).color(240,240,240,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(0,0,1).endVertex();

        vc.vertex(m, x2, y1, z1).color(230,230,230,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(0,0,-1).endVertex();
        vc.vertex(m, x1, y1, z1).color(230,230,230,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(0,0,-1).endVertex();
        vc.vertex(m, x1, y2, z1).color(230,230,230,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(0,0,-1).endVertex();
        vc.vertex(m, x2, y2, z1).color(230,230,230,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(0,0,-1).endVertex();

        vc.vertex(m, x1, y1, z1).color(225,225,225,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(-1,0,0).endVertex();
        vc.vertex(m, x1, y1, z2).color(225,225,225,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(-1,0,0).endVertex();
        vc.vertex(m, x1, y2, z2).color(225,225,225,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(-1,0,0).endVertex();
        vc.vertex(m, x1, y2, z1).color(225,225,225,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(-1,0,0).endVertex();

        vc.vertex(m, x2, y1, z2).color(225,225,225,255).uv(u1,v2).overlayCoords(overlay).uv2(light).normal(1,0,0).endVertex();
        vc.vertex(m, x2, y1, z1).color(225,225,225,255).uv(u2,v2).overlayCoords(overlay).uv2(light).normal(1,0,0).endVertex();
        vc.vertex(m, x2, y2, z1).color(225,225,225,255).uv(u2,v1).overlayCoords(overlay).uv2(light).normal(1,0,0).endVertex();
        vc.vertex(m, x2, y2, z2).color(225,225,225,255).uv(u1,v1).overlayCoords(overlay).uv2(light).normal(1,0,0).endVertex();
    }

    @Override
    public void render(GasMaskCrateBlockEntity crate, float partialTick, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5, 0.0, 0.5);
        Direction dir = Direction.NORTH;
        if (crate.getBlockState().hasProperty(GasMaskCrateBlock.FACING)) {
            dir = crate.getBlockState().getValue(GasMaskCrateBlock.FACING);
        }
        float rotY = switch (dir) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
        ps.mulPose(Axis.YP.rotationDegrees(rotY));
        ps.translate(-0.5, 0.0, -0.5);

        VertexConsumer wood = buf.getBuffer(RenderType.entityCutoutNoCull(WOOD_TEX));
        drawBox(ps, wood, light, overlay, 0.04f, 0.0f, 0.14f, 0.96f, 0.08f, 0.86f, 0f, 0f, 1f, 0.5f);
        drawBox(ps, wood, light, overlay, 0.04f, 0.08f, 0.80f, 0.96f, 0.68f, 0.86f, 0f, 0f, 1f, 0.5f);
        drawBox(ps, wood, light, overlay, 0.04f, 0.08f, 0.14f, 0.96f, 0.68f, 0.20f, 0f, 0f, 1f, 0.5f);
        drawBox(ps, wood, light, overlay, 0.04f, 0.08f, 0.20f, 0.10f, 0.68f, 0.80f, 0f, 0f, 0.5f, 0.5f);
        drawBox(ps, wood, light, overlay, 0.90f, 0.08f, 0.20f, 0.96f, 0.68f, 0.80f, 0f, 0f, 0.5f, 0.5f);

        ps.pushPose();
        ps.translate(0.0f, 0.68f, 0.15f);
        if (crate.isLidOpen()) {
            ps.mulPose(Axis.XP.rotationDegrees(-82.0F));
        }
        drawBox(ps, wood, light, overlay, 0.02f, 0.0f, -0.02f, 0.98f, 0.08f, 0.73f, 0f, 0f, 1f, 0.5f);
        drawBox(ps, wood, light, overlay, 0.18f, 0.08f, -0.02f, 0.28f, 0.11f, 0.74f, 0f, 0.5f, 0.2f, 1f);
        drawBox(ps, wood, light, overlay, 0.72f, 0.08f, -0.02f, 0.82f, 0.11f, 0.74f, 0f, 0.5f, 0.2f, 1f);
        ps.popPose();

        if (crate.isLidOpen()) {
            VertexConsumer paper = buf.getBuffer(RenderType.entityCutoutNoCull(PARCHMENT_TEX));
            ps.pushPose();
            ps.translate(0.0f, 0.68f, 0.15f);
            ps.mulPose(Axis.XP.rotationDegrees(-82.0F));
            drawBox(ps, paper, light, overlay, 0.14f, -0.005f, 0.16f, 0.42f, 0.001f, 0.44f, 0f, 0f, 1f, 1f);
            ps.popPose();

            int pMask = crate.getParchmentMask();
            for (int layer = 0; layer < 3; layer++) {
                int bit = 1 << layer;
                if ((pMask & bit) != 0) {
                    float py = 0.16f + layer * 0.17f;
                    drawBox(ps, paper, light, overlay, 0.11f, py, 0.21f, 0.89f, py + 0.008f, 0.79f, 0f, 0f, 1f, 1f);
                }
            }

            ItemRenderer ir = Minecraft.getInstance().getItemRenderer();
            for (int layer = 0; layer < 3; layer++) {
                float ly = 0.11f + layer * 0.17f;
                for (int i = 0; i < 10; i++) {
                    ItemStack st = crate.getItems().getStackInSlot(layer * 10 + i);
                    if (st.isEmpty()) continue;
                    int col = i % 5;
                    int row = i / 5;
                    ps.pushPose();
                    ps.translate(0.20f + col * 0.15f, ly, 0.34f + row * 0.28f);
                    ps.mulPose(Axis.XP.rotationDegrees(90.0F));
                    ps.scale(0.22f, 0.22f, 0.22f);
                    ir.renderStatic(st, ItemDisplayContext.FIXED, light, overlay, ps, buf, crate.getLevel(), 0);
                    ps.popPose();
                }
            }

            if (crate.getManualType() != -1) {
                ItemStack mStack = GasMaskCrateBlockEntity.getManualStackForType(crate.getManualType());
                if (!mStack.isEmpty()) {
                    ps.pushPose();
                    ps.translate(0.50f, 0.54f, 0.50f);
                    ps.mulPose(Axis.XP.rotationDegrees(90.0F));
                    ps.mulPose(Axis.ZP.rotationDegrees(15.0F));
                    ps.scale(0.32f, 0.32f, 0.32f);
                    ir.renderStatic(mStack, ItemDisplayContext.FIXED, light, overlay, ps, buf, crate.getLevel(), 0);
                    ps.popPose();
                }
            }
        }

        ps.popPose();
    }
}
