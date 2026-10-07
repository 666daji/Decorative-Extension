package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 告示牌悬挂物的摆放姿态配置。
 * <p>
 * 挂点位于牌面中心，而各物品的方块模型原点与几何中心并不重合，渲染前需按物品调整模型
 * 矩阵。本配置维护一张姿态表：表中已登记的物品按各自姿态渲染，未登记的物品使用兜底姿态。
 * 哪些物品能挂上告示牌由 {@link org.dfoodexpand.config.SignHangingContentConfig} 决定。
 * </p>
 *
 * @param fallback   未登记物品使用的兜底姿态
 * @param transforms 已登记物品的姿态表
 */
public record SignHangingRenderConfig(RenderTransform fallback, List<RenderTransform.Entry> transforms) {
    public static final Codec<SignHangingRenderConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RenderTransform.CODEC.fieldOf("fallback").forGetter(SignHangingRenderConfig::fallback),
            RenderTransform.Entry.CODEC.listOf().fieldOf("transforms").forGetter(SignHangingRenderConfig::transforms)
    ).apply(instance, SignHangingRenderConfig::new));

    /** 鳕鱼较薄，沿牌面法线推出的距离小于鲑鱼。 */
    private static final float COD_Z = 0.55F;
    private static final float SALMON_Z = 0.65F;

    /**
     * 默认值生成器。内置四种鱼的姿态，再合并其他模组提交的姿态条目，同一物品以后提交者为准。
     * <p>
     * 影响器载荷须为 {@link RenderTransform.Entry} 或 {@code List<RenderTransform.Entry>}：
     * 其他模组借此登记自有物品的悬挂姿态。载荷类型不符时忽略该影响器。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, SignHangingRenderConfig> DEFAULT = influencers -> {
        List<RenderTransform.Entry> builtIn = List.of(
                new RenderTransform.Entry(new Identifier("minecraft", "cod"), fish(COD_Z)),
                new RenderTransform.Entry(new Identifier("minecraft", "cooked_cod"), fish(COD_Z)),
                new RenderTransform.Entry(new Identifier("minecraft", "salmon"), fish(SALMON_Z)),
                new RenderTransform.Entry(new Identifier("minecraft", "cooked_salmon"), fish(SALMON_Z))
        );

        return new SignHangingRenderConfig(RenderTransform.CENTER_BLOCK,
                RenderTransform.Entry.merge(builtIn, influencers));
    };

    /**
     * 读取物品的悬挂姿态。
     *
     * @param item 待渲染的物品
     * @return 该物品的姿态，未登记时返回兜底姿态
     */
    public RenderTransform transformFor(Item item) {
        RenderTransform found = RenderTransform.Entry.find(this.transforms, item);
        return found == null ? this.fallback : found;
    }

    /** 鱼的模型为侧躺姿态，需平移一段距离并绕竖直轴旋转 90 度方可贴合牌面。 */
    private static RenderTransform fish(float z) {
        return RenderTransform.of(-0.44F, -0.2F, z, 0.0F, 90.0F, 0.0F);
    }
}
