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
 * 木架子可放物品的配置。
 * <p>
 * 木架子有两个槽位，每槽一件。除清单中的物品外，花盆默认也可以放上去，并支持把花插入
 * 架上已有的空花盆；花盆与花的对应关系取自原版数据，不在本配置中重复声明。判定由
 * {@link org.dfoodexpand.block.entity.ShelfBlockEntity} 执行。
 * </p>
 *
 * @param items           允许直接放到架子上的物品 ID 列表
 * @param allowFlowerPots 是否允许放置花盆并往空花盆中插花
 */
public record ShelfContentConfig(List<ResourceLocation> items, boolean allowFlowerPots) {
    /** 默认清单为空：架子上的物品全部经影响器或配置文件追加。 */
    private static final List<ResourceLocation> BUILT_IN_ITEMS = List.of();

    public static final Codec<ShelfContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.listOf().fieldOf("items").forGetter(ShelfContentConfig::items),
            Codec.BOOL.fieldOf("allow_flower_pots").forGetter(ShelfContentConfig::allowFlowerPots)
    ).apply(instance, ShelfContentConfig::new));

    /**
     * 默认值生成器。合并内置清单与其他模组提交的物品标识符；花盆默认允许。
     * <p>
     * 影响器载荷须为 {@code List<ResourceLocation>}：其他模组借此让自有方块物品可以摆到架子上。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, ShelfContentConfig> DEFAULT =
            influencers -> new ShelfContentConfig(ContentItems.merge(BUILT_IN_ITEMS, influencers), true);

    /**
     * 判断物品是否在架子的可放清单中。
     * <p>
     * 本方法只查清单，花盆是否可放由 {@link #allowFlowerPots()} 与花盆判定共同决定。
     * </p>
     *
     * @param item 待检查的物品
     * @return 在清单中时返回 {@code true}
     */
    public boolean allowsItem(Item item) {
        return this.items.contains(BuiltInRegistries.ITEM.getKey(item));
    }
}
