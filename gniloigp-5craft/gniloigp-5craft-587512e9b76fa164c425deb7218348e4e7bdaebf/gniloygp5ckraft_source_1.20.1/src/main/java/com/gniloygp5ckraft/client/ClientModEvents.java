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
        event.registerBlockEntityRenderer(ModBlockEntities.GAS_MASK_CRATE_BE.get(), GasMaskCrateRenderer::new);
        event.registerEntityRenderer(ModEntities.GAS_GRENADE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GAS_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.SUPER_SUS.get(), SuperSusRenderer::new);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.SUPER_SUS.get(), SuperSusEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("gas_mask_hud", GasMaskHudOverlay.OVERLAY);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.AI2_MEDKIT_MENU.get(), Ai2MedkitScreen::new);
            MenuScreens.register(ModMenus.CRATE_LOCK_MENU.get(), CrateLockScreen::new);
            MenuScreens.register(ModMenus.GAS_MASK_BAG_MENU.get(), GasMaskBagScreen::new);

            ResourceLocation unsealedPred = new ResourceLocation(GniloyGp5cKraft.MODID, "unsealed");
            for (var item : new net.minecraft.world.item.Item[]{
                    ModItems.FILTER_FPK.get(),
                    ModItems.FILTER_EO18K.get(),
                    ModItems.FILTER_FPK_SOCK.get(),
                    ModItems.FILTER_EO18K_SOCK.get()
            }) {
                ItemProperties.register(item, unsealedPred, (stack, level, entity, seed) ->
                        GasFilterItem.isUnsealed(stack) ? 1.0F : 0.0F);
            }
        });
    }
}

