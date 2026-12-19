package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.dfoodexpand.DFoodExpand;
import org.twcore.api.config.ConfigInfluencer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * 鸡蛋盒内物品的摆放参数配置。
 * <p>
 * 盒内可放八个物品，各物品的模型尺寸不一，需要单独给出摆放参数；本配置维护一张参数表，
 * 表中已登记的物品按各自参数摆放，未登记的物品使用兜底参数。摆放位置按容器朝向换算，
 * 与盒子自身的朝向无关。哪些物品能放进盒中由
 * {@link org.dfoodexpand.config.EggCartonContentConfig} 决定。
 * </p>
 *
 * @param fallback 未登记物品使用的兜底参数
 * @param items    已登记物品的参数表
 */
public record EggCartonRenderConfig(Placement fallback, List<EggCartonRenderConfig.Entry> items) {
    /**
     * 单个物品在盒内的摆放参数。
     * <p>
     * 位置由 4×4 网格按容器朝向取舍而来：{@code grid} 决定网格等分数，各朝向的整体偏移与
     * 四个槽位组的局部偏移共同决定物品的落点。
     * </p>
     *
     * @param grid         摆放网格的等分数，4 表示按 4×4 网格定位
     * @param scale        模型缩放倍数
     * @param heightOffset 物品相对盒底的高度
     * @param north        朝北时的整体水平偏移
     * @param south        朝南时的整体水平偏移
     * @param west         朝西时的整体水平偏移
     * @param east         朝东时的整体水平偏移
     * @param group0       第 1 个槽位组的局部偏移与间距
     * @param group1       第 2 个槽位组的局部偏移与间距
     * @param group2       第 3 个槽位组的局部偏移与间距
     * @param group3       第 4 个槽位组的局部偏移与间距
     * @param customModel  专用模型 ID，为空时按物品对应的方块模型渲染
     */
    public record Placement(int grid, float scale, float heightOffset,
                            DirectionOffsets north, DirectionOffsets south,
                            DirectionOffsets west, DirectionOffsets east,
                            SlotOffsets group0, SlotOffsets group1,
                            SlotOffsets group2, SlotOffsets group3,
                            Optional<ResourceLocation> customModel) {
        public static final Codec<Placement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("grid").forGetter(Placement::grid),
                Codec.FLOAT.fieldOf("scale").forGetter(Placement::scale),
                Codec.FLOAT.fieldOf("height_offset").forGetter(Placement::heightOffset),
                DirectionOffsets.CODEC.fieldOf("north").forGetter(Placement::north),
                DirectionOffsets.CODEC.fieldOf("south").forGetter(Placement::south),
                DirectionOffsets.CODEC.fieldOf("west").forGetter(Placement::west),
                DirectionOffsets.CODEC.fieldOf("east").forGetter(Placement::east),
                SlotOffsets.CODEC.fieldOf("group0").forGetter(Placement::group0),
                SlotOffsets.CODEC.fieldOf("group1").forGetter(Placement::group1),
                SlotOffsets.CODEC.fieldOf("group2").forGetter(Placement::group2),
                SlotOffsets.CODEC.fieldOf("group3").forGetter(Placement::group3),
                ResourceLocation.CODEC.optionalFieldOf("custom_model").forGetter(Placement::customModel)
        ).apply(instance, Placement::new));

        /**
         * 读取指定槽位所属分组的局部偏移。
         *
         * @param index 槽位索引，取值 0 至 7
         * @return 该槽位所属分组的偏移参数
         */
        public SlotOffsets group(int index) {
            return switch (index % 4) {
                case 0 -> group0;
                case 1 -> group1;
                case 2 -> group2;
                default -> group3;
            };
        }
    }

    /**
     * 某一朝向下的整体水平偏移。
     *
     * @param x 沿 X 轴的偏移量
     * @param z 沿 Z 轴的偏移量
     */
    public record DirectionOffsets(float x, float z) {
        public static final Codec<DirectionOffsets> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("x").forGetter(DirectionOffsets::x),
                Codec.FLOAT.fieldOf("z").forGetter(DirectionOffsets::z)
        ).apply(instance, DirectionOffsets::new));
    }

    /**
     * 同一排四个槽位共用的局部偏移与间距。
     * <p>
     * U 为长边方向、V 为短边方向，两者相对容器自身朝向而言；间距用于拉开前后两排物品。
     * </p>
     *
     * @param u   沿 U 方向的偏移量
     * @param v   沿 V 方向的偏移量
     * @param gap 该槽位与另一排对应槽位之间的间距
     */
    public record SlotOffsets(float u, float v, float gap) {
        public static final Codec<SlotOffsets> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("u").forGetter(SlotOffsets::u),
                Codec.FLOAT.fieldOf("v").forGetter(SlotOffsets::v),
                Codec.FLOAT.fieldOf("gap").forGetter(SlotOffsets::gap)
        ).apply(instance, SlotOffsets::new));
    }

    /**
     * 摆放参数表中的一条：某个物品使用哪一组摆放参数。
     *
     * @param item      物品 ID
     * @param placement 该物品在盒内的摆放参数
     */
    public record Entry(ResourceLocation item, Placement placement) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Entry::item),
                Placement.CODEC.fieldOf("placement").forGetter(Entry::placement)
        ).apply(instance, Entry::new));

        /**
         * 在参数表中查找物品对应的摆放参数。
         *
         * @param entries 参数表
         * @param item    待查找的物品
         * @return 表中首个匹配项的摆放参数，未登记时返回 {@code null}
         */
        public static Placement find(List<Entry> entries, Item item) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            for (Entry entry : entries) {
                if (entry.item().equals(id)) {
                    return entry.placement();
                }
            }
            return null;
        }
    }

    public static final Codec<EggCartonRenderConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Placement.CODEC.fieldOf("fallback").forGetter(EggCartonRenderConfig::fallback),
            Entry.CODEC.listOf().fieldOf("items").forGetter(EggCartonRenderConfig::items)
    ).apply(instance, EggCartonRenderConfig::new));

    /** 海龟蛋的原版模型不按方块的一格摆放，需要以完整模型单独渲染。 */
    private static final ResourceLocation TURTLE_EGG_MODEL = new ResourceLocation(DFoodExpand.MOD_ID, "block/turtle_egg");

    private static final Placement EGG_PLACEMENT = new Placement(
            4, 1.0F, 0.02F,
            new DirectionOffsets(-0.53F, -0.48F),
            new DirectionOffsets(-0.5F, -0.5F),
            new DirectionOffsets(-0.5F, -0.47F),
            new DirectionOffsets(-0.52F, -0.5F),
            new SlotOffsets(0.02F, 0.01F, 0.025F),
            new SlotOffsets(0.025F, 0.01F, 0.025F),
            new SlotOffsets(0.0F, 0.01F, 0.025F),
            new SlotOffsets(0.0F, 0.01F, 0.025F),
            Optional.empty()
    );

    private static final Placement TURTLE_EGG_PLACEMENT = new Placement(
            4, 1.0F, 0.02F,
            new DirectionOffsets(-0.5F, -0.5F),
            new DirectionOffsets(-0.48F, -0.52F),
            new DirectionOffsets(-0.47F, -0.5F),
            new DirectionOffsets(-0.5F, -0.52F),
            new SlotOffsets(0.02F, 0.01F, 0.025F),
            new SlotOffsets(0.025F, 0.01F, 0.025F),
            new SlotOffsets(0.0F, 0.01F, 0.025F),
            new SlotOffsets(0.0F, 0.01F, 0.025F),
            Optional.of(TURTLE_EGG_MODEL)
    );

    /**
     * 默认值生成器。内置鸡蛋与海龟蛋的参数，再合并其他模组提交的参数条目，
     * 同一物品以后提交者为准。
     * <p>
     * 影响器载荷须为 {@link Entry} 或 {@code List<Entry>}：其他模组借此登记自有物品在盒内的
     * 摆放参数。载荷类型不符时忽略该影响器。
     * </p>
     */
    public static final Function<List<ConfigInfluencer<?>>, EggCartonRenderConfig> DEFAULT = influencers -> {
        Map<ResourceLocation, Placement> merged = new LinkedHashMap<>();
        merged.put(new ResourceLocation("minecraft", "egg"), EGG_PLACEMENT);
        merged.put(new ResourceLocation("minecraft", "turtle_egg"), TURTLE_EGG_PLACEMENT);

        for (ConfigInfluencer<?> influencer : influencers) {
            Object payload = influencer.payload();
            if (payload instanceof Entry entry) {
                merged.put(entry.item(), entry.placement());
            } else if (payload instanceof List<?> list) {
                for (Object element : list) {
                    if (element instanceof Entry entry) {
                        merged.put(entry.item(), entry.placement());
                    }
                }
            }
        }

        List<Entry> items = new ArrayList<>();
        merged.forEach((item, placement) -> items.add(new Entry(item, placement)));
        return new EggCartonRenderConfig(EGG_PLACEMENT, items);
    };

    /**
     * 读取物品在盒内的摆放参数。
     *
     * @param item 待渲染的物品
     * @return 该物品的摆放参数，未登记时返回兜底参数
     */
    public Placement renderFor(Item item) {
        Placement found = Entry.find(this.items, item);
        return found == null ? this.fallback : found;
    }

    /**
     * 收集本配置用到的全部专用模型 ID，供客户端在模型加载阶段预载。
     *
     * @return 专用模型 ID 列表，不含重复项
     */
    public List<ResourceLocation> customModels() {
        Set<ResourceLocation> models = new LinkedHashSet<>();
        this.fallback.customModel().ifPresent(models::add);
        for (Entry entry : this.items) {
            entry.placement().customModel().ifPresent(models::add);
        }
        return new ArrayList<>(models);
    }
}
