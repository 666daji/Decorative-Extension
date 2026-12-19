package org.dfoodexpand.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.RenderTransforms;
import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignRenderer.class)
public abstract class SignBlockEntityRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void dfoodexpand$renderHanging(SignBlockEntity sign, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        SignHangingEntry entry = SignHanging.get(sign);
        if (entry.isEmpty()) return;
        renderOne(entry.front(), pose, buffers, light, true);
        renderOne(entry.back(), pose, buffers, light, false);
    }
    private static void renderOne(net.minecraft.world.item.ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, boolean front) {
        if (stack.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5D, 0.53D, front ? 0.035D : 0.965D);
        if (!front) pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
        pose.scale(0.32F, 0.32F, 0.32F);
        RenderTransforms.apply(stack.getItem(), ClientConfigs.signHanging().transforms(), pose);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, Minecraft.getInstance().level, 0);
        pose.popPose();
    }
}
