package org.dfoodexpand.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dfood.block.FoodBlock;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.block.entity.HangingHookBlockEntity;
import org.dfoodexpand.registry.ModTags; // 假设转译后的标签类

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class HangingHookBlock extends BaseEntityBlock {
    private static final Set<Item> TWO_BLOCK_SPACE_ITEMS = new HashSet<>();
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape WEST_SHAPE = Block.box(0,10,0,2,16,16);
    private static final VoxelShape NORTH_SHAPE = Block.box(0,10,0,16,16,2);
    private static final VoxelShape EAST_SHAPE = Block.box(14,10,0,16,16,16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0,10,14,16,16,16);

    public HangingHookBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    static {
        TWO_BLOCK_SPACE_ITEMS.add(Items.SALMON);
        TWO_BLOCK_SPACE_ITEMS.add(Items.COOKED_SALMON);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        return switch (direction) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> throw new IllegalStateException("Unexpected direction: " + direction);
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        Vec3 relative = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
        int hitIndex = computeIndex(state.getValue(FACING), relative);

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof HangingHookBlockEntity hookEntity)) {
            return InteractionResult.PASS;
        }

        ItemStack handStack = player.getItemInHand(hand);
        ItemStack hookStack = hookEntity.getItem(hitIndex);

        if (hookStack.isEmpty()) {
            // 挂钩为空，尝试悬挂物品
            if (!handStack.isEmpty() && handStack.is(ModTags.HANGABLE_ITEMS)) { // 假设 ModTags 已转译
                // 检查是否需要两格空间
                if (needsTwoBlockSpace(handStack)) {
                    // 检查下方是否为空气
                    BlockPos belowPos = pos.below();
                    if (!world.getBlockState(belowPos).isAir()) {
                        // 下方不是空气，不能悬挂
                        return InteractionResult.FAIL;
                    }
                }

                // 悬挂一个物品到挂钩上
                ItemStack stackToPlace = handStack.copy();
                stackToPlace.setCount(1);
                hookEntity.setItem(hitIndex, stackToPlace);

                // 从玩家手中移除一个物品
                if (!player.isCreative()) {
                    handStack.shrink(1);
                }

                // 播放放置音效
                world.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.5f, 1.0f);

                hookEntity.setChanged();
                return InteractionResult.SUCCESS;
            }
        } else {
            // 挂钩有物品，取下物品给玩家
            player.getInventory().placeItemBackInInventory(hookStack.copy());
            hookEntity.setItem(hitIndex, ItemStack.EMPTY);

            world.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.5f, 1.0f);

            hookEntity.setChanged();
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    private static int computeIndex(Direction facing, Vec3 relative) {
        double value = switch (facing) {
            case EAST, WEST -> relative.z;
            default -> relative.x;
        };

        if (facing == Direction.WEST || facing == Direction.SOUTH) {
            value = 1.0 - value;
        }

        value = Math.max(0.0, Math.min(1.0, value));
        int index = (int) (value * 4);
        if (index == 4) index = 3;
        return index;
    }

    public static boolean needsTwoBlockSpace(ItemStack stack) {
        return TWO_BLOCK_SPACE_ITEMS.contains(stack.getItem());
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos checkPos = pos.relative(state.getValue(FACING));
        BlockState checkState = world.getBlockState(checkPos);
        return !state.canBeReplaced() && !DFoodUtils.isModFoodBlock(checkState.getBlock());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof HangingHookBlockEntity hookEntity) {
                for (int i = 0; i < hookEntity.getContainerSize(); i++) {
                    ItemStack stack = hookEntity.getItem(i);
                    if (!stack.isEmpty() && needsTwoBlockSpace(stack)) {
                        if (!neighborState.isAir()) {
                            // 掉落物品
                            ItemEntity itemEntity = new ItemEntity((Level) world,
                                    pos.getX(), pos.getY(), pos.getZ(), stack);
                            ((Level) world).addFreshEntity(itemEntity);
                            hookEntity.setItem(i, ItemStack.EMPTY);
                            world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.0f);
                        }
                    }
                }
                hookEntity.setChanged();
            }
        }

        return !state.canSurvive(world, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof Container container) {
                // 手动掉落容器内的物品
                for (int i = 0; i < container.getContainerSize(); i++) {
                    ItemStack stack = container.getItem(i);
                    if (!stack.isEmpty()) {
                        world.addFreshEntity(new ItemEntity(world,
                                pos.getX(), pos.getY(), pos.getZ(), stack));
                    }
                }
                world.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, world, pos, newState, isMoving);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HangingHookBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}