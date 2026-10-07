package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 单钩悬挂物的摆放姿态配置。
 * <p>
 * 钩子位于方块中下部，物品先绕 X 轴翻转、再绕竖直轴转半圈，使其正面朝向玩家；各物品
 * 因模型尺寸不同还需单独平移。未登记姿态的物品按挂点原始位置渲染。哪些物品能挂上单钩由
 * {@link org.dfoodexpand.config.HookContentConfig} 决定。
 * </p>
 *
 * @param transforms 已登记物品的姿态表
 */
public record HookRenderConfig(List<RenderTransform.Entry> transforms) {
    public static final Codec<HookRenderConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RenderTransform.Entry.CODEC.listOf().fieldOf("transforms").forGetter(HookRenderConfig::transforms)
    ).apply(instance, HookRenderConfig::new));

    /** 翻转并转向玩家后的基准朝向，所有悬挂物共用。 */
    private static final float BASE_ROTATE_X = 90.0F;
    private static final float BASE_ROTATE_Y = 180.0F;

    /**
     * 默认值生成器。内置生肉、熟肉与鱼类的姿态，再合并其他模组提交的姿态条目，
     * 同一物品以后提交者为准。
     * <p>
     * 影响器载荷须为 {@link RenderTransform.Entry} 或 {@code List<RenderTransform.Entry>}。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, HookRenderConfig> DEFAULT = influencers -> {
        List<RenderTransform.Entry> builtIn = List.of(
                entry("cod", 0.45F, -0.8F, 0.14F, 0.0F),
                entry("cooked_cod", 0.45F, -0.8F, 0.14F, 0.0F),
                entry("salmon", 0.5F, -0.85F, 0.1F, 0.0F),
                entry("cooked_salmon", 0.5F, -0.85F, 0.1F, 0.0F),
                entry("tropical_fish", 0.5F, -0.8F, 0.14F, 0.0F),
                entry("beef", 0.6F, -0.85F, 0.14F, 0.0F),
                entry("cooked_beef", 0.6F, -0.85F, 0.14F, 0.0F),
                entry("porkchop", 0.6F, -0.85F, 0.14F, 0.0F),
                entry("cooked_porkchop", 0.6F, -0.85F, 0.14F, 0.0F),
                entry("mutton", -0.55F, -0.85F, 0.14F, 270.0F),
                entry("cooked_mutton", -0.55F, -0.85F, 0.14F, 270.0F)
        );

        return new HookRenderConfig(RenderTransform.Entry.merge(builtIn, influencers));
    };

    /**
     * 读取物品的悬挂姿态。
     *
     * @param item 待渲染的物品
     * @return 该物品的姿态，未登记时返回 {@code null}，表示不做变换
     */
    public RenderTransform transformFor(Item item) {
        return RenderTransform.Entry.find(this.transforms, item);
    }

    /**
     * 构造一条内置姿态：平移后先翻转、再转向玩家，最后按需追加一次绕竖直轴的旋转。
     *
     * @param extraRotateY 在基准朝向之外额外旋转的角度
     */
    private static RenderTransform.Entry entry(String item, float x, float y, float z, float extraRotateY) {
        // 合并后的角度规整到 [0, 360)，避免配置文件里出现 450 度这类等价写法
        float rotateY = (BASE_ROTATE_Y + extraRotateY) % 360.0F;

        return new RenderTransform.Entry(new Identifier("minecraft", item),
                RenderTransform.of(x, y, z, BASE_ROTATE_X, rotateY, 0.0F));
    }
}
