package com.gniloygp5ckraft.block;

import com.gniloygp5ckraft.blockentity.GasMaskCrateBlockEntity;
import com.gniloygp5ckraft.menu.CrateLockMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public class GasMaskCrateBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D);
    // -1 = пустой, 0 = ПБФ Хомяк, 1 = ГП-5, 2 = ПБФ Хомяк 2, 3 = ГП-4у, 4 = ШМС, 5 = ПМГ Нерехта
    private final int crateType;

    public GasMaskCrateBlock(Properties properties, int crateType) {
        super(properties);
        this.crateType = crateType;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public int getCrateType() {
        return crateType;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GasMaskCrateBlockEntity(pos, state, crateType);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof GasMaskCrateBlockEntity crate)) return InteractionResult.PASS;

        if (!level.isClientSide) {
            if (player.isShiftKeyDown() && crate.isLidOpen()) {
                crate.closeAndLock();
                level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.85F);
                return InteractionResult.SUCCESS;
            }

            if (crate.isLocked()) {
                if (player instanceof ServerPlayer sp) {
                    NetworkHooks.openScreen(sp, new SimpleMenuProvider(
                            (id, inv, p) -> new CrateLockMenu(id, inv, pos),
                            this.getName()
                    ), buf -> buf.writeBlockPos(pos));
                }
                return InteractionResult.SUCCESS;
            }

            if (!crate.isLidOpen()) {
                crate.setLidOpen(true);
                level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.85F);
                return InteractionResult.SUCCESS;
            }

            // Ящик открыт: взаимодействуем со слоями, пергаментной бумагой и книжицей-инструкцией
            if (crate.interactOpenCrate(player)) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
