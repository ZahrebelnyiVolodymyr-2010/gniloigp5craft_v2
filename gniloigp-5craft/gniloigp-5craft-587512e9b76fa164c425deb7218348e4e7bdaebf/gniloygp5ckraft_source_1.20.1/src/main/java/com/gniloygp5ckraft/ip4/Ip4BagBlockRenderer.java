package com.gniloygp5ckraft.ip4;

import com.gniloygp5ckraft.GniloyGp5cKraft;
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
import org.joml.Matrix4f;

public class Ip4BagBlockRenderer implements BlockEntityRenderer<Ip4BagBlockEntity> {
    private static final ResourceLocation TEX =
            new ResourceLocation(GniloyGp5cKraft.MODID, "textures/block/ip4_bag_block.png");

    public Ip4BagBlockRenderer(BlockEntityRendererProvider.Context ctx) {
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
    public void render(Ip4BagBlockEntity bag, float partialTick, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5, 0.0, 0.5);
        Direction dir = bag.getBlockState().hasProperty(Ip4BagBlock.FACING)
                ? bag.getBlockState().getValue(Ip4BagBlock.FACING) : Direction.NORTH;
        float rotY = switch (dir) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
        ps.mulPose(Axis.YP.rotationDegrees(rotY));
        ps.translate(-0.5, 0.0, -0.5);

        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        drawBox(ps, vc, light, overlay, 0.22f, 0.0f, 0.28f, 0.78f, 0.05f, 0.72f, 0f, 0f, 0.5f, 0.5f);
        drawBox(ps, vc, light, overlay, 0.22f, 0.05f, 0.67f, 0.78f, 0.58f, 0.72f, 0f, 0f, 0.5f, 0.5f);
        drawBox(ps, vc, light, overlay, 0.22f, 0.05f, 0.28f, 0.78f, 0.58f, 0.33f, 0f, 0f, 0.5f, 0.5f);
        drawBox(ps, vc, light, overlay, 0.22f, 0.05f, 0.33f, 0.27f, 0.58f, 0.67f, 0f, 0f, 0.5f, 0.5f);
        drawBox(ps, vc, light, overlay, 0.73f, 0.05f, 0.33f, 0.78f, 0.58f, 0.67f, 0f, 0f, 0.5f, 0.5f);

        drawBox(ps, vc, light, overlay, 0.28f, 0.32f, 0.34f, 0.72f, 0.36f, 0.66f, 0.5f, 0f, 1f, 0.5f);
        drawBox(ps, vc, light, overlay, 0.19f, 0.42f, 0.45f, 0.22f, 0.54f, 0.55f, 0.5f, 0.5f, 1f, 1f);
        drawBox(ps, vc, light, overlay, 0.78f, 0.42f, 0.45f, 0.81f, 0.54f, 0.55f, 0.5f, 0.5f, 1f, 1f);

        ps.pushPose();
        ps.translate(0.50f, 0.58f, 0.30f);
        if (bag.isOpen()) {
            ps.mulPose(Axis.XP.rotationDegrees(-110.0F));
        }
        drawBox(ps, vc, light, overlay, -0.29f, 0.0f, -0.02f, 0.29f, 0.05f, 0.44f, 0f, 0.5f, 0.5f, 1f);
        drawBox(ps, vc, light, overlay, -0.29f, -0.22f, 0.40f, 0.29f, 0.05f, 0.45f, 0f, 0.5f, 0.5f, 1f);
        ps.popPose();

        if (bag.isOpen()) {
            ItemRenderer ir = Minecraft.getInstance().getItemRenderer();
            if (!bag.getRp6Stack().isEmpty()) {
                ps.pushPose();
                ps.translate(0.50f, 0.46f, 0.50f);
                ps.mulPose(Axis.ZP.rotationDegrees(90.0F));
                ps.scale(0.42f, 0.42f, 0.42f);
                ir.renderStatic(bag.getRp6Stack(), ItemDisplayContext.FIXED, light, overlay, ps, buf, bag.getLevel(), 0);
                ps.popPose();
            }
            if (!bag.getMaskStack().isEmpty()) {
                ps.pushPose();
                ps.translate(0.50f, 0.16f, 0.50f);
                ps.mulPose(Axis.XP.rotationDegrees(90.0F));
                ps.scale(0.38f, 0.38f, 0.38f);
                ir.renderStatic(bag.getMaskStack(), ItemDisplayContext.FIXED, light, overlay, ps, buf, bag.getLevel(), 0);
                ps.popPose();
            }
        }

        ps.popPose();
    }
}

