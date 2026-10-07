package org.dfoodexpand.client.render.block;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.block.HookBlock;
import org.dfoodexpand.block.entity.HookBlockEntity;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransform;
import org.dfoodexpand.client.render.RenderTransforms;

/**
 * 单钩悬挂物的客户端绘制。
 * <p>
 * 钩子只有一个挂点，物品挂在钩下方并按方块模型渲染；物品的摆放姿态由
 * {@link org.dfoodexpand.client.config.HookRenderConfig} 配置给出，未登记姿态的物品
 * 按挂点原始位置渲染。
 * </p>
 */
public class HookBlockEntityRenderer implements BlockEntityRenderer<HookBlockEntity> {
    protected final BlockRenderManager blockRenderer;

    public HookBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.blockRenderer = context.getRenderManager();
    }

    /**
     * 将物品摆到挂点上。
     *
     * @param itemStack   悬挂的物品堆叠
     * @param matrixStack 已经定位到钩子挂点的矩阵堆栈
     */
    public static void applyTransformation(ItemStack itemStack, MatrixStack matrixStack) {
        RenderTransform transform = ClientConfigs.hookRender().transformFor(itemStack.getItem());
        if (transform != null) {
            RenderTransforms.apply(transform, matrixStack);
        }
    }

    @Override
    public void render(HookBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        if (entity == null || entity.getWorld() == null) return;

        BlockState state = entity.getWorld().getBlockState(entity.getPos());
        if (!(state.getBlock() instanceof HookBlock)) return;

        ItemStack stack = entity.getStack(0);
        if (stack.isEmpty()) return;

        Direction facing = state.get(HookBlock.FACING);

        matrices.push();

        // 将物品放在方块中心偏下
        float xOffset = 0.5f;
        float yOffset = 0.7f;
        float zOffset = 0.5f;

        matrices.translate(xOffset, yOffset, zOffset);

        // 根据朝向旋转物品
        float rotationY = switch (facing) {
            case NORTH -> 0.0f;
            case SOUTH -> 180.0f;
            case EAST -> 270.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotationY));

        if (state.get(HookBlock.HAS_CHAIN)) {
            matrices.translate(0, -0.1, 0);
        }

        // 应用物品特定变换
        applyTransformation(stack, matrices);

        // 将物品渲染为对应方块
        BlockState renderState = DFoodUtils.getBlockStateFromItem(stack.getItem());
        if (renderState != null) {
            blockRenderer.renderBlock(renderState, entity.getPos(), entity.getWorld(),
                    matrices, vertexConsumers.getBuffer(RenderLayers.getBlockLayer(renderState)),
                    true, Random.create());
        }

        matrices.pop();
    }

    @Override
    public boolean rendersOutsideBoundingBox(HookBlockEntity blockEntity) {
        return !blockEntity.isEmpty();
    }
}
