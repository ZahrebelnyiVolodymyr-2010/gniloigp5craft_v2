package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.item.Ai2MedkitItem;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasGrenadeItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.item.GasMaskBagItem;
import com.gniloygp5ckraft.item.ManualBookItem;
import com.gniloygp5ckraft.item.MedkitPillItem;
import com.gniloygp5ckraft.item.ModArmorMaterials;
import com.gniloygp5ckraft.item.OzkArmorItem;
import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import com.gniloygp5ckraft.item.TarenchikItem;
import com.gniloygp5ckraft.item.UpgradeCardItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GniloyGp5cKraft.MODID);

    public static final RegistryObject<Item> PBF_HAMSTER = ITEMS.register("pbf_hamster",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 0, false));
    public static final RegistryObject<Item> GP5 = ITEMS.register("gp5",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 1, false));
    public static final RegistryObject<Item> PBF_HAMSTER_2 = ITEMS.register("pbf_hamster_2",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 2, false));
    public static final RegistryObject<Item> GP4U = ITEMS.register("gp4u",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 3, false));
    public static final RegistryObject<Item> SHMS_WHITE = ITEMS.register("shms_white",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 4, false));
    public static final RegistryObject<Item> PMG_NEREKHTA = ITEMS.register("pmg_nerekhta",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 5, false));
    public static final RegistryObject<Item> KREMNIY_2BL = ITEMS.register("kremniy_2bl",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 6, false));
    public static final RegistryObject<Item> SANGUR_E2V = ITEMS.register("sangur_e2v",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 7, false));
    public static final RegistryObject<Item> PPM88 = ITEMS.register("ppm88",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 8, false));

    public static final RegistryObject<Item> PBF_HAMSTER_OZK = ITEMS.register("pbf_hamster_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 0, true));
    public static final RegistryObject<Item> GP5_OZK = ITEMS.register("gp5_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 1, true));
    public static final RegistryObject<Item> PBF_HAMSTER_2_OZK = ITEMS.register("pbf_hamster_2_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 2, true));
    public static final RegistryObject<Item> GP4U_OZK = ITEMS.register("gp4u_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 3, true));
    public static final RegistryObject<Item> SHMS_WHITE_OZK = ITEMS.register("shms_white_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 4, true));
    public static final RegistryObject<Item> PMG_NEREKHTA_OZK = ITEMS.register("pmg_nerekhta_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 5, true));
    public static final RegistryObject<Item> KREMNIY_2BL_OZK = ITEMS.register("kremniy_2bl_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 6, true));
    public static final RegistryObject<Item> SANGUR_E2V_OZK = ITEMS.register("sangur_e2v_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 7, true));
    public static final RegistryObject<Item> PPM88_OZK = ITEMS.register("ppm88_ozk",
            () -> new GasMaskArmorItem(ModArmorMaterials.GAS_MASK, new Item.Properties(), 8, true));

    public static final RegistryObject<Item> OZK_HOOD = ITEMS.register("ozk_hood",
            () -> new OzkArmorItem(ModArmorMaterials.GAS_MASK, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> OZK_COAT = ITEMS.register("ozk_coat",
            () -> new OzkArmorItem(ModArmorMaterials.GAS_MASK, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> OZK_PANTS = ITEMS.register("ozk_pants",
            () -> new OzkArmorItem(ModArmorMaterials.GAS_MASK, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> OZK_BOOTS = ITEMS.register("ozk_boots",
            () -> new OzkArmorItem(ModArmorMaterials.GAS_MASK, ArmorItem.Type.BOOTS, new Item.Properties()));

    public static final RegistryObject<Item> FILTER_FPK = ITEMS.register("filter_fpk",
            () -> new GasFilterItem(new Item.Properties(), false, false, false));
    public static final RegistryObject<Item> FILTER_EO18K = ITEMS.register("filter_eo18k",
            () -> new GasFilterItem(new Item.Properties(), false, true, false));
    public static final RegistryObject<Item> FILTER_FPK_SOCK = ITEMS.register("filter_fpk_sock",
            () -> new GasFilterItem(new Item.Properties(), false, false, true));
    public static final RegistryObject<Item> FILTER_EO18K_SOCK = ITEMS.register("filter_eo18k_sock",
            () -> new GasFilterItem(new Item.Properties(), false, true, true));
    public static final RegistryObject<Item> FILTER_PBF = ITEMS.register("filter_pbf",
            () -> new GasFilterItem(new Item.Properties(), true, false, false));
    public static final RegistryObject<Item> FILTER_KREMNIY = ITEMS.register("filter_kremniy",
            () -> new GasFilterItem(new Item.Properties(), false, false, false, true));
    public static final RegistryObject<Item> FILTER_SANGUR = ITEMS.register("filter_sangur",
            () -> new GasFilterItem(new Item.Properties(), true, false, false, false, true));
    public static final RegistryObject<Item> FILTER_PPM_GREEN = ITEMS.register("filter_ppm_green",
            () -> new GasFilterItem(new Item.Properties(), false, false, false, false, false, 0));
    public static final RegistryObject<Item> FILTER_PPM_YELLOW = ITEMS.register("filter_ppm_yellow",
            () -> new GasFilterItem(new Item.Properties(), false, false, false, false, false, 1));
    public static final RegistryObject<Item> FILTER_PPM_WHITE = ITEMS.register("filter_ppm_white",
            () -> new GasFilterItem(new Item.Properties(), false, false, false, false, false, 2));
    public static final RegistryObject<Item> RP6_CARTRIDGE = ITEMS.register("rp6_cartridge",
            () -> new Rp6RegenCartridgeItem(new Item.Properties()));
    public static final RegistryObject<Item> FILTER_SOCK = ITEMS.register("filter_sock",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> AI2_MEDKIT = ITEMS.register("ai2_medkit",
            () -> new Ai2MedkitItem(new Item.Properties(), false));
    public static final RegistryObject<Item> AI2_MEDKIT_FULL = ITEMS.register("ai2_medkit_full",
            () -> new Ai2MedkitItem(new Item.Properties(), true));
    public static final RegistryObject<Item> TARENCHIK = ITEMS.register("tarenchik",
            () -> new TarenchikItem(new Item.Properties()));
    public static final RegistryObject<Item> SYRINGE_TUBE = ITEMS.register("syringe_tube",
            () -> new MedkitPillItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> SULFADIMETHOXINE = ITEMS.register("sulfadimethoxine",
            () -> new MedkitPillItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> CYSTAMINE = ITEMS.register("cystamine",
            () -> new MedkitPillItem(new Item.Properties(), 3));
    public static final RegistryObject<Item> TETRACYCLINE = ITEMS.register("tetracycline",
            () -> new MedkitPillItem(new Item.Properties(), 4));
    public static final RegistryObject<Item> POTASSIUM_IODIDE = ITEMS.register("potassium_iodide",
            () -> new MedkitPillItem(new Item.Properties(), 5));
    public static final RegistryObject<Item> ETAPERAZINE = ITEMS.register("etaperazine",
            () -> new MedkitPillItem(new Item.Properties(), 6));

    public static final RegistryObject<Item> GAS_GRENADE_GREEN = ITEMS.register("gas_grenade_green",
            () -> new GasGrenadeItem(new Item.Properties(), 0));
    public static final RegistryObject<Item> GAS_GRENADE_YELLOW = ITEMS.register("gas_grenade_yellow",
            () -> new GasGrenadeItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> GAS_GRENADE_PURPLE = ITEMS.register("gas_grenade_purple",
            () -> new GasGrenadeItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> GAS_GRENADE_WHITE = ITEMS.register("gas_grenade_white",
            () -> new GasGrenadeItem(new Item.Properties(), 3));

    public static final RegistryObject<Item> URANIUM = ITEMS.register("uranium",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_ORE_ITEM = ITEMS.register("uranium_ore",
            () -> new BlockItem(ModBlocks.URANIUM_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_URANIUM_BLOCK_ITEM = ITEMS.register("enriched_uranium_block",
            () -> new BlockItem(ModBlocks.ENRICHED_URANIUM_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> INVISIBLE_GAS_CHLORINE_ITEM = ITEMS.register("invisible_gas_chlorine",
            () -> new BlockItem(ModBlocks.INVISIBLE_GAS_CHLORINE.get(), new Item.Properties()));
    public static final RegistryObject<Item> INVISIBLE_GAS_TEAR_ITEM = ITEMS.register("invisible_gas_tear",
            () -> new BlockItem(ModBlocks.INVISIBLE_GAS_TEAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> INVISIBLE_GAS_SARIN_ITEM = ITEMS.register("invisible_gas_sarin",
            () -> new BlockItem(ModBlocks.INVISIBLE_GAS_SARIN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BAG_GP4U = ITEMS.register("bag_gp4u",
            () -> new GasMaskBagItem(new Item.Properties(), 0));
    public static final RegistryObject<Item> BAG_GP5 = ITEMS.register("bag_gp5",
            () -> new GasMaskBagItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> BAG_NEREKHTA = ITEMS.register("bag_nerekhta",
            () -> new GasMaskBagItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> BAG_SHMS = ITEMS.register("bag_shms",
            () -> new GasMaskBagItem(new Item.Properties(), 3));
    public static final RegistryObject<Item> BAG_PBF = ITEMS.register("bag_pbf",
            () -> new GasMaskBagItem(new Item.Properties(), 4));
    public static final RegistryObject<Item> BAG_KREMNIY = ITEMS.register("bag_kremniy",
            () -> new GasMaskBagItem(new Item.Properties(), 5));
    public static final RegistryObject<Item> BAG_SANGUR = ITEMS.register("bag_sangur",
            () -> new GasMaskBagItem(new Item.Properties(), 6));
    public static final RegistryObject<Item> BAG_PPM88 = ITEMS.register("bag_ppm88",
            () -> new GasMaskBagItem(new Item.Properties(), 7));

    public static final RegistryObject<Item> SOAP_PENCIL = ITEMS.register("soap_pencil",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> NPN_BOX = ITEMS.register("npn_box",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> MANUAL_PBF = ITEMS.register("manual_pbf",
            () -> new ManualBookItem(new Item.Properties(), 0));
    public static final RegistryObject<Item> MANUAL_GP5 = ITEMS.register("manual_gp5",
            () -> new ManualBookItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> MANUAL_GP4U = ITEMS.register("manual_gp4u",
            () -> new ManualBookItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> MANUAL_SHMS = ITEMS.register("manual_shms",
            () -> new ManualBookItem(new Item.Properties(), 3));
    public static final RegistryObject<Item> MANUAL_NEREKHTA = ITEMS.register("manual_nerekhta",
            () -> new ManualBookItem(new Item.Properties(), 4));
    public static final RegistryObject<Item> MANUAL_KREMNIY = ITEMS.register("manual_kremniy",
            () -> new ManualBookItem(new Item.Properties(), 5));
    public static final RegistryObject<Item> MANUAL_RP6 = ITEMS.register("manual_rp6",
            () -> new ManualBookItem(new Item.Properties(), 6));
    public static final RegistryObject<Item> MANUAL_SANGUR = ITEMS.register("manual_sangur",
            () -> new ManualBookItem(new Item.Properties(), 7));
    public static final RegistryObject<Item> MANUAL_PPM88 = ITEMS.register("manual_ppm88",
            () -> new ManualBookItem(new Item.Properties(), 8));

    public static final RegistryObject<Item> PARCHMENT_PAPER = ITEMS.register("parchment_paper",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> UPGRADE_CARD = ITEMS.register("upgrade_card",
            () -> new UpgradeCardItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> UPGRADE_CARD_2 = ITEMS.register("upgrade_card_2",
            () -> new UpgradeCardItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> SUPER_SUS_SPAWN_EGG = ITEMS.register("super_sus_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SUPER_SUS, 0x264D26, 0xE6C828, new Item.Properties()));

    public static final RegistryObject<Item> CRATE_EMPTY_ITEM = ITEMS.register("crate_empty",
            () -> new BlockItem(ModBlocks.CRATE_EMPTY.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_PBF_ITEM = ITEMS.register("crate_pbf",
            () -> new BlockItem(ModBlocks.CRATE_PBF.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_GP5_ITEM = ITEMS.register("crate_gp5",
            () -> new BlockItem(ModBlocks.CRATE_GP5.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_PBF2_ITEM = ITEMS.register("crate_pbf2",
            () -> new BlockItem(ModBlocks.CRATE_PBF2.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_GP4U_ITEM = ITEMS.register("crate_gp4u",
            () -> new BlockItem(ModBlocks.CRATE_GP4U.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_SHMS_ITEM = ITEMS.register("crate_shms",
            () -> new BlockItem(ModBlocks.CRATE_SHMS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_NEREKHTA_ITEM = ITEMS.register("crate_nerekhta",
            () -> new BlockItem(ModBlocks.CRATE_NEREKHTA.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_RP6_ITEM = ITEMS.register("crate_rp6",
            () -> new BlockItem(ModBlocks.CRATE_RP6.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_PPM88_GREEN_ITEM = ITEMS.register("crate_ppm88_green",
            () -> new BlockItem(ModBlocks.CRATE_PPM88_GREEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_PPM88_YELLOW_ITEM = ITEMS.register("crate_ppm88_yellow",
            () -> new BlockItem(ModBlocks.CRATE_PPM88_YELLOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_PPM88_WHITE_ITEM = ITEMS.register("crate_ppm88_white",
            () -> new BlockItem(ModBlocks.CRATE_PPM88_WHITE.get(), new Item.Properties()));
}


