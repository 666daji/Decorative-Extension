package org.dfoodexpand.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.dfoodexpand.block.ShelfBlock;
import org.dfoodexpand.block.entity.ShelfBlockEntity;

public class ShelfBlockEntityRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private final BlockRenderDispatcher dispatcher;
    public ShelfBlockEntityRenderer(BlockEntityRendererProvider.Context context) { this.dispatcher=context.getBlockRenderDispatcher(); }
    @Override public void render(ShelfBlockEntity entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Direction facing=entity.getBlockState().getValue(ShelfBlock.FACING);
        for(int slot=0;slot<2;slot++) {
            if(entity.getItem(slot).isEmpty()) continue;
            BlockState shown=entity.getInventoryBlockState(slot);
            pose.pushPose(); pose.translate(0.5,0.32,0.5);
            float rot=switch(facing) { case SOUTH -> 180; case EAST -> 270; case WEST -> 90; default -> 0; };
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rot));
            pose.translate(slot==0?-0.25:0.25,0,-0.25);
            pose.translate(-0.5,0,-0.5);
            dispatcher.renderSingleBlock(shown,pose,buffers,packedLight,packedOverlay);
            pose.popPose();
        }
    }
}
