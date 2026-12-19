package org.dfoodexpand.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 鸡蛋盒可放物品的配置。
 * <p>
 * 本配置维护"哪些物品能放进鸡蛋盒的格子"这一清单，由
 * {@link org.dfoodexpand.block.EggCartonBlock} 在存取判定中查询。盒子共八个格子，每格
 * 只放一件；物品放入之后如何渲染，由客户端的 {@code EggCartonRenderConfig} 决定。
 * </p>
 *
 * @param items 允许放入鸡蛋盒的物品 ID 列表
 */
public record EggCartonContentConfig(List<ResourceLocation> items) {
    /** 默认可放物品。 */
    private static final List<ResourceLocation> BUILT_IN_ITEMS = List.of(
            new ResourceLocation("minecraft", "egg"),
            new ResourceLocation("minecraft", "turtle_egg")
    );

    public static final Codec<EggCartonContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.listOf().fieldOf("items").forGetter(EggCartonContentConfig::items)
    ).apply(instance, EggCartonContentConfig::new));

    /**
     * 默认值生成器。合并内置物品与其他模组提交的物品标识符。
     * <p>
     * 影响器载荷须为 {@code List<ResourceLocation>}：其他模组借此让自有物品可以放进鸡蛋盒。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, EggCartonContentConfig> DEFAULT =
            influencers -> new EggCartonContentConfig(ContentItems.merge(BUILT_IN_ITEMS, influencers));

    /**
     * 判断物品能否放进鸡蛋盒。
     *
     * @param item 待检查的物品
     * @return 在可放清单中时返回 {@code true}
     */
    public boolean allows(Item item) {
        return this.items.contains(BuiltInRegistries.ITEM.getKey(item));
    }
}
