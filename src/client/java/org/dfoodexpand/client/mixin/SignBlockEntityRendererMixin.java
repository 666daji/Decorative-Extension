package org.dfoodexpand.client.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransform;
import org.dfoodexpand.client.render.RenderTransforms;
import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 告示牌悬挂物的客户端绘制。
 * <p>
 * 在原版告示牌渲染的末尾追加一次绘制：自方块实体读取悬挂内容，将物品按方块模型渲染于
 * 牌面。挂点按墙上告示牌的朝向推算，各物品的姿态差异由
 * {@link org.dfoodexpand.client.config.SignHangingRenderConfig} 配置给出。
 * </p>
 * <p>
 * 本类仅追加绘制：不新增字段，不改动原版数据，因此不存在与其他模组的字段冲突。
 * </p>
 */
@Mixin(SignBlockEntityRenderer.class)
public class SignBlockEntityRendererMixin {
    /** 悬挂物沿牌面法线的微调量，避免与牌面发生深度冲突。 */
    @Unique
    private static final float WALL_Z_OFFSET = 0.015F;

    /** 挂点沿牌面法线向外推的距离（从方块中心算起）。 */
    @Unique
    private static final float WALL_OFFSET = 0.44F;

    /**
     * 在原版告示牌渲染的末尾绘制两面悬挂物。
     */
    @Inject(
            method = "render(Lnet/minecraft/block/entity/SignBlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V",
            at = @At("TAIL")
    )
    private void dfoodexpand$renderHangingItems(SignBlockEntity sign, float tickDelta, MatrixStack matrices,
                                                VertexConsumerProvider vertexConsumers, int light, int overlay,
                                                CallbackInfo ci) {
        SignHangingEntry entry = SignHanging.get(sign);
        if (entry.isEmpty()) {
            return;
        }

        BlockState signState = sign.getCachedState();
        if (!(signState.getBlock() instanceof WallSignBlock)) {
            return;
        }

        if (!entry.front().isEmpty()) {
            renderHangingItem(entry.front(), true, signState, matrices, vertexConsumers, light, overlay);
        }

        if (!entry.back().isEmpty()) {
            renderHangingItem(entry.back(), false, signState, matrices, vertexConsumers, light, overlay);
        }
    }

    /**
     * 绘制某一面的悬挂物。
     *
     * @param front {@code true} 画正面，{@code false} 画背面
     */
    @Unique
    private void renderHangingItem(ItemStack stack, boolean front, BlockState signState, MatrixStack matrices,
                                   VertexConsumerProvider vertexConsumers, int light, int overlay) {
        BlockState itemState = DFoodUtils.getBlockStateFromItem(stack.getItem());

        // 无对应方块形态的物品无法按方块渲染，跳过
        if (itemState == null) {
            return;
        }

        matrices.push();
        setupWallItemPosition(matrices, signState.get(HorizontalFacingBlock.FACING), front);

        RenderTransform transform = ClientConfigs.signHangingRender().transformFor(stack.getItem());
        RenderTransforms.apply(transform, matrices);

        MinecraftClient.getInstance().getBlockRenderManager()
                .renderBlockAsEntity(itemState, matrices, vertexConsumers, light, overlay);

        matrices.pop();
    }

    /**
     * 将矩阵定位于墙上告示牌的挂点，并使物品朝向牌面外侧。
     *
     * @param signFacing 告示牌朝向
     * @param front      {@code true} 为正面；背面还要再转 180 度才朝外
     */
    @Unique
    private void setupWallItemPosition(MatrixStack matrices, Direction signFacing, boolean front) {
        switch (signFacing) {
            case NORTH -> matrices.translate(0.5, 0.5, 0.5 + WALL_OFFSET);
            case SOUTH -> matrices.translate(0.5, 0.5, 0.5 - WALL_OFFSET);
            case WEST -> matrices.translate(0.5 + WALL_OFFSET, 0.5, 0.5);
            case EAST -> matrices.translate(0.5 - WALL_OFFSET, 0.5, 0.5);
            default -> {
            }
        }

        float rotationDegrees = switch (signFacing) {
            case NORTH -> 180F;
            case EAST -> 90F;
            case SOUTH -> 0F;
            case WEST -> 270F;
            default -> 360F;
        };
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotationDegrees));

        float zOffset = front ? -WALL_Z_OFFSET : WALL_Z_OFFSET;
        matrices.translate(0, 0.085, zOffset);

        if (!front) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180F));
        }
    }
}
