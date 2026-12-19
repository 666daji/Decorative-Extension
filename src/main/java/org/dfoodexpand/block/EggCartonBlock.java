package org.dfoodexpand.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.dfoodexpand.block.entity.EggCartonBlockEntity;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.registry.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/** Eight-slot egg carton. Its content allow-list is provided by TW Core config. */
public class EggCartonBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape NORTH = Block.box(0, 0, 8, 16, 2, 16);
    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 2, 8);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 8, 2, 16);
    private static final VoxelShape WEST = Block.box(8, 0, 0, 16, 2, 16);

    public EggCartonBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) { case NORTH -> NORTH; case SOUTH -> SOUTH; case EAST -> EAST; case WEST -> WEST; default -> NORTH; };
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) level.setBlock(pos, state.setValue(OPEN, !state.getValue(OPEN)), 3);
            level.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, .8F, 1F);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(level.getBlockEntity(pos) instanceof EggCartonBlockEntity carton)) return InteractionResult.PASS;
        if (!state.getValue(OPEN)) {
            if (!level.isClientSide) {
                ItemStack item = new ItemStack(ModItems.EGG_CARTON.get());
                CompoundTag tag = new CompoundTag();
                ContainerHelper.saveAllItems(tag, cartonItems(carton));
                item.getOrCreateTag().put("BlockEntityTag", tag);
                if (!player.getInventory().add(item)) player.drop(item, false);
                level.removeBlock(pos, false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        int slot = slotAt(state.getValue(FACING), hit.getLocation().subtract(Vec3.atLowerCornerOf(pos)));
        if (slot < 0) return InteractionResult.PASS;
        ItemStack existing = carton.getItem(slot);
        ItemStack held = player.getItemInHand(hand);
        if (existing.isEmpty()) {
            if (held.isEmpty() || !ModConfigs.eggCartonContent().allows(held.getItem())) return InteractionResult.PASS;
            if (!level.isClientSide) {
                ItemStack one = held.copy(); one.setCount(1); carton.setItem(slot, one);
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
        } else if (!level.isClientSide) {
            ItemStack taken = carton.removeItemNoUpdate(slot);
            if (!player.getInventory().add(taken)) player.drop(taken, false);
            carton.setChanged();
        }
        level.playSound(player, pos, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, .5F, 1F);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static NonNullList<ItemStack> cartonItems(EggCartonBlockEntity carton) {
        NonNullList<ItemStack> copy = NonNullList.withSize(8, ItemStack.EMPTY);
        for (int i = 0; i < 8; i++) copy.set(i, carton.getItem(i).copy());
        return copy;
    }

    private static int slotAt(Direction facing, Vec3 relative) {
        int gx = (int)(Math.min(relative.x, .9999) * 4);
        int gz = (int)(Math.min(relative.z, .9999) * 4);
        int offset = 2;
        return switch (facing) {
            case SOUTH -> gz < 2 ? gz * 4 + (3 - gx) : -1;
            case NORTH -> gz >= 2 ? (1 - (gz - 2)) * 4 + gx : -1;
            case EAST -> gx < 2 ? gx * 4 + gz : -1;
            case WEST -> gx >= 2 ? (1 - (gx - 2)) * 4 + (3 - gz) : -1;
            default -> -1;
        };
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EggCartonBlockEntity carton && state.getValue(OPEN)) {
            for (int i = 0; i < carton.getContainerSize(); i++) {
                ItemStack stack = carton.getItem(i);
                if (!stack.isEmpty()) Block.popResource(level, pos, stack.copy());
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        if (!state.getValue(OPEN) && builder.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) instanceof EggCartonBlockEntity carton) {
            CompoundTag tag = new CompoundTag();
            ContainerHelper.saveAllItems(tag, cartonItems(carton));
            for (ItemStack drop : drops) drop.getOrCreateTag().put("BlockEntityTag", tag.copy());
        }
        return drops;
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        if (tag == null || !tag.contains("Items")) return;
        NonNullList<ItemStack> contents = NonNullList.withSize(8, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, contents);
        Map<Item, Integer> counts = new HashMap<>();
        for (ItemStack item : contents) if (!item.isEmpty()) counts.merge(item.getItem(), item.getCount(), Integer::sum);
        counts.forEach((item, count) -> tooltip.add(Component.translatable("tooltip.dfoodexpand.egg_carton.content", item.getDescription(), count).withStyle(ChatFormatting.GRAY)));
    }

    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new EggCartonBlockEntity(pos, state); }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(OPEN, false); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, OPEN); }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
}
