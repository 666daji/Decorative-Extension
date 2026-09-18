package org.dfoodexpand.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.dfoodexpand.block.PicnicBasketBlock;
import org.dfoodexpand.block.entity.PicnicBasketBlockEntity;
import org.dfoodexpand.client.render.model.ModModelLoader;

public class PicnicBasketBlockEntityRenderer implements BlockEntityRenderer<PicnicBasketBlockEntity> {
    private final ModelManager modelManager;
    private final ModelBlockRenderer modelRenderer;

    public PicnicBasketBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.modelManager = context.getBlockRenderDispatcher().getBlockModelShaper().getModelManager();
        this.modelRenderer = context.getBlockRenderDispatcher().getModelRenderer();
    }

    @Override
    public void render(PicnicBasketBlockEntity entity, float tickDelta, PoseStack poseStack,
                       MultiBufferSource bufferSource, int light, int overlay) {
        BlockState state = entity.getBlockState();
        if (state.getValue(PicnicBasketBlock.IS_OPEN) && !entity.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.getValue(PicnicBasketBlock.FACING).toYRot() + 90));
            poseStack.translate(-0.5, 0, -0.5);

            ItemStack stack = entity.getItem(0);
            BakedModel model = modelManager.getModel(ModModelLoader.createBasketPlaceModel(stack.getItem(), stack.getCount()));

            if (model != modelManager.getMissingModel() && entity.getLevel() != null) {
                modelRenderer.tesselateBlock(
                        entity.getLevel(),
                        model,
                        entity.getBlockState(),
                        entity.getBlockPos(),
                        poseStack,
                        bufferSource.getBuffer(RenderType.cutout()),
                        true,
                        RandomSource.create(),
                        entity.getBlockState().getSeed(entity.getBlockPos()),
                        OverlayTexture.NO_OVERLAY,
                        net.minecraftforge.client.model.data.ModelData.EMPTY, null
                );
            }

            poseStack.popPose();
        }
    }
}