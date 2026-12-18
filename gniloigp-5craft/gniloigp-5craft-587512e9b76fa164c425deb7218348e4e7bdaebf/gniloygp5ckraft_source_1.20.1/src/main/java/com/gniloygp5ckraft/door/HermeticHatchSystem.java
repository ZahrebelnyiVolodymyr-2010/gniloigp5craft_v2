package com.gniloygp5ckraft.door;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.function.Supplier;

public class HermeticHatchSystem {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<Block> HERMETIC_HATCH_BLOCK = BLOCKS.register("hermetic_hatch", HermeticHatchBlock::new);
    public static final RegistryObject<Item> HERMETIC_HATCH_ITEM = ITEMS.register("hermetic_hatch",
            () -> new BlockItem(HERMETIC_HATCH_BLOCK.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<BlockEntityType<HermeticHatchBlockEntity>> HERMETIC_HATCH_BE = BLOCK_ENTITIES.register(
            "hermetic_hatch", () -> BlockEntityType.Builder.of(HermeticHatchBlockEntity::new, HERMETIC_HATCH_BLOCK.get()).build(null));

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GniloyGp5cKraft.MODID, "hermetic_hatch_net"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CHANNEL.registerMessage(0, HatchLeverPacket.class, HatchLeverPacket::encode, HatchLeverPacket::decode, HatchLeverPacket::handle);
        modEventBus.addListener(HermeticHatchSystem::addCreative);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modEventBus.addListener(ClientInit::registerRenderers));
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(HERMETIC_HATCH_ITEM);
        }
    }

    public static class HermeticHatchBlock extends BaseEntityBlock {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

        public HermeticHatchBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(-1.0F, 3600000.0F)
                    .sound(SoundType.NETHERITE_BLOCK).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
            this.registerDefaultState(this.stateDefinition.any()
                    .setValue(FACING, Direction.NORTH)
                    .setValue(OPEN, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, OPEN);
        }

        @Nullable
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState()
                    .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                    .setValue(OPEN, false);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!(level.getBlockEntity(pos) instanceof HermeticHatchBlockEntity be)) return InteractionResult.PASS;

            if (state.getValue(OPEN)) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(OPEN, false), 3);
                    be.setLevers(0.0F, 0.0F);
                    level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.72F);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (level.isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientInit.openHatchScreen(pos, be.getLeftLever(), be.getRightLever()));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return state.getValue(OPEN) ? Block.box(0, 0, 0, 16, 4, 16) : Shapes.block();
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.ENTITYBLOCK_ANIMATED;
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new HermeticHatchBlockEntity(pos, state);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return createTickerHelper(type, HERMETIC_HATCH_BE.get(), HermeticHatchBlockEntity::tick);
        }
    }

    public static class HermeticHatchBlockEntity extends BlockEntity {
        private float leftLever = 0.0F;
        private float rightLever = 0.0F;
        private float openProgress = 0.0F;
        private float prevOpenProgress = 0.0F;

        public HermeticHatchBlockEntity(BlockPos pos, BlockState state) {
            super(HERMETIC_HATCH_BE.get(), pos, state);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, HermeticHatchBlockEntity be) {
            be.prevOpenProgress = be.openProgress;
            float target = state.getValue(HermeticHatchBlock.OPEN) ? 1.0F : 0.0F;
            if (be.openProgress < target) {
                be.openProgress = Math.min(target, be.openProgress + 0.085F);
            } else if (be.openProgress > target) {
                be.openProgress = Math.max(target, be.openProgress - 0.10F);
            }
        }

        public float getRenderOpen(float partialTicks) {
            return Mth.lerp(partialTicks, prevOpenProgress, openProgress);
        }

  public float getLeftLever() { return leftLever; }
public float getRightLever() { return rightLever; }
public void setLevers(float left, float right) {
this.leftLever = Mth.clamp(left, 0.0F, 1.0F);
this.rightLever = Mth.clamp(right, 0.0F, 1.0F);
setChanged();
if (level != null && !level.isClientSide) {
level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
}
}
@Override
protected void saveAdditional(CompoundTag tag) {
super.saveAdditional(tag);
tag.putFloat("LeftLever", leftLever);
tag.putFloat("RightLever", rightLever);
}
@Override
public void load(CompoundTag tag) {
super.load(tag);
leftLever = tag.getFloat("LeftLever");
rightLever = tag.getFloat("RightLever");
}
@Override
public CompoundTag getUpdateTag() {
CompoundTag tag = new CompoundTag();
saveAdditional(tag);
return tag;
}
@Nullable
@Override
public Packet getUpdatePacket() {
return ClientboundBlockEntityDataPacket.create(this);
}
}
public static class HatchLeverPacket {
private final BlockPos pos;
private final float left;
private final float right;
public HatchLeverPacket(BlockPos pos, float left, float right) {
this.pos = pos;
this.left = left;
this.right = right;
}
public static void encode(HatchLeverPacket pkt, FriendlyByteBuf buf) {
buf.writeBlockPos(pkt.pos);
buf.writeFloat(pkt.left);
buf.writeFloat(pkt.right);
}
public static HatchLeverPacket decode(FriendlyByteBuf buf) {
return new HatchLeverPacket(buf.readBlockPos(), buf.readFloat(), buf.readFloat());
}
public static void handle(HatchLeverPacket pkt, Supplier<NetworkEvent.Context> ctx) {
ctx.get().enqueueWork(() -> {
ServerPlayer player = ctx.get().getSender();
if (player == null) return;
Level level = player.level();
if (player.distanceToSqr(pkt.pos.getX() + 0.5, pkt.pos.getY() + 0.5, pkt.pos.getZ() + 0.5) > 64.0) return;
if (level.getBlockEntity(pkt.pos) instanceof HermeticHatchBlockEntity be) {
be.setLevers(pkt.left, pkt.right);
BlockState state = level.getBlockState(pkt.pos);
if (pkt.left >= 0.95F && pkt.right >= 0.95F && state.is(HERMETIC_HATCH_BLOCK.get()) && !state.getValue(HermeticHatchBlock.OPEN)) {
level.setBlock(pkt.pos, state.setValue(HermeticHatchBlock.OPEN, true), 3);
level.playSound(null, pkt.pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.72F);
} else {
level.playSound(null, pkt.pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.8F, 0.85F);
}
}
});
ctx.get().setPacketHandled(true);
}
}

