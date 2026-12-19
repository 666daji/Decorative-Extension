package org.dfoodexpand.client.config;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record RenderTransform(float x, float y, float z, float scale, float rotX, float rotY, float rotZ) {
    public static final RenderTransform DEFAULT = new RenderTransform(0, 0, 0, 1, 0, 0, 0);
    public static final Codec<RenderTransform> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("x", 0f).forGetter(RenderTransform::x), Codec.FLOAT.optionalFieldOf("y", 0f).forGetter(RenderTransform::y),
            Codec.FLOAT.optionalFieldOf("z", 0f).forGetter(RenderTransform::z), Codec.FLOAT.optionalFieldOf("scale", 1f).forGetter(RenderTransform::scale),
            Codec.FLOAT.optionalFieldOf("rot_x", 0f).forGetter(RenderTransform::rotX), Codec.FLOAT.optionalFieldOf("rot_y", 0f).forGetter(RenderTransform::rotY),
            Codec.FLOAT.optionalFieldOf("rot_z", 0f).forGetter(RenderTransform::rotZ)
    ).apply(i, RenderTransform::new));
    public void apply(PoseStack pose) { pose.translate(x, y, z); pose.mulPose(Axis.XP.rotationDegrees(rotX)); pose.mulPose(Axis.YP.rotationDegrees(rotY)); pose.mulPose(Axis.ZP.rotationDegrees(rotZ)); pose.scale(scale, scale, scale); }
}
