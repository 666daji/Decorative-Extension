package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 横杆钩悬挂物的摆放姿态配置。
 * <p>
 * 横杆钩按点击位置分为四个挂点，物品的姿态在各挂点之间共用同一套基准朝向（先绕 X 轴翻转、
 * 再绕竖直轴转半圈），差异只体现在平移量上。未登记姿态的物品按挂点原始位置渲染。哪些物品
 * 能挂上去由 {@link org.dfoodexpand.config.HangingHookContentConfig} 决定。
 * </p>
 *
 * @param transforms 已登记物品的姿态表
 */
public record HangingHookRenderConfig(List<RenderTransform.Entry> transforms) {
    public static final Codec<HangingHookRenderConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RenderTransform.Entry.CODEC.listOf().fieldOf("transforms").forGetter(HangingHookRenderConfig::transforms)
    ).apply(instance, HangingHookRenderConfig::new));

    /** 翻转并转向玩家后的基准朝向，所有悬挂物共用。 */
    private static final float BASE_ROTATE_X = 90.0F;
    private static final float BASE_ROTATE_Y = 180.0F;

    /**
     * 默认值生成器。内置三种鱼的姿态，再合并其他模组提交的姿态条目，同一物品以后提交者为准。
     * <p>
     * 影响器载荷须为 {@link RenderTransform.Entry} 或 {@code List<RenderTransform.Entry>}。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, HangingHookRenderConfig> DEFAULT = influencers -> {
        List<RenderTransform.Entry> builtIn = List.of(
                entry("cod", 0.87F, -0.64F),
                entry("cooked_cod", 0.87F, -0.64F),
                entry("salmon", 0.93F, -0.85F),
                entry("cooked_salmon", 0.93F, -0.85F),
                entry("tropical_fish", 0.94F, -0.6F)
        );

        return new HangingHookRenderConfig(RenderTransform.Entry.merge(builtIn, influencers));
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

    /** 鱼的模型为侧躺姿态，沿杆方向平移后翻转，使鱼身贴住横杆并朝向玩家。 */
    private static RenderTransform.Entry entry(String item, float x, float y) {
        return new RenderTransform.Entry(new Identifier("minecraft", item),
                RenderTransform.of(x, y, 0.14F, BASE_ROTATE_X, BASE_ROTATE_Y, 0.0F));
    }
}
