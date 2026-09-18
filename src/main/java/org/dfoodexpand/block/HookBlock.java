package org.dfoodexpand.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dfoodexpand.block.entity.HookBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public class HookBlock extends BaseEntityBlock {
    private static final Set<Item> TWO_BLOCK_SPACE_ITEMS = new HashSet<>();
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty HAS_CHAIN = BooleanProperty.create("has_chain");
    protected static final VoxelShape SHAPE = Block.box(6.5, 8.0, 6.5, 9.5, 16.0, 9.5);
    protected static final VoxelShape SHAPE_MORE = Block.box(6.5, 6.0, 6.5, 9.5, 16.0, 9.5);

    static {
        addAllowedItem(Items.BEEF);
        addAllowedItem(Items.COOKED_BEEF);
        addAllowedItem(Items.PORKCHOP);
        addAllowedItem(Items.COOKED_PORKCHOP);
        addAllowedItem(Items.MUTTON);
        addAllowedItem(Items.COOKED_MUTTON);
        addAllowedItem(Items.COD);
        addAllowedItem(Items.COOKED_COD);
        addAllowedItem(Items.SALMON);
        addAllowedItem(Items.COOKED_SALMON);
        addAllowedItem(Items.TROPICAL_FISH);
    }

    public static void addAllowedItem(Item item) {
        TWO_BLOCK_SPACE_ITEMS.add(item);
    }

    public HookBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        if (state.is(Blocks.CHAIN) && state.getValue(ChainBlock.AXIS).isVertical()) {
            return false;
        }

        return !world.getBlockState(pos.above()).canBeReplaced();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return state.getValue(HAS_CHAIN)? SHAPE_MORE : SHAPE;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        return !state.canSurvive(world, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof Container container) {
                net.minecraft.world.Containers.dropContents(world, pos, container);
                world.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, world, pos, newState, isMoving);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof HookBlockEntity hookEntity))
            return InteractionResult.PASS;

        ItemStack handStack = player.getItemInHand(hand);

        if (!hookEntity.isEmpty()) {
            // 钩子非空：取出物品
            hookEntity.removeItemNoUpdate(0);
            // 从玩家手中移除一个物品（原逻辑如此，可能需要调整）
            if (!player.isCreative()) {
                handStack.shrink(1);
            }
            // 播放放置音效（原逻辑如此）
            world.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.5f, 1.0f);
            return InteractionResult.SUCCESS;
        } else {
            // 钩子为空
            if (!handStack.isEmpty() && TWO_BLOCK_SPACE_ITEMS.contains(handStack.getItem())) {
                ItemStack toPlace = handStack.copy();
                toPlace.setCount(1);
                hookEntity.setItem(0, toPlace);
                handStack.shrink(1);
                // 播放取下音效
                world.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.5f, 1.0f);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HookBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection())
                .setValue(HAS_CHAIN, !ctx.getLevel().getBlockState(ctx.getClickedPos().above()).is(Blocks.CHAIN));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_CHAIN);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.DESTROY;
    }
}