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

        private static final VoxelShape CLOSED_NORTH = Block.box(0, 0, 0, 16, 16, 3);
        private static final VoxelShape CLOSED_SOUTH = Block.box(0, 0, 13, 16, 16, 16);
        private static final VoxelShape CLOSED_WEST = Block.box(0, 0, 0, 3, 16, 16);
        private static final VoxelShape CLOSED_EAST = Block.box(13, 0, 0, 16, 16, 16);

        private static final VoxelShape OPEN_NORTH = Block.box(13, 0, -13, 16, 16, 3);
        private static final VoxelShape OPEN_SOUTH = Block.box(0, 0, 13, 3, 16, 29);
        private static final VoxelShape OPEN_WEST = Block.box(-13, 0, 0, 3, 16, 3);
        private static final VoxelShape OPEN_EAST = Block.box(13, 0, 13, 29, 16, 16);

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

        private VoxelShape getHatchShape(BlockState state) {
            boolean open = state.getValue(OPEN);
            return switch (state.getValue(FACING)) {
                case SOUTH -> open ? OPEN_SOUTH : CLOSED_SOUTH;
                case WEST -> open ? OPEN_WEST : CLOSED_WEST;
                case EAST -> open ? OPEN_EAST : CLOSED_EAST;
                default -> open ? OPEN_NORTH : CLOSED_NORTH;
            };
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return getHatchShape(state);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return getHatchShape(state);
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
}
}
});
ctx.get().setPacketHandled(true);
}
}
        @OnlyIn(Dist.CLIENT)
    public static class ClientInit {
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(HERMETIC_HATCH_BE.get(), HermeticHatchRenderer::new);
        }

        public static void openHatchScreen(BlockPos pos, float left, float right) {
            Minecraft.getInstance().setScreen(new HermeticHatchScreen(pos, left, right));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class HermeticHatchScreen extends Screen {
        private final BlockPos hatchPos;
        private float leftLever;
        private float rightLever;
        private int dragging = 0;

        public HermeticHatchScreen(BlockPos hatchPos, float leftLever, float rightLever) {
            super(Component.literal("Запорные рычаги гермолюка"));
            this.hatchPos = hatchPos;
            this.leftLever = leftLever;
            this.rightLever = rightLever;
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

            g.fill(cx - 116, cy - 116, cx + 116, cy + 116, 0xFF9AA0A8);
            g.fill(cx - 106, cy - 106, cx + 106, cy + 106, 0xFFECEFF3);
            g.renderOutline(cx - 116, cy - 116, 232, 232, 0xFF23272D);
            g.renderOutline(cx - 106, cy - 106, 212, 212, 0xFFB0B6BF);

            g.fill(cx - 106, cy - 14, cx + 106, cy + 14, 0xFFD6DCE3);
            g.renderOutline(cx - 106, cy - 14, 212, 28, 0xFF9AA0A8);

            g.fill(cx + 104, cy - 72, cx + 120, cy - 46, 0xFF7B818A);
            g.fill(cx + 104, cy + 46, cx + 120, cy + 72, 0xFF7B818A);

            g.drawCenteredString(this.font, "§aОткрыть", cx - 64, cy - 82, 0x2E7D32);
            g.drawCenteredString(this.font, "§cЗакрыть", cx - 64, cy + 72, 0xC62828);
            g.drawCenteredString(this.font, "§aОткрыть", cx + 64, cy - 82, 0x2E7D32);
            g.drawCenteredString(this.font, "§cЗакрыть", cx + 64, cy + 72, 0xC62828);

            drawLever(g, cx - 64, cy, leftLever);
            drawLever(g, cx + 64, cy, rightLever);

            g.drawCenteredString(this.font, "Зажмите ЛКМ и потяните обе красные ручки ВВЕРХ", cx, cy - 132, 0xFFFFFF);
            super.render(g, mouseX, mouseY, partialTick);
        }

        private void drawLever(GuiGraphics g, int px, int py, float progress) {
            g.fill(px - 14, py - 14, px + 14, py + 14, 0xFFB8C0CA);
            g.renderOutline(px - 14, py - 14, 28, 28, 0xFF6B727C);

            float angle = Mth.lerp(progress, 0.0F, 180.0F);
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(px, py, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(angle));
            g.fill(-6, 0, 6, 58, 0xFFB71C1C);
            g.fill(-4, 2, 4, 56, 0xFFE53935);
            g.fill(-7, 46, 7, 60, 0xFF8E0000);
            pose.popPose();
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0) {
                int cx = this.width / 2;
                int cy = this.height / 2;
                int ly = (int) Mth.lerp(leftLever, cy + 42, cy - 42);
                int ry = (int) Mth.lerp(rightLever, cy + 42, cy - 42);
                if (Math.hypot(mouseX - (cx - 64), mouseY - ly) <= 28.0) {
                    dragging = 1;
                    return true;
                }
                if (Math.hypot(mouseX - (cx + 64), mouseY - ry) <= 28.0) {
                    dragging = 2;
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            if (button == 0 && dragging != 0) {
                int cy = this.height / 2;
                float newVal = Mth.clamp((float) ((cy + 48.0 - mouseY) / 96.0), 0.0F, 1.0F);
                if (dragging == 1) {
                    leftLever = newVal;
                } else if (dragging == 2) {
                    rightLever = newVal;
                }
                CHANNEL.sendToServer(new HatchLeverPacket(hatchPos, leftLever, rightLever));
                if (leftLever >= 0.95F && rightLever >= 0.95F) {
                    dragging = 0;
                    this.onClose();
                }
                return true;
            }
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (button == 0 && dragging != 0) {
                dragging = 0;
                CHANNEL.sendToServer(new HatchLeverPacket(hatchPos, leftLever, rightLever));
                return true;
            }
            return super.mouseReleased(mouseX, mouseY, button);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class HermeticHatchRenderer implements BlockEntityRenderer<HermeticHatchBlockEntity> {
        private static final ResourceLocation WHITE_TEX = new ResourceLocation("minecraft", "textures/misc/white.png");

        public HermeticHatchRenderer(BlockEntityRendererProvider.Context ctx) {
        }

        @Override
        public boolean shouldRenderOffScreen(HermeticHatchBlockEntity be) {
            return true;
        }

        @Override
        public void render(HermeticHatchBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            BlockState state = be.getBlockState();
            Direction facing = state.getValue(HermeticHatchBlock.FACING);
            float openAngle = be.getRenderOpen(partialTicks) * 90.0F;
            float leftAngle = Mth.lerp(be.getLeftLever(), 0.0F, 180.0F);
            float rightAngle = Mth.lerp(be.getRightLever(), 0.0F, 180.0F);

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

            // Тонкая внешняя рама у наружного края блока (Z от -0.50 до -0.31)
            drawBox(pose, vc, -0.50F, 0.00F, -0.50F, 0.50F, 0.07F, -0.31F, 0.82F, 0.84F, 0.87F, light);
            drawBox(pose, vc, -0.50F, 0.93F, -0.50F, 0.50F, 1.00F, -0.31F, 0.82F, 0.84F, 0.87F, light);
            drawBox(pose, vc, -0.50F, 0.07F, -0.50F, -0.43F, 0.93F, -0.31F, 0.82F, 0.84F, 0.87F, light);
            drawBox(pose, vc, 0.43F, 0.07F, -0.50F, 0.50F, 0.93F, -0.31F, 0.82F, 0.84F, 0.87F, light);

            // Петли справа снаружи (X = +0.46, Z = -0.50)
            drawBox(pose, vc, 0.44F, 0.18F, -0.54F, 0.52F, 0.34F, -0.44F, 0.65F, 0.68F, 0.72F, light);
            drawBox(pose, vc, 0.44F, 0.66F, -0.54F, 0.52F, 0.82F, -0.44F, 0.65F, 0.68F, 0.72F, light);

            // Защёлка слева (X = -0.52)
            drawBox(pose, vc, -0.53F, 0.44F, -0.48F, -0.48F, 0.56F, -0.36F, 0.25F, 0.27F, 0.30F, light);

            // Поворотная тонкая дверца распахивается НАРУЖУ на 90° вокруг правой петли (+0.46, 0, -0.48)
            pose.translate(0.46D, 0.0D, -0.48D);
            pose.mulPose(Axis.YP.rotationDegrees(-openAngle));
            pose.translate(-0.46D, 0.0D, 0.48D);

            // Тонкое белое стальное полотно (толщина ~3 пикселя: Z от -0.48 до -0.33)
            drawBox(pose, vc, -0.43F, 0.07F, -0.48F, 0.43F, 0.93F, -0.33F, 0.93F, 0.95F, 0.97F, light);

            // Горизонтальная поперечина с обеих сторон полотна
            drawBox(pose, vc, -0.43F, 0.43F, -0.50F, 0.43F, 0.57F, -0.48F, 0.84F, 0.86F, 0.89F, light);
            drawBox(pose, vc, -0.43F, 0.43F, -0.33F, 0.43F, 0.57F, -0.31F, 0.84F, 0.86F, 0.89F, light);

            // 4 красных рычага с обеих сторон тонкой дверцы
            renderLever3D(pose, vc, -0.26F, 0.50F, -0.505F, -1.0F, leftAngle, light);
            renderLever3D(pose, vc, 0.26F, 0.50F, -0.505F, -1.0F, rightAngle, light);
            renderLever3D(pose, vc, -0.26F, 0.50F, -0.305F, 1.0F, leftAngle, light);
            renderLever3D(pose, vc, 0.26F, 0.50F, -0.305F, 1.0F, rightAngle, light);

            pose.popPose();
        }

        private static void renderLever3D(PoseStack pose, VertexConsumer vc, float x, float y, float z, float dirZ, float angleDeg, int light) {
            pose.pushPose();
            pose.translate(x, y, z);
            drawBox(pose, vc, -0.055F, -0.055F, -0.02F, 0.055F, 0.055F, 0.02F, 0.78F, 0.80F, 0.84F, light);
            pose.mulPose(Axis.ZP.rotationDegrees(angleDeg));
            float z1 = dirZ < 0 ? -0.04F : 0.01F;
            float z2 = dirZ < 0 ? -0.01F : 0.04F;
            drawBox(pose, vc, -0.025F, -0.32F, z1, 0.025F, 0.02F, z2, 0.88F, 0.14F, 0.14F, light);
            pose.popPose();
        }

        private static void drawBox(PoseStack pose, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, int light) {
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            quad(vc, m, n, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, 0, 0, -1, r * 0.94F, g * 0.94F, b * 0.94F, light);
            quad(vc, m, n, x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2, 0, 0, 1, r, g, b, light);
            quad(vc, m, n, x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2, -1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, light);
            quad(vc, m, n, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, 1, 0, 0, r * 0.88F, g * 0.88F, b * 0.88F, light);
quad(vc, m, n, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0, 1, 0, r * 1.04F, g * 1.04F, b * 1.04F, light);
quad(vc, m, n, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, 0, -1, 0, r * 0.80F, g * 0.80F, b * 0.80F, light);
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

