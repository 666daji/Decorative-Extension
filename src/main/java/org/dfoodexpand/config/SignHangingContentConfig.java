package org.dfoodexpand.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.List;
import java.util.function.Function;

/**
 * 告示牌可悬挂物品的配置。
 * <p>
 * 本配置维护"哪些物品能挂上告示牌"这一清单，由
 * {@link org.dfoodexpand.sign.SignHangingHandler} 在悬挂判定中查询；物品挂上之后的姿态
 * 由客户端的 {@code SignHangingRenderConfig} 决定。清单一旦写入配置文件即以其内容为准，
 * 影响器只作用于默认值的生成。
 * </p>
 *
 * @param hangableItems 允许悬挂到告示牌上的物品 ID 列表
 */
public record SignHangingContentConfig(List<Identifier> hangableItems) {
    /** 默认可悬挂物品。 */
    private static final List<Identifier> BUILT_IN_ITEMS = List.of(
            new Identifier("minecraft", "cod"),
            new Identifier("minecraft", "cooked_cod"),
            new Identifier("minecraft", "salmon"),
            new Identifier("minecraft", "cooked_salmon")
    );

    public static final Codec<SignHangingContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.listOf().fieldOf("hangable_items").forGetter(SignHangingContentConfig::hangableItems)
    ).apply(instance, SignHangingContentConfig::new));

    /**
     * 默认值生成器。合并内置物品与其他模组提交的物品标识符。
     * <p>
     * 影响器载荷须为 {@code List<Identifier>}：其他模组借此将自有物品纳入可悬挂范围。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, SignHangingContentConfig> DEFAULT =
            influencers -> new SignHangingContentConfig(ContentItems.merge(BUILT_IN_ITEMS, influencers));

    /**
     * 判断物品是否可悬挂到告示牌上。
     *
     * @param itemId 物品 ID
     * @return 在可悬挂清单中时返回 {@code true}
     */
    public boolean allows(Identifier itemId) {
        return this.hangableItems.contains(itemId);
    }
}
