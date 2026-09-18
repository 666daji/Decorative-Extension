package org.dfoodexpand.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import java.util.function.Consumer;

public class RenderUtil {
    public static final Consumer<PoseStack> BASE_MUL = poseStack -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        poseStack.mulPose(Axis.YP.rotationDegrees(180f));
    };
}
