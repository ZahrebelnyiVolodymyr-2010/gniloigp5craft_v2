package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.effect.ModHazardEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GniloyGp5cKraft.MODID);

    public static final RegistryObject<MobEffect> GAS_POISONING = EFFECTS.register("gas_poisoning",
            () -> new ModHazardEffect(0, 0x55BB44));

    public static final RegistryObject<MobEffect> RADIATION = EFFECTS.register("radiation",
            () -> new ModHazardEffect(1, 0x33EE44));

    public static final RegistryObject<MobEffect> RADIATION_SICKNESS = EFFECTS.register("radiation_sickness",
            () -> new ModHazardEffect(2, 0x88AA22));
}
