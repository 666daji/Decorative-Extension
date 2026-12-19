package org.dfoodexpand.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.block.HookBlock;
import org.dfoodexpand.block.entity.HookBlockEntity;
import org.dfoodexpand.client.render.RenderUtil;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransforms;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HookBlockEntityRenderer implements BlockEntityRenderer<HookBlockEntity> {
    public static final Map<Item, Consumer<PoseStack>> ITEM_TRANSFORMS = new HashMap<>();

    private final BlockRenderDispatcher blockRenderer;

    public HookBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    public static void applyTransformation(ItemStack itemStack, PoseStack poseStack) {
        Consumer<PoseStack> transform = ITEM_TRANSFORMS.get(itemStack.getItem());
        if (transform != null) {
            transform.accept(poseStack);
        }
    }

    static {
        ITEM_TRANSFORMS.put(Items.COD, poseStack -> {
            poseStack.translate(0.45f, -0.8f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.COOKED_COD, poseStack -> {
            poseStack.translate(0.45f, -0.8f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.SALMON, poseStack -> {
            poseStack.translate(0.5f, -0.85f, 0.1f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.COOKED_SALMON, poseStack -> {
            poseStack.translate(0.5f, -0.85f, 0.1f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.TROPICAL_FISH, poseStack -> {
            poseStack.translate(0.5f, -0.8f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });

        ITEM_TRANSFORMS.put(Items.BEEF, poseStack -> {
            poseStack.translate(0.6f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.COOKED_BEEF, poseStack -> {
            poseStack.translate(0.6f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.PORKCHOP, poseStack -> {
            poseStack.translate(0.6f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.COOKED_PORKCHOP, poseStack -> {
            poseStack.translate(0.6f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
        });
        ITEM_TRANSFORMS.put(Items.MUTTON, poseStack -> {
            poseStack.translate(-0.55f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270f));
        });
        ITEM_TRANSFORMS.put(Items.COOKED_MUTTON, poseStack -> {
            poseStack.translate(-0.55f, -0.85f, 0.14f);
            RenderUtil.BASE_MUL.accept(poseStack);
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270f));
        });
    }

    @Override
    public void render(HookBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity == null || blockEntity.getLevel() == null) return;

        BlockState state = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos());
        if (!(state.getBlock() instanceof HookBlock)) return;

        ItemStack stack = blockEntity.getItem(0);
        if (stack.isEmpty()) return;

        Direction facing = state.getValue(HookBlock.FACING);

        poseStack.pushPose();

        // 将物品放在方块中心偏下
        float xOffset = 0.5f;
        float yOffset = 0.7f;
        float zOffset = 0.5f;

        poseStack.translate(xOffset, yOffset, zOffset);

        // 根据朝向旋转物品
        float rotationY = switch (facing) {
            case NORTH -> 0.0f;
            case SOUTH -> 180.0f;
            case EAST -> 270.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rotationY));

        if (state.getValue(HookBlock.HAS_CHAIN)) {
            poseStack.translate(0, -0.1, 0);
        }

        // 应用物品特定变换
        applyTransformation(stack, poseStack);
        RenderTransforms.apply(stack.getItem(), ClientConfigs.hook().transforms(), poseStack);

        // 将物品渲染为对应方块
        BlockState renderState = DFoodUtils.getBlockStateFromItem(stack.getItem());
        if (renderState != null) {
            blockRenderer.renderSingleBlock(renderState, poseStack, bufferSource, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(HookBlockEntity blockEntity) {
        return !blockEntity.isEmpty();
    }
}