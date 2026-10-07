package org.dfoodexpand.client.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.dfoodexpand.client.config.RenderTransform;

/**
 * 把配置中的摆放姿态施加到渲染矩阵上。
 */
public final class RenderTransforms {
    private RenderTransforms() {}

    /**
     * 按配置给出的姿态调整矩阵：先平移，再依次绕 X、Y、Z 轴旋转，最后整体缩放。
     *
     * @param transform 摆放姿态
     * @param matrices  已经定位到挂点或落点的矩阵堆栈
     */
    public static void apply(RenderTransform transform, MatrixStack matrices) {
        matrices.translate(transform.translateX(), transform.translateY(), transform.translateZ());

        // 零角度旋转不产生位移，跳过可省下一次矩阵乘法
        if (transform.rotateX() != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(transform.rotateX()));
        }
        if (transform.rotateY() != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(transform.rotateY()));
        }
        if (transform.rotateZ() != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(transform.rotateZ()));
        }

        if (transform.scale() != 1.0F) {
            matrices.scale(transform.scale(), transform.scale(), transform.scale());
        }
    }
}
