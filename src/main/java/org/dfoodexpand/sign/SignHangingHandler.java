package org.dfoodexpand.sign;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.config.SignHangingContentConfig;
import org.dfoodexpand.network.ModNetwork;

/**
 * 告示牌悬挂的玩家操作入口。
 * <p>
 * 提供两条路径，均经 Fabric 事件接入，无需混入 {@code AbstractSignBlock}：
 * </p>
 * <ul>
 *     <li><b>右键悬挂</b>——将主手物品悬挂于玩家面对的一面，并消耗副手的一颗铁粒，
 *         取代原版的告示牌编辑界面；判定不成立时返回 {@link ActionResult#PASS}，
 *         完全保持原版行为。</li>
 *     <li><b>破坏掉落</b>——告示牌被破坏时掉落两面悬挂的物品，并按悬挂件数返还铁粒。</li>
 * </ul>
 * <p>
 * 铁粒消耗对所有可悬挂物品一律生效，不区分物品种类。右键回调在双端均会执行：客户端仅
 * 阻止原版编辑界面，数据变更一律由服务端完成，再经 {@link ModNetwork} 同步给追踪该方块
 * 的玩家。数据的存取见 {@link SignHanging}。
 * </p>
 */
public final class SignHangingHandler {
    private SignHangingHandler() {}

    /**
     * 注册悬挂与掉落事件。双端均需调用。
     */
    public static void register() {
        UseBlockCallback.EVENT.register(SignHangingHandler::tryHang);
        PlayerBlockBreakEvents.AFTER.register(SignHangingHandler::onBroken);
    }

    /**
     * 判断该方块状态是否为可悬挂的告示牌。
     *
     * @param state 待检查的方块状态
     * @return 属于墙上告示牌时返回 {@code true}
     */
    public static boolean isHangableSign(BlockState state) {
        return state.isIn(BlockTags.WALL_SIGNS);
    }

    /**
     * 判断该物品是否在配置的可悬挂列表中。
     *
     * @param stack    待检查的物品堆叠
     * @param settings 当前配置
     * @return 允许悬挂时返回 {@code true}
     */
    public static boolean isHangableItem(ItemStack stack, SignHangingContentConfig settings) {
        return !stack.isEmpty() && settings.allows(Registries.ITEM.getId(stack.getItem()));
    }

    /**
     * 处理右键。条件全部成立时，将主手物品悬挂于玩家面对的一面。
     */
    private static ActionResult tryHang(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);

        if (!isHangableSign(state)) {
            return ActionResult.PASS;
        }

        if (!(world.getBlockEntity(pos) instanceof SignBlockEntity sign)) {
            return ActionResult.PASS;
        }

        // 墙上告示牌仅玩家面对的一面可悬挂
        if (!sign.isPlayerFacingFront(player)) {
            return ActionResult.PASS;
        }

        SignHangingEntry entry = SignHanging.get(sign);
        if (entry.has(true)) {
            return ActionResult.PASS;
        }

        ItemStack mainStack = player.getMainHandStack();
        if (!isHangableItem(mainStack, ModConfigs.signHanging())) {
            return ActionResult.PASS;
        }

        // 悬挂一律消耗副手的一颗铁粒，未持有时不介入
        ItemStack offStack = player.getOffHandStack();
        if (!offStack.isOf(Items.IRON_NUGGET)) {
            return ActionResult.PASS;
        }

        // 条件成立：客户端仅阻止原版编辑界面，数据变更由服务端执行
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        hang(player, world, pos, state, sign, entry, mainStack, offStack);
        return ActionResult.SUCCESS;
    }

    /**
     * 执行悬挂：写入数据、扣除手持物品与铁粒、同步客户端，并给出音效与粒子反馈。
     */
    private static void hang(PlayerEntity player, World world, BlockPos pos, BlockState state,
                             SignBlockEntity sign, SignHangingEntry entry,
                             ItemStack mainStack, ItemStack offStack) {
        ItemStack hung = mainStack.copy();
        hung.setCount(1);

        SignHangingEntry updated = entry.with(true, hung);
        SignHanging.set(sign, updated);

        if (!player.isCreative()) {
            mainStack.decrement(1);
            offStack.decrement(1);
        }

        ModNetwork.syncSignHanging(world, pos, updated);

        world.syncWorldEvent(2001, pos, Block.getRawIdFromState(state));
        world.playSound(null, pos, SoundEvents.BLOCK_CHAIN_PLACE, SoundCategory.BLOCKS, 0.5F, 1.0F);
    }

    /**
     * 处理告示牌破坏：掉落两面悬挂的物品，并返还悬挂时消耗的铁粒。
     * <p>
     * 事件传入的方块实体是破坏前的实例，其悬挂数据此时仍可读取。
     * </p>
     */
    private static void onBroken(World world, PlayerEntity player, BlockPos pos, BlockState state,
                                 BlockEntity blockEntity) {
        if (blockEntity == null || !isHangableSign(state)) {
            return;
        }

        SignHangingEntry entry = SignHanging.get(blockEntity);
        if (entry.isEmpty()) {
            return;
        }

        DefaultedList<ItemStack> drops = DefaultedList.of();
        for (boolean front : new boolean[]{true, false}) {
            ItemStack hung = entry.get(front);
            if (!hung.isEmpty()) {
                drops.add(hung.copy());
            }
        }

        // 悬挂时每件消耗一颗铁粒，破坏时如数返还
        drops.add(new ItemStack(Items.IRON_NUGGET, entry.count()));

        ItemScatterer.spawn(world, pos, drops);
    }
}
