package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.blockentity.GasMaskCrateBlockEntity;
import com.gniloygp5ckraft.ip4.Ip4Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<BlockEntityType<GasMaskCrateBlockEntity>> GAS_MASK_CRATE_BE =
            BLOCK_ENTITIES.register("gas_mask_crate_be",
                    () -> BlockEntityType.Builder.of(
                            GasMaskCrateBlockEntity::new,
                            ModBlocks.CRATE_EMPTY.get(),
                            ModBlocks.CRATE_PBF.get(),
                            ModBlocks.CRATE_GP5.get(),
                            ModBlocks.CRATE_PBF2.get(),
                            ModBlocks.CRATE_GP4U.get(),
                            ModBlocks.CRATE_SHMS.get(),
                            ModBlocks.CRATE_NEREKHTA.get(),
                            ModBlocks.CRATE_RP6.get(),
                            ModBlocks.CRATE_PPM88_GREEN.get(),
                            ModBlocks.CRATE_PPM88_YELLOW.get(),
                            ModBlocks.CRATE_PPM88_WHITE.get(),
                            Ip4Registry.CRATE_IP4.get()
                    ).build(null));
}
