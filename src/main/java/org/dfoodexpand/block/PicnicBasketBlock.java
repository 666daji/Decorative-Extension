package org.dfoodexpand.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.block.entity.PicnicBasketBlockEntity;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.registry.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class PicnicBasketBlock extends BaseEntityBlock implements HaveClickInteractBlock {
    private static final Map<WoolCarpetBlock, PicnicBasketBlock> ALL = new HashMap<>();
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty IS_OPEN = BooleanProperty.create("is_open");
    public static final VoxelShape Y_SHAPE = Block.box(2, 0, 0, 14, 7, 16);
    public static final VoxelShape X_SHAPE = Block.box(0, 0, 2, 16, 7, 14);

    public final @Nullable WoolCarpetBlock dyedCarpet;

    public PicnicBasketBlock(Properties properties, @Nullable WoolCarpetBlock dyedCarpet) {
        super(properties);
        this.dyedCarpet = dyedCarpet;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(IS_OPEN, false));
        ALL.put(dyedCarpet, this);
    }

    public static PicnicBasketBlock[] getAll() {
        return ALL.values().toArray(new PicnicBasketBlock[0]);
    }

    public static BlockState getTargetState(WoolCarpetBlock dyedCarpetBlock) {
        return ALL.get(dyedCarpetBlock).defaultBlockState();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return facing.getAxis() == Direction.Axis.X ? X_SHAPE : Y_SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockEntity entity = world.getBlockEntity(pos);
        ItemStack stack = player.getItemInHand(hand);
        boolean current = state.getValue(IS_OPEN);

        if (!(entity instanceof PicnicBasketBlockEntity blockEntity)) {
            return InteractionResult.PASS;
        }

        // 尝试裹染色地毯
        BlockState stackBlock = DFoodUtils.getBlockStateFromItem(stack.getItem());
        if (stackBlock != null && stackBlock.getBlock() instanceof WoolCarpetBlock dyedCarpetBlock && current && dyedCarpet == null) {
            BlockState newState = getTargetState(dyedCarpetBlock)
                    .setValue(FACING, state.getValue(FACING))
                    .setValue(IS_OPEN, true);
            CompoundTag nbt = blockEntity.saveWithoutMetadata();

            world.setBlockAndUpdate(pos, newState);
            world.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.5f, 1.0f);
            Objects.requireNonNull(world.getBlockEntity(pos)).load(nbt);

            if (!player.isCreative()) {
                stack.shrink(1);
                player.setItemInHand(hand, stack);
            }
            return InteractionResult.SUCCESS;
        }

        ItemStack basketStack = blockEntity.getItem(0);
        int maxCount = ModConfigs.picnicBasketContent().maxCount(stack.getItem());

        // 放入物品
        boolean canInsert = maxCount > 0 &&
                (basketStack.isEmpty() ||
                        (ItemStack.isSameItemSameTags(basketStack, stack) && basketStack.getCount() < maxCount));
        if (canInsert && current) {
            if (basketStack.isEmpty()) {
                ItemStack toPlace = stack.copy();
                toPlace.setCount(1);
                blockEntity.setItem(0, toPlace);
            } else {
                basketStack.grow(1);
            }
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            world.playSound(null, pos, getSound(stack), SoundSource.BLOCKS, 0.3f, 1.0f);
            blockEntity.setChanged();
            return InteractionResult.SUCCESS;
        }

        // 取出物品
        if (!basketStack.isEmpty() && current) {
            ItemStack extracted = blockEntity.removeItem(0, 1);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                world.playSound(null, pos, getSound(stack), SoundSource.BLOCKS, 0.3f, 0.8f);
                blockEntity.setChanged();
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onClickBlock(BlockState state, ServerLevel world, BlockPos pos, ServerPlayer player, InteractionHand hand, Direction direction) {
        BlockEntity entity = world.getBlockEntity(pos);
        boolean current = state.getValue(IS_OPEN);

        if (!(entity instanceof PicnicBasketBlockEntity blockEntity)) {
            return;
        }

        if (player.isShiftKeyDown() && state.getBlock() instanceof PicnicBasketBlock block && block.dyedCarpet != null && current) {
            // 下蹲时尝试取下染色地毯
            BlockState newState = ModBlocks.PICNIC_BASKET.get().defaultBlockState()
                    .setValue(FACING, state.getValue(FACING))
                    .setValue(IS_OPEN, true);
            CompoundTag nbt = blockEntity.saveWithoutMetadata();

            world.setBlockAndUpdate(pos, newState);
            world.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.5f, 1.0f);
            Objects.requireNonNull(world.getBlockEntity(pos)).load(nbt);

            // 掉落染色地毯
            world.addFreshEntity(new ItemEntity(world,
                    pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(block.dyedCarpet.asItem())));
        } else {
            // 操作盖子
            world.setBlockAndUpdate(pos, state.setValue(IS_OPEN, !current));
            world.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.5f, 1.0f);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state,  LootParams.Builder builder) {
        BlockEntity entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        ItemStack dropStack = new ItemStack(this.asItem());

        if (entity instanceof PicnicBasketBlockEntity blockEntity) {
            ItemStack content = blockEntity.getItem(0);
            if (!content.isEmpty()) {
                Tag contentNbt = ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, content).result().orElse(null);
                if (contentNbt != null) {
                    CompoundTag nbt = dropStack.getOrCreateTag();
                    nbt.put("Item", contentNbt);
                }
            }
        }

        return List.of(dropStack);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        BlockEntity entity = world.getBlockEntity(pos);
        if (entity instanceof PicnicBasketBlockEntity blockEntity) {
            CompoundTag nbt = stack.getTag();
            if (nbt != null && nbt.contains("Item")) {
                Tag contentNbt = nbt.get("Item");
                ItemStack.CODEC.parse(NbtOps.INSTANCE, contentNbt).result()
                        .ifPresent(content -> blockEntity.setItem(0, content));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter world, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag nbt = stack.getTag();
        if (nbt != null && nbt.contains("Item")) {
            Tag contentNbt = nbt.get("Item");
            ItemStack.CODEC.parse(NbtOps.INSTANCE, contentNbt).result().ifPresent(content -> {
                Component itemName = content.getHoverName();
                int count = content.getCount();
                MutableComponent line = itemName.copy().append(" x" + count);
                line.withStyle(net.minecraft.ChatFormatting.ITALIC, net.minecraft.ChatFormatting.DARK_GRAY);
                tooltip.add(line);
            });
        }
    }

    protected SoundEvent getSound(ItemStack stack) {
        BlockState state = DFoodUtils.getBlockStateFromItem(stack.getItem());
        if (state != null) {
            return state.getBlock().getSoundType(state).getPlaceSound();
        }
        return SoundEvents.WOOD_PLACE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(world, pos, state, player);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PicnicBasketBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, IS_OPEN);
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