package org.dfoodexpand.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.dfood.block.FoodBlock;
import org.dfood.util.DFoodUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(Chicken.class)
public class ChickenMixin {

    /**
     * 更改鸡下蛋的逻辑：优先尝试放置鸡蛋方块或堆叠到已有鸡蛋方块上，
     * 仅当无法放置时才回退到原版掉落物品。
     *
     * @param chicken 鸡实体
     * @param item    原本要掉落的物品（Items.EGG）
     * @return 如果成功放置方块返回 null，否则返回掉落的物品实体
     */
    @WrapOperation(
            method = "aiStep()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/Chicken;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"
            )
    )
    private ItemEntity redirectSpawnEgg(Chicken chicken, ItemLike item, Operation<ItemEntity> original) {
        Level world = chicken.level();

        // 获取鸡蛋对应的方块状态
        BlockState eggBlockState = DFoodUtils.getBlockStateFromItem(Items.EGG);
        if (eggBlockState == null || eggBlockState.isAir() || !(eggBlockState.getBlock() instanceof FoodBlock eggBlock)) {
            return chicken.spawnAtLocation(Items.EGG); // 无法获取方块，回退
        }

        BlockPos chickenPos = chicken.blockPosition();

        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos checkPos = chickenPos.offset(x, y, z);
                    BlockState state = world.getBlockState(checkPos);

                    if (state.getBlock() == eggBlock) {
                        int currentCount = state.getValue(eggBlock.NUMBER_OF_FOOD);
                        int maxCount = eggBlock.MAX_FOOD;

                        if (currentCount < maxCount) {
                            BlockState newState = state.setValue(eggBlock.NUMBER_OF_FOOD, currentCount + 1);
                            if (world.setBlock(checkPos, newState, 3)) {
                                return null; // 堆叠成功
                            }
                        }
                    }
                }
            }
        }

        // 预设鸡的水平朝向
        eggBlockState = eggBlockState.setValue(FoodBlock.FACING, chicken.getDirection());

        BlockPos[] offsets = {
                new BlockPos(0, 0, 0),    // 当前位置
                new BlockPos(0, 0, 1),    // 北
                new BlockPos(0, 0, -1),   // 南
                new BlockPos(1, 0, 0),    // 东
                new BlockPos(-1, 0, 0),   // 西
                new BlockPos(1, 0, 1),    // 东北
                new BlockPos(-1, 0, 1),   // 西北
                new BlockPos(1, 0, -1),   // 东南
                new BlockPos(-1, 0, -1)   // 西南
        };

        List<BlockPos> candidatePositions = new ArrayList<>();
        for (BlockPos offset : offsets) {
            candidatePositions.add(chickenPos.offset(offset));
        }

        for (BlockPos pos : candidatePositions) {
            // 检查下方方块是否稳固（可支撑）
            if (!world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP)) {
                continue;
            }

            BlockState existingState = world.getBlockState(pos);

            // 构建 BlockPlaceContext 用于替换检查
            BlockPlaceContext context = new BlockPlaceContext(
                    world,
                    null,
                    null,
                    new ItemStack(Items.EGG),
                    new BlockHitResult(
                            Vec3.atCenterOf(pos),
                            Direction.UP,
                            pos,
                            false
                    )
            );

            // 检查鸡蛋方块是否能在该位置存活
            if (!eggBlockState.canSurvive(world, pos)) {
                continue;
            }

            // 如果是空气，直接放置
            if (existingState.isAir()) {
                if (world.setBlock(pos, eggBlockState, 3)) {
                    return null;
                }
            }
            // 如果是可替换方块（如草、雪等），先破坏再放置
            else if (existingState.canBeReplaced(context)) {
                world.destroyBlock(pos, true, chicken); // 破坏原方块并掉落物品
                if (world.setBlock(pos, eggBlockState, 3)) {
                    return null;
                }
            }
        }

        return original.call(chicken, item);
    }
}