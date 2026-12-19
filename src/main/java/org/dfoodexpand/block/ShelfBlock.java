package org.dfoodexpand.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.dfoodexpand.block.entity.ShelfBlockEntity;
import org.twcore.api.block.UpPlaceBlock;
import org.twcore.api.block.UpPlaceBlockEntity;

public class ShelfBlock extends UpPlaceBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape NORTH = shelfBox(0,0,0,16,5,8), SOUTH = shelfBox(0,0,8,16,5,16), WEST = shelfBox(0,0,0,8,5,16), EAST = shelfBox(8,0,0,16,5,16);
    private static VoxelShape shelfBox(double a,double b,double c,double d,double e,double f) { return net.minecraft.world.level.block.Block.box(a,b,c,d,e,f); }
    public ShelfBlock(Properties properties) { super(properties); registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)); }
    @Override public VoxelShape getBaseShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) { case NORTH -> NORTH; case SOUTH -> SOUTH; case WEST -> WEST; case EAST -> EAST; default -> Shapes.block(); };
    }
    @Override public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) { return net.minecraft.world.level.block.RenderShape.MODEL; }
    @Override public boolean canFetched(UpPlaceBlockEntity entity, ItemStack stack) {
        ShelfBlockEntity shelf=(ShelfBlockEntity)entity;
        if (entity.isEmpty()) return false;
        if (entity.isFull() && (!shelf.hasEmptyFlowerPot() || !shelf.canInsertFlower(stack))) return true;
        if (shelf.canInsertFlower(stack) && !shelf.hasEmptyFlowerPot()) return true;
        if (shelf.isValidItem(stack) || (shelf.canInsertFlower(stack) && shelf.hasEmptyFlowerPot())) return false;
        return stack.isEmpty() || !shelf.isValidItem(stack);
    }
    @Override public boolean canPlace(UpPlaceBlockEntity entity, ItemStack stack) {
        if (stack.isEmpty()) return false;
        ShelfBlockEntity shelf=(ShelfBlockEntity)entity;
        return shelf.canInsertFlower(stack) ? shelf.hasEmptyFlowerPot() : shelf.isValidItem(stack) && !entity.isFull();
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection()); }
    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) { return !level.getBlockState(pos.relative(state.getValue(FACING))).canBeReplaced(); }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ShelfBlockEntity(pos,state); }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be=level.getBlockEntity(pos);
            if (be instanceof ShelfBlockEntity shelf && !level.isClientSide) {
                for (ItemStack stack : shelf.getDroppedStacks()) net.minecraft.world.level.block.Block.popResource(level,pos,stack);
                shelf.clearContent();
                level.updateNeighbourForOutputSignal(pos,this);
            }
            super.onRemove(state,level,pos,newState,moved);
        }
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) { builder.add(FACING); }
}
