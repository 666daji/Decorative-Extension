package org.dfoodexpand.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.core.Direction;
import org.dfoodexpand.block.EggCartonBlock;
import org.dfoodexpand.block.entity.EggCartonBlockEntity;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransforms;

/** Basic Forge renderer for the eight visible item slots; per-item transforms are phase-three work. */
public class EggCartonBlockEntityRenderer implements BlockEntityRenderer<EggCartonBlockEntity> {
    public EggCartonBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(EggCartonBlockEntity entity, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (entity.getLevel() == null || !entity.getBlockState().getValue(EggCartonBlock.OPEN)) return;
        Direction facing = entity.getBlockState().getValue(EggCartonBlock.FACING);
        for (int i = 0; i < entity.getContainerSize(); i++) {
            var stack = entity.getItem(i);
            if (stack.isEmpty()) continue;
            int gx, gz;
            switch (facing) {
                case SOUTH -> { gx = i < 4 ? 3 - i : 7 - i; gz = i < 4 ? 0 : 1; }
                case NORTH -> { gx = i < 4 ? i : i - 4; gz = i < 4 ? 3 : 2; }
                case EAST -> { gx = 0; gz = i < 4 ? i : i - 4; }
                case WEST -> { gx = 3; gz = i < 4 ? 3 - i : 7 - i; }
                default -> { continue; }
            }
            pose.pushPose();
            pose.translate((gx + .5) / 4.0, .13, (gz + .5) / 4.0);
            pose.scale(.32F, .32F, .32F);
            RenderTransforms.apply(stack.getItem(), ClientConfigs.eggCarton().transforms(), pose);
            net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    pose, buffers, entity.getLevel(), i);
            pose.popPose();
        }
    }
}
