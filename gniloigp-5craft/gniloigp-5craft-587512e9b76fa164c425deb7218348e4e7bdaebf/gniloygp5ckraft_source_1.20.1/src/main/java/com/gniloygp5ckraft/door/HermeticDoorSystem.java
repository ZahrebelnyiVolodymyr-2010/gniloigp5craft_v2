package com.gniloygp5ckraft.door;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.mojang.blaze3d.systems.RenderSystem;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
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

public class HermeticDoorSystem {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GniloyGp5cKraft.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GniloyGp5cKraft.MODID);

    public static final RegistryObject<Block> HERMETIC_DOOR_BLOCK = BLOCKS.register("hermetic_door", HermeticDoorBlock::new);
    public static final RegistryObject<Block> HERMETIC_DOOR_PART = BLOCKS.register("hermetic_door_part", HermeticDoorPartBlock::new);
    public static final RegistryObject<Item> HERMETIC_DOOR_ITEM = ITEMS.register("hermetic_door",
            () -> new BlockItem(HERMETIC_DOOR_BLOCK.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<BlockEntityType<HermeticDoorBlockEntity>> HERMETIC_DOOR_BE = BLOCK_ENTITIES.register(
            "hermetic_door", () -> BlockEntityType.Builder.of(HermeticDoorBlockEntity::new, HERMETIC_DOOR_BLOCK.get()).build(null));

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GniloyGp5cKraft.MODID, "hermetic_door_net"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CHANNEL.registerMessage(0, ValveSpinPacket.class, ValveSpinPacket::encode, ValveSpinPacket::decode, ValveSpinPacket::handle);
        modEventBus.addListener(HermeticDoorSystem::addCreative);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modEventBus.addListener(ClientInit::registerRenderers));
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(HERMETIC_DOOR_ITEM);
        }
    }

    public static boolean isInsideFace(Direction facing, Direction clickedFace) {
        return clickedFace == facing.getOpposite();
    }

    public static BlockPos getPartOffset(Direction facing, int dx, int dy) {
        Direction right = facing.getClockWise();
        return new BlockPos(right.getStepX() * dx, dy, right.getStepZ() * dx);
    }

    public static void handleInteract(Level level, BlockPos masterPos, Direction clickedFace, Player player) {
        BlockState state = level.getBlockState(masterPos);
        if (!(state.getBlock() instanceof HermeticDoorBlock)) return;
        if (!(level.getBlockEntity(masterPos) instanceof HermeticDoorBlockEntity be)) return;

        Direction facing = state.getValue(HermeticDoorBlock.FACING);
        boolean open = state.getValue(HermeticDoorBlock.OPEN);

        if (open) {
            level.setBlock(masterPos, state.setValue(HermeticDoorBlock.OPEN, false), 3);
            be.setUnlocked(false);
            be.setValveTurns(0);
            level.playSound(null, masterPos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.72F);
            return;
        }

        if (isInsideFace(facing, clickedFace)) {
            if (be.isUnlocked()) {
                level.setBlock(masterPos, state.setValue(HermeticDoorBlock.OPEN, true), 3);
                level.playSound(null, masterPos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.68F);
            } else if (level.isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientInit.openValveScreen(masterPos, be.getValveTurns()));
            }
        } else {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§cГермодверь заперта изнутри!"), true);
                level.playSound(null, masterPos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 0.45F);
            }
        }
    }
    public static class HermeticDoorBlock extends BaseEntityBlock {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

        public HermeticDoorBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(6.0F, 1200.0F)
                    .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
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
            Direction facing = ctx.getHorizontalDirection().getOpposite();
            BlockPos pos = ctx.getClickedPos();
            Level level = ctx.getLevel();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos target = pos.offset(getPartOffset(facing, dx, dy));
                    if (!level.getWorldBorder().isWithinBounds(target) || !level.getBlockState(target).canBeReplaced(ctx)) {
                        return null;
                    }
                }
            }
            return this.defaultBlockState().setValue(FACING, facing).setValue(OPEN, false);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
            super.setPlacedBy(level, pos, state, placer, stack);
            if (level.isClientSide) return;
            Direction facing = state.getValue(FACING);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 2; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    BlockPos partPos = pos.offset(getPartOffset(facing, dx, dy));
                    level.setBlock(partPos, HERMETIC_DOOR_PART.get().defaultBlockState()
                            .setValue(FACING, facing)
                            .setValue(HermeticDoorPartBlock.DX, dx + 1)
                            .setValue(HermeticDoorPartBlock.DY, dy), 3);
                }
            }
        }

        @Override
        public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
            if (!state.is(newState.getBlock())) {
                Direction facing = state.getValue(FACING);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        if (dx == 0 && dy == 0) continue;
                        BlockPos partPos = pos.offset(getPartOffset(facing, dx, dy));
                        if (level.getBlockState(partPos).is(HERMETIC_DOOR_PART.get())) {
                            level.removeBlock(partPos, false);
                        }
                    }
                }
                super.onRemove(state, level, pos, newState, isMoving);
            }
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            handleInteract(level, pos, hit.getDirection(), player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return Shapes.block();
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.ENTITYBLOCK_ANIMATED;
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new HermeticDoorBlockEntity(pos, state);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return createTickerHelper(type, HERMETIC_DOOR_BE.get(), HermeticDoorBlockEntity::tick);
        }
    }

    public static class HermeticDoorPartBlock extends Block {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final IntegerProperty DX = IntegerProperty.create("dx", 0, 2);
        public static final IntegerProperty DY = IntegerProperty.create("dy", 0, 2);

        public HermeticDoorPartBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(6.0F, 1200.0F)
                    .sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable());
            this.registerDefaultState(this.stateDefinition.any()
                    .setValue(FACING, Direction.NORTH)
                    .setValue(DX, 1)
                    .setValue(DY, 1));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, DX, DY);
        }

        public static BlockPos getMasterPos(BlockPos pos, BlockState state) {
            Direction facing = state.getValue(FACING);
            int dx = state.getValue(DX) - 1;
            int dy = state.getValue(DY);
            return pos.subtract(getPartOffset(facing, dx, dy));
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            handleInteract(level, getMasterPos(pos, state), hit.getDirection(), player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
            if (!state.is(newState.getBlock())) {
                BlockPos masterPos = getMasterPos(pos, state);
                if (level.getBlockState(masterPos).is(HERMETIC_DOOR_BLOCK.get())) {
                    level.destroyBlock(masterPos, true);
                }
                super.onRemove(state, level, pos, newState, isMoving);
            }
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            BlockPos masterPos = getMasterPos(pos, state);
            BlockState masterState = level.getBlockState(masterPos);
            if (masterState.is(HERMETIC_DOOR_BLOCK.get()) && masterState.getValue(HermeticDoorBlock.OPEN)) {
                return Shapes.empty();
            }
            return Shapes.block();
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            BlockPos masterPos = getMasterPos(pos, state);
            BlockState masterState = level.getBlockState(masterPos);
            if (masterState.is(HERMETIC_DOOR_BLOCK.get()) && masterState.getValue(HermeticDoorBlock.OPEN)) {
                return Shapes.empty();
            }
            return Shapes.block();
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.INVISIBLE;
        }
    }

    public static class HermeticDoorBlockEntity extends BlockEntity {
        private boolean unlocked = false;
        private int valveTurns = 0;
        private float openProgress = 0.0F;
        private float prevOpenProgress = 0.0F;

        public HermeticDoorBlockEntity(BlockPos pos, BlockState state) {
            super(HERMETIC_DOOR_BE.get(), pos, state);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, HermeticDoorBlockEntity be) {
            be.prevOpenProgress = be.openProgress;
            float target = state.getValue(HermeticDoorBlock.OPEN) ? 1.0F : 0.0F;
            if (be.openProgress < target) {
                be.openProgress = Math.min(target, be.openProgress + 0.075F);
            } else if (be.openProgress > target) {
                be.openProgress = Math.max(target, be.openProgress - 0.095F);
            }
        }

        public float getRenderOpen(float partialTicks) {
            return Mth.lerp(partialTicks, prevOpenProgress, openProgress);
        }

        public boolean isUnlocked() { return unlocked; }
        public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; sync(); }
        public int getValveTurns() { return valveTurns; }
        public void setValveTurns(int turns) { this.valveTurns = turns; sync(); }

        public void sync() {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putBoolean("Unlocked", unlocked);
            tag.putInt("ValveTurns", valveTurns);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            unlocked = tag.getBoolean("Unlocked");
            valveTurns = tag.getInt("ValveTurns");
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
public static class ValveSpinPacket {
private final BlockPos pos;
public ValveSpinPacket(BlockPos pos) {
this.pos = pos;
}
public static void encode(ValveSpinPacket pkt, FriendlyByteBuf buf) {
buf.writeBlockPos(pkt.pos);
}
public static ValveSpinPacket decode(FriendlyByteBuf buf) {
return new ValveSpinPacket(buf.readBlockPos());
}
public static void handle(ValveSpinPacket pkt, Supplier<NetworkEvent.Context> ctx) {
ctx.get().enqueueWork(() -> {
ServerPlayer player = ctx.get().getSender();
if (player == null) return;
Level level = player.level();
if (player.distanceToSqr(pkt.pos.getX() + 0.5, pkt.pos.getY() + 1.5, pkt.pos.getZ() + 0.5) > 64.0) return;
if (level.getBlockEntity(pkt.pos) instanceof HermeticDoorBlockEntity be) {
int next = Math.min(6, be.getValveTurns() + 1);
be.setValveTurns(next);
if (next >= 6) {
be.setUnlocked(true);
level.playSound(null, pkt.pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0F, 0.75F);
} else {
level.playSound(null, pkt.pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.85F, 0.8F + next * 0.08F);
}
}
});
ctx.get().setPacketHandled(true);
}
}
      @OnlyIn(Dist.CLIENT)
    public static class ClientInit {
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(HERMETIC_DOOR_BE.get(), HermeticDoorRenderer::new);
        }

        public static void openValveScreen(BlockPos pos, int currentTurns) {
            Minecraft.getInstance().setScreen(new HermeticValveScreen(pos, currentTurns));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class HermeticValveScreen extends Screen {
        private final BlockPos doorPos;
        private int turns;
        private float visualAngle;

        public HermeticValveScreen(BlockPos doorPos, int turns) {
            super(Component.literal("Запорный вентиль гермодвери"));
            this.doorPos = doorPos;
            this.turns = turns;
            this.visualAngle = turns * 60.0F;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            this.renderBackground(g);
            int cx = this.width / 2;
            int cy = this.height / 2;

            float targetAngle = turns * 60.0F;
            visualAngle = Mth.lerp(0.25F, visualAngle, targetAngle);

            g.fill(cx - 115, cy - 115, cx + 115, cy + 115, 0xEE2B2E33);
            g.fill(cx - 110, cy - 110, cx + 110, cy + 110, 0xFF7B8087);
            g.renderOutline(cx - 115, cy - 115, 230, 230, 0xFF181A1D);

            int boltOffset = Math.min(24, turns * 4);
            // Тяги-ригели вверх, вниз, влево и вправо
            g.fill(cx - 8, cy - 106 + boltOffset, cx + 8, cy - 30, 0xFF3E4247);
            g.fill(cx - 8, cy + 30, cx + 8, cy + 106 - boltOffset, 0xFF3E4247);
            g.fill(cx - 106 + boltOffset, cy - 8, cx - 30, cy + 8, 0xFF3E4247);
            g.fill(cx + 30, cy - 8, cx + 106 - boltOffset, cy + 8, 0xFF3E4247);

            // Центральная муфта
            g.fill(cx - 24, cy - 24, cx + 24, cy + 24, 0xFF2B2D30);

            // Красный штурвал (вентиль) с вращением
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(cx, cy, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(visualAngle));

            // 4 спицы вентиля
            g.fill(-48, -6, 48, 6, 0xFF9E1B1B);
            g.fill(-6, -48, 6, 48, 0xFF9E1B1B);
            // Обод штурвала (восьмиугольник из сегментов)
            for (int i = 0; i < 12; i++) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(i * 30.0F));
                g.fill(-14, -54, 14, -44, 0xFFC62828);
                g.fill(-12, -52, 12, -46, 0xFFE53935);
                pose.popPose();
            }
            // Центральная гайка вентиля
            g.fill(-12, -12, 12, 12, 0xFFB71C1C);
            g.fill(-6, -6, 6, 6, 0xFF424242);
            pose.popPose();

            g.drawCenteredString(this.font, "Нажмите на красный вентиль: " + turns + " / 6", cx, cy - 130, 0xFFFFFF);
            if (turns >= 6) {
                g.drawCenteredString(this.font, "§aЗасов отперт! Нажмите ПКМ по двери", cx, cy + 122, 0x55FF55);
            }
            super.render(g, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && turns < 6) {
                int cx = this.width / 2;
                int cy = this.height / 2;
                double dist = Math.hypot(mouseX - cx, mouseY - cy);
                if (dist <= 62.0) {
                    turns++;
                    CHANNEL.sendToServer(new ValveSpinPacket(doorPos));
                    if (turns >= 6) {
                        this.onClose();
                    }
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class HermeticDoorRenderer implements BlockEntityRenderer<HermeticDoorBlockEntity> {
        private static final ResourceLocation WHITE_TEX = new ResourceLocation("minecraft", "textures/misc/white.png");

        public HermeticDoorRenderer(BlockEntityRendererProvider.Context ctx) {
        }

        @Override
        public boolean shouldRenderOffScreen(HermeticDoorBlockEntity be) {
            return true;
        }

        @Override
        public int getViewDistance() {
            return 96;
        }

        @Override
        public void render(HermeticDoorBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            BlockState state = be.getBlockState();
            Direction facing = state.getValue(HermeticDoorBlock.FACING);
            float openAngle = be.getRenderOpen(partialTicks) * 90.0F;
            float valveAngle = be.getValveTurns() * 60.0F;

            pose.pushPose();
            pose.translate(0.5D, 0.0D, 0.5D);
            float rotY = switch (facing) {
                case SOUTH -> 180.0F;
                case WEST -> 90.0F;
                case EAST -> -90.0F;
                default -> 0.0F;
            };
            pose.mulPose(Axis.YP.rotationDegrees(rotY));

            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));

            // 1. Внешняя неподвижная рама проёма 3x3x1 (от X=-1.5 до +1.5, Y=0 до 3.0, Z=-0.5 до +0.5)
            // Массивные петли слева (снаружи)
            drawBox(pose, vc, -1.52F, 0.35F, -0.56F, -1.32F, 0.85F, -0.35F, 0.16F, 0.15F, 0.14F, light);
            drawBox(pose, vc, -1.52F, 2.15F, -0.56F, -1.32F, 2.65F, -0.35F, 0.16F, 0.15F, 0.14F, light);

            // 2. Поворотная створка двери вокруг левой петли (-1.45, 0, -0.45)
            pose.translate(-1.45D, 0.0D, -0.45D);
            pose.mulPose(Axis.YP.rotationDegrees(-openAngle));
            pose.translate(1.45D, 0.0D, 0.45D);

            // Основное тело полотна 3x3x1 (толщина почти целый блок)
            // Наружная коричневая половина (Z от -0.48 до 0.0)
            drawBox(pose, vc, -1.48F, 0.02F, -0.48F, 1.48F, 2.98F, 0.0F, 0.36F, 0.24F, 0.17F, light);
            // Внутренняя светло-серая половина (Z от 0.0 до +0.48)
            drawBox(pose, vc, -1.48F, 0.02F, 0.0F, 1.48F, 2.98F, 0.48F, 0.56F, 0.58F, 0.61F, light);

            // Наружные рёбра жёсткости (коричневая решётка как на 1 фото)
            float[] cols = {-1.48F, -0.52F, 0.44F, 1.40F};
            for (float x : cols) {
                drawBox(pose, vc, x, 0.02F, -0.50F, x + 0.08F, 2.98F, -0.47F, 0.27F, 0.18F, 0.13F, light);
            }
            float[] rows = {0.02F, 0.98F, 1.98F, 2.90F};
            for (float y : rows) {
                drawBox(pose, vc, -1.48F, y, -0.50F, 1.48F, y + 0.08F, -0.47F, 0.27F, 0.18F, 0.13F, light);
            }
            // Болтовые накладки на перекрестиях снаружи
            for (float x : new float[]{-0.55F, 0.41F}) {
                for (float y : new float[]{0.95F, 1.95F}) {
                    drawBox(pose, vc, x, y, -0.515F, x + 0.14F, y + 0.14F, -0.48F, 0.15F, 0.13F, 0.11F, light);
                }
            }
            // Наружный запорный рычаг справа
            drawBox(pose, vc, 1.24F, 1.32F, -0.54F, 1.34F, 1.72F, -0.48F, 0.14F, 0.14F, 0.15F, light);

            // Внутренние рёбра и ригели (серая сторона как на 2 фото)
            for (float x : cols) {
                drawBox(pose, vc, x, 0.02F, 0.47F, x + 0.08F, 2.98F, 0.50F, 0.42F, 0.44F, 0.47F, light);
            }
            for (float y : rows) {
                drawBox(pose, vc, -1.48F, y, 0.47F, 1.48F, y + 0.08F, 0.50F, 0.42F, 0.44F, 0.47F, light);
            }

            // 4 запорные тяги-ригели на внутренней стороне (сдвигаются к центру при повороте вентиля)
            float retract = Math.min(0.24F, be.getValveTurns() * 0.04F);
            drawBox(pose, vc, -0.05F, 1.72F, 0.48F, 0.05F, 2.96F - retract, 0.53F, 0.28F, 0.30F, 0.33F, light);
            drawBox(pose, vc, -0.05F, 0.04F + retract, 0.48F, 0.05F, 1.28F, 0.53F, 0.28F, 0.30F, 0.33F, light);
            drawBox(pose, vc, -1.46F + retract, 1.45F, 0.48F, -0.22F, 1.55F, 0.53F, 0.28F, 0.30F, 0.33F, light);
            drawBox(pose, vc, 0.22F, 1.45F, 0.48F, 1.46F - retract, 1.55F, 0.53F, 0.28F, 0.30F, 0.33F, light);

            // Красный штурвал (вентиль) по центру внутренней стороны (X=0, Y=1.50, Z=0.55)
            pose.pushPose();
            pose.translate(0.0D, 1.50D, 0.55D);
            pose.mulPose(Axis.ZP.rotationDegrees(valveAngle));
            // Крестовина-спицы вентиля
            drawBox(pose, vc, -0.34F, -0.04F, -0.02F, 0.34F, 0.04F, 0.03F, 0.68F, 0.12F, 0.12F, light);
            drawBox(pose, vc, -0.04F, -0.34F, -0.02F, 0.04F, 0.34F, 0.03F, 0.68F, 0.12F, 0.12F, light);
            // Обод штурвала
            drawBox(pose, vc, -0.36F, 0.30F, -0.03F, 0.36F, 0.38F, 0.04F, 0.82F, 0.15F, 0.15F, light);
            drawBox(pose, vc, -0.36F, -0.38F, -0.03F, 0.36F, -0.30F, 0.04F, 0.82F, 0.15F, 0.15F, light);
            drawBox(pose, vc, -0.38F, -0.36F, -0.03F, -0.30F, 0.36F, 0.04F, 0.82F, 0.15F, 0.15F, light);
            drawBox(pose, vc, 0.30F, -0.36F, -0.03F, 0.38F, 0.36F, 0.04F, 0.82F, 0.15F, 0.15F, light);
            // Центральная ступица
            drawBox(pose, vc, -0.09F, -0.09F, -0.05F, 0.09F, 0.09F, 0.06F, 0.55F, 0.10F, 0.10F, light);
            pose.popPose();

            pose.popPose();
        }

        private static void drawBox(PoseStack pose, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, int light) {
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            // Front (Z-)
            quad(vc, m, n, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, 0, 0, -1, r * 0.92F, g * 0.92F, b * 0.92F, light);
            // Back (Z+)
quad(vc, m, n, x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2, 0, 0, 1, r, g, b, light);
// Left (X-)
quad(vc, m, n, x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2, -1, 0, 0, r * 0.85F, g * 0.85F, b * 0.85F, light);
// Right (X+)
quad(vc, m, n, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, 1, 0, 0, r * 0.85F, g * 0.85F, b * 0.85F, light);
// Top (Y+)
quad(vc, m, n, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0, 1, 0, r * 1.05F, g * 1.05F, b * 1.05F, light);
// Bottom (Y-)
quad(vc, m, n, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, 0, -1, 0, r * 0.75F, g * 0.75F, b * 0.75F, light);
}
private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n,
float x1, float y1, float z1, float x2, float y2, float z2,
float x3, float y3, float z3, float x4, float y4, float z4,
float nx, float ny, float nz, float r, float g, float b, int light) {
vc.vertex(m, x1, y1, z1).color(r, g, b, 1.0F).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
vc.vertex(m, x2, y2, z2).color(r, g, b, 1.0F).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
vc.vertex(m, x3, y3, z3).color(r, g, b, 1.0F).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
vc.vertex(m, x4, y4, z4).color(r, g, b, 1.0F).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
}
}
}
