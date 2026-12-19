package org.dfoodexpand.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.twcore.api.config.ConfigInfluencer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 野餐篮可放物品的配置。
 * <p>
 * 野餐篮只有一格，同一时刻只能放一种物品，但允许叠放至该物品的数量上限；数量上限同时
 * 决定客户端需要几套摆放模型（每件一层的组合）。判定由
 * {@link org.dfoodexpand.block.PicnicBasketBlock} 执行，模型清单由客户端的
 * {@code ModModelLoader} 在模型加载阶段读取。
 * </p>
 *
 * @param items 可放物品清单，每项附带该物品的数量上限
 */
public record PicnicBasketContentConfig(List<PicnicBasketContentConfig.Entry> items) {
    /**
     * 可放物品清单中的一条。
     *
     * @param item     物品 ID
     * @param maxCount 篮中该物品的数量上限，同时决定需要预载几套摆放模型
     */
    public record Entry(ResourceLocation item, int maxCount) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("max_count").forGetter(Entry::maxCount)
        ).apply(instance, Entry::new));
    }

    /** 默认可放物品：多数物品六件一组，面包单层四件。 */
    private static final List<Entry> BUILT_IN_ITEMS = List.of(
            new Entry(new ResourceLocation("minecraft", "salmon"), 6),
            new Entry(new ResourceLocation("minecraft", "cooked_salmon"), 6),
            new Entry(new ResourceLocation("minecraft", "glow_berries"), 6),
            new Entry(new ResourceLocation("minecraft", "carrot"), 6),
            new Entry(new ResourceLocation("minecraft", "golden_carrot"), 6),
            new Entry(new ResourceLocation("minecraft", "sweet_berries"), 6),
            new Entry(new ResourceLocation("minecraft", "bread"), 4),
            new Entry(new ResourceLocation("minecraft", "apple"), 6),
            new Entry(new ResourceLocation("minecraft", "golden_apple"), 6),
            new Entry(new ResourceLocation("minecraft", "beetroot"), 6),
            new Entry(new ResourceLocation("minecraft", "potato"), 6),
            new Entry(new ResourceLocation("minecraft", "baked_potato"), 6),
            new Entry(new ResourceLocation("minecraft", "cod"), 6),
            new Entry(new ResourceLocation("minecraft", "cooked_cod"), 6),
            new Entry(new ResourceLocation("minecraft", "chorus_fruit"), 6)
    );

    public static final Codec<PicnicBasketContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Entry.CODEC.listOf().fieldOf("items").forGetter(PicnicBasketContentConfig::items)
    ).apply(instance, PicnicBasketContentConfig::new));

    /**
     * 默认值生成器。合并内置清单与其他模组提交的物品，同一物品以后提交的数量为准。
     * <p>
     * 影响器载荷须为 {@code Map<String, Integer>}：键为物品 ID、值为数量上限，其他模组借此
     * 让自有物品可以放进野餐篮。载荷类型不符时忽略该影响器。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, PicnicBasketContentConfig> DEFAULT = influencers -> {
        Map<ResourceLocation, Integer> merged = new LinkedHashMap<>();
        for (Entry item : BUILT_IN_ITEMS) {
            merged.put(item.item(), item.maxCount());
        }

        for (ConfigInfluencer<?> influencer : influencers) {
            if (!(influencer.payload() instanceof Map<?, ?> payload)) {
                continue;
            }
            for (Map.Entry<?, ?> entry : payload.entrySet()) {
                if (entry.getKey() instanceof String itemId && entry.getValue() instanceof Integer maxCount) {
                    ResourceLocation identifier = ResourceLocation.tryParse(itemId);

                    // 非法物品 ID 直接跳过，避免把无效条目写进配置
                    if (identifier != null) {
                        merged.put(identifier, maxCount);
                    }
                }
            }
        }

        List<Entry> items = new ArrayList<>();
        merged.forEach((item, maxCount) -> items.add(new Entry(item, maxCount)));
        return new PicnicBasketContentConfig(items);
    };

    /**
     * 读取物品在野餐篮中的数量上限。
     *
     * @param item 待检查的物品
     * @return 数量上限；物品不可放入时返回 0
     */
    public int maxCount(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        for (Entry entry : this.items) {
            if (entry.item().equals(id)) {
                return entry.maxCount();
            }
        }
        return 0;
    }
}
