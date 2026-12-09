package com.gniloygp5ckraft.ip4;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.block.GasMaskCrateBlock;
import com.gniloygp5ckraft.item.ManualBookItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class Ip4Registry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<Block> BAG_IP4_BLOCK = BLOCKS.register("bag_ip4_block",
            () -> new Ip4BagBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0F).sound(SoundType.WOOL).noOcclusion()));

    public static final RegistryObject<Block> CRATE_IP4 = BLOCKS.register("crate_ip4",
            () -> new GasMaskCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), 12));

    public static final RegistryObject<BlockEntityType<Ip4BagBlockEntity>> IP4_BAG_BE = BLOCK_ENTITIES.register("ip4_bag_be",
            () -> BlockEntityType.Builder.of(Ip4BagBlockEntity::new, BAG_IP4_BLOCK.get()).build(null));

    public static final RegistryObject<Item> IP4_MASK = ITEMS.register("ip4",
            () -> new Ip4MaskArmorItem(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1), false));

    public static final RegistryObject<Item> IP4_MASK_OZK = ITEMS.register("ip4_ozk",
            () -> new Ip4MaskArmorItem(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1), true));

    public static final RegistryObject<Item> BAG_IP4 = ITEMS.register("bag_ip4",
            () -> new Ip4BagArmorItem(BAG_IP4_BLOCK.get(), ArmorMaterials.LEATHER, ArmorItem.Type.CHESTPLATE, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MANUAL_IP4 = ITEMS.register("manual_ip4",
            () -> new ManualBookItem(new Item.Properties(), 9));

    public static final RegistryObject<Item> CRATE_IP4_ITEM = ITEMS.register("crate_ip4",
            () -> new BlockItem(CRATE_IP4.get(), new Item.Properties()));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(Ip4Registry::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(IP4_MASK);
            event.accept(IP4_MASK_OZK);
            event.accept(BAG_IP4);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(Ip4BagArmorItem.createFullBag());
            event.accept(MANUAL_IP4);
            event.accept(CRATE_IP4_ITEM);
        }
    }
}

