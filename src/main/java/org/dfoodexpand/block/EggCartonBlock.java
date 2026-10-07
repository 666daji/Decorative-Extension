package org.dfoodexpand.block;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.dfoodexpand.block.entity.EggCartonBlockEntity;
import org.dfoodexpand.config.ModConfigs;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * 鸡蛋盒方块。
 * <p>
 * 盒盖可开关：盖着时可整盒取下并保留内容，打开时可逐格取放物品。可放物品清单由
 * {@link org.dfoodexpand.config.EggCartonContentConfig} 决定；物品放进盒中之后的摆放由
 * 客户端的 {@code EggCartonRenderConfig} 决定。
 * </p>
 */
public class EggCartonBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = Properties.OPEN;

    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(0, 0, 0, 16, 2, 8);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(0, 0, 8, 16, 2, 16);
    private static final VoxelShape SHAPE_EAST = Block.createCuboidShape(0, 0, 0, 8, 2, 16);
    private static final VoxelShape SHAPE_WEST = Block.createCuboidShape(8, 0, 0, 16, 2, 16);

    public EggCartonBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(OPEN, false));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;
            case EAST  -> SHAPE_EAST;
            default -> throw new IllegalStateException("Unexpected direction: " + state.get(FACING));
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack handStack = player.getStackInHand(hand);

        // 直接开关盖子
        if (player.isSneaking()) {
            return toggleCover(state, world, pos) ? ActionResult.SUCCESS : ActionResult.PASS;
        }

        if (world.getBlockEntity(pos) instanceof EggCartonBlockEntity eggEntity) {
            // 直接取下
            if (!state.get(OPEN)) {
                ItemStack stack = new ItemStack(asItem());
                stack.setSubNbt("BlockEntityTag", eggEntity.createNbt());
                player.giveItemStack(stack);

                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                return ActionResult.SUCCESS;
            }

            // 尝试存取出
            int index = computeIndex(state.get(FACING), hit.getPos().subtract(Vec3d.of(pos)));
            if (index >= 0) {
                ItemStack slotStack = eggEntity.getStack(index);

                if (slotStack.isEmpty()) {
                    if (ModConfigs.eggCartonContent().allows(handStack.getItem())) {
                        if (!world.isClient) {
                            ItemStack toPlace = handStack.copy();
                            toPlace.setCount(1);
                            eggEntity.setStack(index, toPlace);
                            if (!player.isCreative()) handStack.decrement(1);
                            eggEntity.markDirty();
                        }
                        world.playSound(null, pos, SoundEvents.ENTITY_CHICKEN_EGG, SoundCategory.BLOCKS, 0.5f, 1.0f);
                        return ActionResult.SUCCESS;
                    }
                } else {
                    if (!world.isClient) {
                        ItemStack taken = slotStack.copy();
                        eggEntity.setStack(index, ItemStack.EMPTY);
                        player.getInventory().offerOrDrop(taken);
                        eggEntity.markDirty();
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_CHICKEN_EGG, SoundCategory.BLOCKS, 0.5f, 1.0f);
                    return ActionResult.SUCCESS;
                }
            }
        }

        return ActionResult.SUCCESS;
    }

    /** 切换盖子状态 */
    private boolean toggleCover(BlockState state, World world, BlockPos pos) {
        boolean isOpen = state.get(OPEN);
        // 原阻挡逻辑已删除，现在总是允许切换
        if (!world.isClient) {
            world.setBlockState(pos, state.with(OPEN, !isOpen), Block.NOTIFY_ALL);
        }
        world.playSound(null, pos, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 0.8f, 1.0f);
        return true;
    }

    private static int computeIndex(Direction facing, Vec3d relative) {
        final int GRID = 4;
        final int SHORT = 2;
        final int OFFSET = GRID - SHORT;

        double rx = Math.min(relative.x, 0.9999);
        double rz = Math.min(relative.z, 0.9999);
        int gx = (int)(rx * GRID);
        int gz = (int)(rz * GRID);

        switch (facing) {
            case SOUTH:
                if (gz >= SHORT || gx < 0 || gx >= GRID) return -1;
                return gz * GRID + (GRID - 1 - gx);
            case NORTH:
                if (gz < OFFSET || gx < 0 || gx >= GRID) return -1;
                int row = gz - OFFSET;
                return (1 - row) * GRID + gx;
            case EAST:
                if (gx >= SHORT || gz < 0 || gz >= GRID) return -1;
                return gx * GRID + gz;
            case WEST:
                if (gx < OFFSET || gz < 0 || gz >= GRID) return -1;
                int col = gx - OFFSET;
                return (1 - col) * GRID + (GRID - 1 - gz);
            default:
                return -1;
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof EggCartonBlockEntity eggEntity) {
                if (state.get(OPEN)) {
                    // 打开时散射库存物品
                    ItemScatterer.spawn(world, pos, eggEntity);
                    world.updateComparators(pos, this);
                }
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        List<ItemStack> drops = super.getDroppedStacks(state, builder);
        if (!state.get(OPEN)) {
            BlockEntity be = builder.get(LootContextParameters.BLOCK_ENTITY);
            if (be instanceof EggCartonBlockEntity eggEntity) {
                // 将库存写入掉落物
                NbtCompound nbt = eggEntity.createNbt();
                drops.forEach(itemStack -> itemStack.setSubNbt("BlockEntityTag", nbt));
            }
        }
        return drops;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable BlockView world, List<Text> tooltip, TooltipContext options) {
        super.appendTooltip(stack, world, tooltip, options);
        NbtCompound blockEntityTag = stack.getSubNbt("BlockEntityTag");
        if (blockEntityTag != null && blockEntityTag.contains("Items")) {
            DefaultedList<ItemStack> inventory = DefaultedList.ofSize(8, ItemStack.EMPTY);
            Inventories.readNbt(blockEntityTag, inventory);
            Map<Item, Integer> counts = new HashMap<>();
            for (ItemStack invStack : inventory) {
                if (!invStack.isEmpty()) {
                    counts.merge(invStack.getItem(), invStack.getCount(), Integer::sum);
                }
            }
            for (Map.Entry<Item, Integer> entry : counts.entrySet()) {
                tooltip.add(Text.translatable("tooltip.dfoodexpand.egg_carton.content",
                        entry.getKey().getName(), entry.getValue()).formatted(Formatting.GRAY));
            }
        }
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new EggCartonBlockEntity(pos, state);
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing()).with(OPEN, false);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }
}