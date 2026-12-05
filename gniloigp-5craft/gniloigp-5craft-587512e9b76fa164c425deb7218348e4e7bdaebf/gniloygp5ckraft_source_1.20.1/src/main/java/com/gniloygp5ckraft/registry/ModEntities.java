package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.entity.GasCloudEntity;
import com.gniloygp5ckraft.entity.GasGrenadeProjectile;
import com.gniloygp5ckraft.entity.SuperSusEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<EntityType<GasGrenadeProjectile>> GAS_GRENADE_PROJECTILE =
            ENTITIES.register("gas_grenade_projectile", () -> EntityType.Builder.<GasGrenadeProjectile>of(
                            GasGrenadeProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("gas_grenade_projectile"));

    public static final RegistryObject<EntityType<GasCloudEntity>> GAS_CLOUD =
            ENTITIES.register("gas_cloud", () -> EntityType.Builder.<GasCloudEntity>of(
                            GasCloudEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build("gas_cloud"));

    public static final RegistryObject<EntityType<SuperSusEntity>> SUPER_SUS =
            ENTITIES.register("super_sus", () -> EntityType.Builder.of(
                            SuperSusEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.52F)
                    .clientTrackingRange(10)
                    .build("super_sus"));
}
