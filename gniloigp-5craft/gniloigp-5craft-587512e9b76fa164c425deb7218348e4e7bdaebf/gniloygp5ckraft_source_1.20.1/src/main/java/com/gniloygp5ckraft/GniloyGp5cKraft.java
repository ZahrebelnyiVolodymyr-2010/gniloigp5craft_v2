package com.gniloygp5ckraft;

import com.gniloygp5ckraft.door.HermeticDoorSystem;
import com.gniloygp5ckraft.door.HermeticHatchSystem;
import com.gniloygp5ckraft.ip4.Ip4Registry;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.music.ModDiscsSystem;
import com.gniloygp5ckraft.registry.ModBlockEntities;
import com.gniloygp5ckraft.registry.ModBlocks;
import com.gniloygp5ckraft.registry.ModEffects;
import com.gniloygp5ckraft.registry.ModEntities;
import com.gniloygp5ckraft.registry.ModItems;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GniloyGp5cKraft.MODID)
public class GniloyGp5cKraft {
    public static final String MODID = "gniloygp5ckraft";

    public GniloyGp5cKraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        Ip4Registry.register(modEventBus);
        HermeticDoorSystem.register(modEventBus);
        HermeticHatchSystem.register(modEventBus);
        ModDiscsSystem.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private static ItemStack makeUsedFilter(Item item, int purity) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("Unsealed", true);
        tag.putInt("Purity", purity);
        return stack;
    }

    private static void addFilterVariants(BuildCreativeModeTabContentsEvent event, Item filterItem) {
        int maxP = (filterItem instanceof GasFilterItem gf) ? gf.getMaxPurity() : GasFilterItem.MAX_PURITY;
        event.accept(filterItem);
        event.accept(makeUsedFilter(filterItem, (maxP * 60) / 100));
        event.accept(makeUsedFilter(filterItem, (maxP * 25) / 100));
        event.accept(makeUsedFilter(filterItem, (maxP * 8) / 100));
        event.accept(makeUsedFilter(filterItem, 0));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.PBF_HAMSTER);
            event.accept(ModItems.GP5);
            event.accept(ModItems.PBF_HAMSTER_2);
            event.accept(ModItems.GP4U);
            event.accept(ModItems.SHMS_WHITE);
            event.accept(ModItems.PMG_NEREKHTA);
            event.accept(ModItems.KREMNIY_2BL);
            event.accept(ModItems.SANGUR_E2V);
            event.accept(ModItems.PPM88);
            event.accept(ModItems.OZK_HOOD);
            event.accept(ModItems.PBF_HAMSTER_OZK);
            event.accept(ModItems.GP5_OZK);
            event.accept(ModItems.PBF_HAMSTER_2_OZK);
            event.accept(ModItems.GP4U_OZK);
            event.accept(ModItems.SHMS_WHITE_OZK);
            event.accept(ModItems.PMG_NEREKHTA_OZK);
            event.accept(ModItems.KREMNIY_2BL_OZK);
            event.accept(ModItems.SANGUR_E2V_OZK);
            event.accept(ModItems.PPM88_OZK);
            event.accept(ModItems.OZK_COAT);
            event.accept(ModItems.OZK_PANTS);
            event.accept(ModItems.OZK_BOOTS);
            event.accept(ModItems.FILTER_SOCK);
            addFilterVariants(event, ModItems.FILTER_FPK.get());
            addFilterVariants(event, ModItems.FILTER_EO18K.get());
            addFilterVariants(event, ModItems.FILTER_FPK_SOCK.get());
            addFilterVariants(event, ModItems.FILTER_EO18K_SOCK.get());
            addFilterVariants(event, ModItems.FILTER_PBF.get());
            addFilterVariants(event, ModItems.FILTER_KREMNIY.get());
            addFilterVariants(event, ModItems.FILTER_SANGUR.get());
            addFilterVariants(event, ModItems.FILTER_PPM_GREEN.get());
            addFilterVariants(event, ModItems.FILTER_PPM_YELLOW.get());
            addFilterVariants(event, ModItems.FILTER_PPM_WHITE.get());
            event.accept(ModItems.RP6_CARTRIDGE);
            event.accept(ModItems.GAS_GRENADE_GREEN);
            event.accept(ModItems.GAS_GRENADE_YELLOW);
            event.accept(ModItems.GAS_GRENADE_PURPLE);
            event.accept(ModItems.GAS_GRENADE_WHITE);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.AI2_MEDKIT);
            event.accept(ModItems.AI2_MEDKIT_FULL);
            event.accept(ModItems.SYRINGE_TUBE);
            event.accept(ModItems.TARENCHIK);
            event.accept(ModItems.SULFADIMETHOXINE);
            event.accept(ModItems.CYSTAMINE);
            event.accept(ModItems.TETRACYCLINE);
            event.accept(ModItems.POTASSIUM_IODIDE);
            event.accept(ModItems.ETAPERAZINE);
            event.accept(ModItems.URANIUM);
            event.accept(ModItems.URANIUM_ORE_ITEM);
            event.accept(ModItems.ENRICHED_URANIUM_BLOCK_ITEM);
            event.accept(ModItems.INVISIBLE_GAS_CHLORINE_ITEM);
            event.accept(ModItems.INVISIBLE_GAS_TEAR_ITEM);
            event.accept(ModItems.INVISIBLE_GAS_SARIN_ITEM);
            event.accept(ModItems.BAG_GP4U);
            event.accept(ModItems.BAG_GP5);
            event.accept(ModItems.BAG_NEREKHTA);
            event.accept(ModItems.BAG_SHMS);
            event.accept(ModItems.BAG_PBF);
            event.accept(ModItems.BAG_KREMNIY);
            event.accept(ModItems.BAG_SANGUR);
            event.accept(ModItems.BAG_PPM88);
            event.accept(ModItems.SOAP_PENCIL);
            event.accept(ModItems.NPN_BOX);
            event.accept(ModItems.MANUAL_PBF);
            event.accept(ModItems.MANUAL_GP5);
            event.accept(ModItems.MANUAL_GP4U);
            event.accept(ModItems.MANUAL_SHMS);
            event.accept(ModItems.MANUAL_NEREKHTA);
            event.accept(ModItems.MANUAL_KREMNIY);
            event.accept(ModItems.MANUAL_RP6);
            event.accept(ModItems.MANUAL_SANGUR);
            event.accept(ModItems.MANUAL_PPM88);
            event.accept(ModItems.PARCHMENT_PAPER);
            event.accept(ModItems.UPGRADE_CARD);
            event.accept(ModItems.UPGRADE_CARD_2);
            event.accept(ModItems.SUPER_SUS_SPAWN_EGG);
            event.accept(ModItems.CRATE_EMPTY_ITEM);
            event.accept(ModItems.CRATE_PBF_ITEM);
            event.accept(ModItems.CRATE_GP5_ITEM);
            event.accept(ModItems.CRATE_PBF2_ITEM);
            event.accept(ModItems.CRATE_GP4U_ITEM);
            event.accept(ModItems.CRATE_SHMS_ITEM);
            event.accept(ModItems.CRATE_NEREKHTA_ITEM);
            event.accept(ModItems.CRATE_RP6_ITEM);
            event.accept(ModItems.CRATE_PPM88_GREEN_ITEM);
            event.accept(ModItems.CRATE_PPM88_YELLOW_ITEM);
            event.accept(ModItems.CRATE_PPM88_WHITE_ITEM);
        }
    }
}
