package com.gniloygp5ckraft.registry;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.block.GasMaskCrateBlock;
import com.gniloygp5ckraft.block.HazardEmitterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GniloyGp5cKraft.MODID);

    public static final RegistryObject<Block> INVISIBLE_GAS_CHLORINE = BLOCKS.register("invisible_gas_chlorine",
            () -> new HazardEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(1.0F).sound(SoundType.GLASS).noOcclusion(), 0));
    public static final RegistryObject<Block> INVISIBLE_GAS_TEAR = BLOCKS.register("invisible_gas_tear",
            () -> new HazardEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(1.0F).sound(SoundType.GLASS).noOcclusion(), 1));
    public static final RegistryObject<Block> INVISIBLE_GAS_SARIN = BLOCKS.register("invisible_gas_sarin",
            () -> new HazardEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(1.0F).sound(SoundType.GLASS).noOcclusion(), 2));
    public static final RegistryObject<Block> URANIUM_ORE = BLOCKS.register("uranium_ore",
            () -> new HazardEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.STONE), 3));
    public static final RegistryObject<Block> ENRICHED_URANIUM_BLOCK = BLOCKS.register("enriched_uranium_block",
            () -> new HazardEmitterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SoundType.METAL).lightLevel(s -> 11), 4));

    public static final RegistryObject<Block> CRATE_EMPTY = BLOCKS.register("crate_empty",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), -1));
    public static final RegistryObject<Block> CRATE_PBF = BLOCKS.register("crate_pbf",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 0));
    public static final RegistryObject<Block> CRATE_GP5 = BLOCKS.register("crate_gp5",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 1));
    public static final RegistryObject<Block> CRATE_PBF2 = BLOCKS.register("crate_pbf2",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 2));
    public static final RegistryObject<Block> CRATE_GP4U = BLOCKS.register("crate_gp4u",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 3));
    public static final RegistryObject<Block> CRATE_SHMS = BLOCKS.register("crate_shms",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 4));
    public static final RegistryObject<Block> CRATE_NEREKHTA = BLOCKS.register("crate_nerekhta",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 5));
    public static final RegistryObject<Block> CRATE_RP6 = BLOCKS.register("crate_rp6",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 7));
    public static final RegistryObject<Block> CRATE_PPM88_GREEN = BLOCKS.register("crate_ppm88_green",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 9));
    public static final RegistryObject<Block> CRATE_PPM88_YELLOW = BLOCKS.register("crate_ppm88_yellow",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 10));
    public static final RegistryObject<Block> CRATE_PPM88_WHITE = BLOCKS.register("crate_ppm88_white",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 11));
}
