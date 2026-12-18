package com.gniloygp5ckraft.music;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModDiscsSystem {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GniloyGp5cKraft.MODID);

    public static final RegistryObject<SoundEvent> SOUND_VESNA = registerSound("record.vesna");
    public static final RegistryObject<SoundEvent> SOUND_OSTANNIY_DEN = registerSound("record.ostanniy_den");
    public static final RegistryObject<SoundEvent> SOUND_SYLUETY = registerSound("record.syluety");
    public static final RegistryObject<SoundEvent> SOUND_V_NEBI = registerSound("record.v_nebi_zabutys");
    public static final RegistryObject<SoundEvent> SOUND_ESTAFETA = registerSound("record.estafeta_strazhdan");
    public static final RegistryObject<SoundEvent> SOUND_PERSHYI_SNIH = registerSound("record.pershyi_snih");

    public static final RegistryObject<Item> DISC_VESNA = registerDisc("disc_vesna", SOUND_VESNA, 5300);
    public static final RegistryObject<Item> DISC_OSTANNIY_DEN = registerDisc("disc_ostanniy_den", SOUND_OSTANNIY_DEN, 3660);
    public static final RegistryObject<Item> DISC_SYLUETY = registerDisc("disc_syluety", SOUND_SYLUETY, 3720);
    public static final RegistryObject<Item> DISC_V_NEBI = registerDisc("disc_v_nebi_zabutys", SOUND_V_NEBI, 2980);
    public static final RegistryObject<Item> DISC_ESTAFETA = registerDisc("disc_estafeta_strazhdan", SOUND_ESTAFETA, 3540);
    public static final RegistryObject<Item> DISC_PERSHYI_SNIH = registerDisc("disc_pershyi_snih", SOUND_PERSHYI_SNIH, 3540);

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(GniloyGp5cKraft.MODID, name)));
    }

    private static RegistryObject<Item> registerDisc(String name, RegistryObject<SoundEvent> sound, int lengthInTicks) {
        return ITEMS.register(name, () -> new RecordItem(14, sound, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), lengthInTicks));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModDiscsSystem::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DISC_VESNA);
            event.accept(DISC_OSTANNIY_DEN);
            event.accept(DISC_SYLUETY);
            event.accept(DISC_V_NEBI);
            event.accept(DISC_ESTAFETA);
            event.accept(DISC_PERSHYI_SNIH);
        }
    }
}
