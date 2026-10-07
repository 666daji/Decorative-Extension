package org.dfoodexpand.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 单钩可挂物品的配置。
 * <p>
 * 本配置维护"哪些物品能挂上单钩"这一清单，由 {@link org.dfoodexpand.block.HookBlock}
 * 在悬挂判定中查询；单钩只有一个挂点，每件物品占一格。物品挂上之后的姿态由客户端的
 * {@code HookRenderConfig} 决定。
 * </p>
 *
 * @param items 允许挂到单钩上的物品 ID 列表
 */
public record HookContentConfig(List<Identifier> items) {
    /** 默认可挂物品：生熟肉类与鱼类。 */
    private static final List<Identifier> BUILT_IN_ITEMS = List.of(
            new Identifier("minecraft", "beef"),
            new Identifier("minecraft", "cooked_beef"),
            new Identifier("minecraft", "porkchop"),
            new Identifier("minecraft", "cooked_porkchop"),
            new Identifier("minecraft", "mutton"),
            new Identifier("minecraft", "cooked_mutton"),
            new Identifier("minecraft", "cod"),
            new Identifier("minecraft", "cooked_cod"),
            new Identifier("minecraft", "salmon"),
            new Identifier("minecraft", "cooked_salmon"),
            new Identifier("minecraft", "tropical_fish")
    );

    public static final Codec<HookContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.listOf().fieldOf("items").forGetter(HookContentConfig::items)
    ).apply(instance, HookContentConfig::new));

    /**
     * 默认值生成器。合并内置物品与其他模组提交的物品标识符。
     * <p>
     * 影响器载荷须为 {@code List<Identifier>}：其他模组借此让自有物品可以挂上单钩。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, HookContentConfig> DEFAULT =
            influencers -> new HookContentConfig(ContentItems.merge(BUILT_IN_ITEMS, influencers));

    /**
     * 判断物品能否挂到单钩上。
     *
     * @param item 待检查的物品
     * @return 在可挂清单中时返回 {@code true}
     */
    public boolean allows(Item item) {
        return this.items.contains(Registries.ITEM.getId(item));
    }
}
