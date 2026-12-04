package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.menu.Ai2MedkitMenu;
import com.gniloygp5ckraft.menu.CrateLockMenu;
import com.gniloygp5ckraft.menu.GasMaskBagMenu;
import com.gniloygp5ckraft.menu.GasMaskFilterMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<MenuType<Ai2MedkitMenu>> AI2_MEDKIT_MENU =
            MENUS.register("ai2_medkit_menu", () -> IForgeMenuType.create(Ai2MedkitMenu::new));
    public static final RegistryObject<MenuType<GasMaskFilterMenu>> GAS_MASK_FILTER_MENU =
            MENUS.register("gas_mask_filter_menu", () -> IForgeMenuType.create(GasMaskFilterMenu::new));
    public static final RegistryObject<MenuType<GasMaskBagMenu>> GAS_MASK_BAG_MENU =
            MENUS.register("gas_mask_bag_menu", () -> IForgeMenuType.create(GasMaskBagMenu::new));
    public static final RegistryObject<MenuType<CrateLockMenu>> CRATE_LOCK_MENU =
            MENUS.register("crate_lock_menu", () -> IForgeMenuType.create(CrateLockMenu::new));
}
