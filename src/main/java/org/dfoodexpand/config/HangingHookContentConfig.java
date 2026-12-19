package org.dfoodexpand.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.twcore.api.config.ConfigInfluencer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 横杆钩可挂物品的配置。
 * <p>
 * 横杆钩沿朝向分为四个挂点，本配置维护"哪些物品能挂上去"以及每件物品是否需要向下多占
 * 一格：需要时挂点下方必须为空气，否则无法悬挂，且下方被方块占据时已挂的物品会掉落。
 * 判定由 {@link org.dfoodexpand.block.HangingHookBlock} 执行；物品挂上之后的姿态由客户端的
 * {@code HangingHookRenderConfig} 决定。
 * </p>
 *
 * @param items 可挂物品清单，每项附带该物品的悬挂属性
 */
public record HangingHookContentConfig(List<HangingHookContentConfig.Entry> items) {
    /**
     * 可挂物品清单中的一条。
     *
     * @param item          物品 ID
     * @param twoBlockSpace 是否需要占用横杆下方的一格空间，需要时下方必须为空气
     */
    public record Entry(ResourceLocation item, boolean twoBlockSpace) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.BOOL.fieldOf("two_block_space").forGetter(Entry::twoBlockSpace)
        ).apply(instance, Entry::new));
    }

    /** 默认可挂物品。鲑鱼与熟鲑鱼体型较大，需要向下多占一格。 */
    private static final List<Entry> BUILT_IN_ITEMS = List.of(
            new Entry(new ResourceLocation("minecraft", "cod"), false),
            new Entry(new ResourceLocation("minecraft", "cooked_cod"), false),
            new Entry(new ResourceLocation("minecraft", "salmon"), true),
            new Entry(new ResourceLocation("minecraft", "cooked_salmon"), true),
            new Entry(new ResourceLocation("minecraft", "tropical_fish"), false)
    );

    public static final Codec<HangingHookContentConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Entry.CODEC.listOf().fieldOf("items").forGetter(HangingHookContentConfig::items)
    ).apply(instance, HangingHookContentConfig::new));

    /**
     * 默认值生成器。合并内置清单与其他模组提交的物品标识符，同一物品以先出现的条目为准。
     * <p>
     * 影响器载荷须为 {@code List<ResourceLocation>}：其他模组借此让自有物品可以挂上横杆钩，
     * 这些物品一律按不需要额外空间处理；需要额外空间的物品请直接修改配置文件中对应条目的
     * {@code two_block_space}。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, HangingHookContentConfig> DEFAULT = influencers -> {
        Map<ResourceLocation, Entry> merged = new LinkedHashMap<>();
        for (Entry item : BUILT_IN_ITEMS) {
            merged.put(item.item(), item);
        }

        for (ConfigInfluencer<?> influencer : influencers) {
            if (!(influencer.payload() instanceof List<?> payload)) {
                continue;
            }
            for (Object element : payload) {
                if (element instanceof ResourceLocation itemId) {
                    merged.putIfAbsent(itemId, new Entry(itemId, false));
                }
            }
        }

        return new HangingHookContentConfig(new ArrayList<>(merged.values()));
    };

    /**
     * 判断物品能否挂到横杆钩上。
     *
     * @param stack 待检查的物品堆叠
     * @return 在可挂清单中时返回 {@code true}
     */
    public boolean allows(ItemStack stack) {
        return find(stack) != null;
    }

    /**
     * 判断物品是否需要占用横杆下方的一格空间。
     *
     * @param stack 待检查的物品堆叠
     * @return 需要额外空间时返回 {@code true}
     */
    public boolean needsTwoBlockSpace(ItemStack stack) {
        Entry found = find(stack);
        return found != null && found.twoBlockSpace();
    }

    private Entry find(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        for (Entry item : this.items) {
            if (item.item().equals(id)) {
                return item;
            }
        }
        return null;
    }
}
