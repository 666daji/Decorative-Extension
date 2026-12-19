package org.dfoodexpand.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.block.HangingHookBlock;
import org.dfoodexpand.block.entity.HangingHookBlockEntity;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransforms;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HangingHookBlockEntityRenderer implements BlockEntityRenderer<HangingHookBlockEntity> {
    public static final Map<Item, Consumer<PoseStack>> ITEM_TRANSFORMS = new HashMap<>();

    protected final BlockRenderDispatcher blockRenderer;

    public HangingHookBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    /**
     * 应用物品的特殊变换
     *
     * @param stack      对应的物品堆栈
     * @param poseStack  初始矩阵堆栈
     */
    public static void applyTransformation(ItemStack stack, PoseStack poseStack) {
        Consumer<PoseStack> transform = ITEM_TRANSFORMS.get(stack.getItem());
        if (transform != null) {
            transform.accept(poseStack);
        }
    }

    static {
        ITEM_TRANSFORMS.put(Items.COD, poseStack -> {
            poseStack.translate(0.87f, -0.64f, 0.14f);
            poseStack.mulPose(Axis.XP.rotationDegrees(90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        });
        ITEM_TRANSFORMS.put(Items.COOKED_COD, poseStack -> {
            poseStack.translate(0.87f, -0.64f, 0.14f);
            poseStack.mulPose(Axis.XP.rotationDegrees(90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        });
        ITEM_TRANSFORMS.put(Items.SALMON, poseStack -> {
            poseStack.translate(0.93f, -0.85f, 0.14f);
            poseStack.mulPose(Axis.XP.rotationDegrees(90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        });
        ITEM_TRANSFORMS.put(Items.COOKED_SALMON, poseStack -> {
            poseStack.translate(0.93f, -0.85f, 0.14f);
            poseStack.mulPose(Axis.XP.rotationDegrees(90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        });
        ITEM_TRANSFORMS.put(Items.TROPICAL_FISH, poseStack -> {
            poseStack.translate(0.94f, -0.6f, 0.14f);
            poseStack.mulPose(Axis.XP.rotationDegrees(90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        });
    }

    @Override
    public void render(HangingHookBlockEntity entity, float tickDelta, PoseStack poseStack,
                       MultiBufferSource bufferSource, int light, int overlay) {
        if (entity.getLevel() == null) return;

        BlockState state = entity.getLevel().getBlockState(entity.getBlockPos());
        if (!(state.getBlock() instanceof HangingHookBlock)) return;

        Direction facing = state.getValue(HangingHookBlock.FACING);

        for (int i = 0; i < 4; i++) {
            ItemStack stack = entity.getItem(i);
            if (!stack.isEmpty()) {
                renderSideItem(entity, stack, i, poseStack, bufferSource, light, overlay, facing);
            }
        }
    }

    private void renderSideItem(HangingHookBlockEntity entity, ItemStack stack, int index,
                                PoseStack poseStack, MultiBufferSource bufferSource,
                                int light, int overlay, Direction facing) {
        poseStack.pushPose();

        float horizontalOffset = (index * 0.25f) - 0.3f;
        switch (index) {
            case 0 -> horizontalOffset -= 0.05F;
            case 1 -> horizontalOffset -= 0.02F;
            case 2 -> horizontalOffset += 0.0F;
            case 3 -> horizontalOffset += 0.02F;
        }

        float xOffset, zOffset, rotationY;
        switch (facing) {
            case NORTH -> {
                xOffset = horizontalOffset;
                zOffset = 0.0f;
                rotationY = 0.0f;
            }
            case SOUTH -> {
                xOffset = 1.0f - horizontalOffset;
                zOffset = 1.0f;
                rotationY = 180.0f;
            }
            case EAST -> {
                xOffset = 1.0f;
                zOffset = horizontalOffset;
                rotationY = 270.0f;
            }
            case WEST -> {
                xOffset = 0.0f;
                zOffset = 1.0f - horizontalOffset;
                rotationY = 90.0f;
            }
            default -> {
                xOffset = horizontalOffset;
                zOffset = 0.6f;
                rotationY = 0.0f;
            }
        }
        float yOffset = 0.7f;

        poseStack.translate(xOffset, yOffset, zOffset);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotationY));
        applyTransformation(stack, poseStack);
        RenderTransforms.apply(stack.getItem(), ClientConfigs.hangingHook().transforms(), poseStack);

        BlockState renderState = DFoodUtils.getBlockStateFromItem(stack.getItem());
        if (renderState != null) {
            blockRenderer.renderSingleBlock(renderState, poseStack, bufferSource, light, overlay, ModelData.EMPTY, null);
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(HangingHookBlockEntity blockEntity) {
        return !blockEntity.isEmpty();
    }
}