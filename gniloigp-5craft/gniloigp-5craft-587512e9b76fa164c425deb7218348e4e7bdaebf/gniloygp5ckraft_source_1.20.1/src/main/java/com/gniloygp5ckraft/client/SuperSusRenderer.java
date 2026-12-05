package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.entity.SuperSusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SuperSusRenderer extends MobRenderer<SuperSusEntity, SuperSusModel> {
    private static final ResourceLocation TEX =
            new ResourceLocation(GniloyGp5cKraft.MODID, "textures/entity/super_sus.png");

    public SuperSusRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SuperSusModel(ctx.bakeLayer(SuperSusModel.LAYER)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(SuperSusEntity entity) {
        return TEX;
    }
}
