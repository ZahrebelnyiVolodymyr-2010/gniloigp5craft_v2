package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.entity.SuperSusEntity;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.registry.ModBlockEntities;
import com.gniloygp5ckraft.registry.ModEntities;
import com.gniloygp5ckraft.registry.ModItems;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = GniloyGp5cKraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GasMaskModel.LAYER_LOCATION, GasMaskModel::createBodyLayer);
        event.registerLayerDefinition(SuperSusModel.LAYER, SuperSusModel::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GAS_GRENADE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GAS_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.SUPER_SUS.get(), SuperSusRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GAS_MASK_CRATE_BE.get(), GasMaskCrateRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("gas_mask_hud", GasMaskHudOverlay.OVERLAY);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.AI2_MEDKIT_MENU.get(), Ai2MedkitScreen::new);
            MenuScreens.register(ModMenus.GAS_MASK_BAG_MENU.get(), GasMaskBagScreen::new);

            ResourceLocation unsealed = new ResourceLocation(GniloyGp5cKraft.MODID, "unsealed");
            ItemProperties.register(ModItems.FILTER_FPK.get(), unsealed, (s, l, e, d) -> GasFilterItem.isUnsealed(s) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.FILTER_EO18K.get(), unsealed, (s, l, e, d) -> GasFilterItem.isUnsealed(s) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.FILTER_FPK_SOCK.get(), unsealed, (s, l, e, d) -> GasFilterItem.isUnsealed(s) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.FILTER_EO18K_SOCK.get(), unsealed, (s, l, e, d) -> GasFilterItem.isUnsealed(s) ? 1.0F : 0.0F);
        });
    }

    @Mod.EventBusSubscriber(modid = GniloyGp5cKraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class CommonModEvents {
        @SubscribeEvent
        public static void onEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.SUPER_SUS.get(), SuperSusEntity.createAttributes().build());
        }
    }
}


