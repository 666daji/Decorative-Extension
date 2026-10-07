package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 物品模型的摆放姿态：自容器挂点算起的平移、旋转与缩放。
 * <p>
 * 本类型是各容器渲染配置共用的数据形状，本身不构成一份配置。各分量按固定顺序生效：
 * 先平移，再依次绕 X、Y、Z 轴旋转，最后整体缩放。分量坐标与方块坐标系一致，平移量 1.0
 * 表示一整格。
 * </p>
 *
 * @param translateX 沿 X 轴的平移量
 * @param translateY 沿 Y 轴的平移量
 * @param translateZ 沿 Z 轴的平移量
 * @param rotateX    绕 X 轴的旋转角度，单位度
 * @param rotateY    绕 Y 轴的旋转角度，单位度
 * @param rotateZ    绕 Z 轴的旋转角度，单位度
 * @param scale      模型缩放倍数，1 表示原始大小
 */
public record RenderTransform(float translateX, float translateY, float translateZ,
                              float rotateX, float rotateY, float rotateZ, float scale) {
    public static final Codec<RenderTransform> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("translate_x").forGetter(RenderTransform::translateX),
            Codec.FLOAT.fieldOf("translate_y").forGetter(RenderTransform::translateY),
            Codec.FLOAT.fieldOf("translate_z").forGetter(RenderTransform::translateZ),
            Codec.FLOAT.fieldOf("rotate_x").forGetter(RenderTransform::rotateX),
            Codec.FLOAT.fieldOf("rotate_y").forGetter(RenderTransform::rotateY),
            Codec.FLOAT.fieldOf("rotate_z").forGetter(RenderTransform::rotateZ),
            Codec.FLOAT.fieldOf("scale").forGetter(RenderTransform::scale)
    ).apply(instance, RenderTransform::new));

    /** 将标准方块模型的几何中心对齐到挂点：方块模型的原点落在方块的一角。 */
    public static final RenderTransform CENTER_BLOCK = new RenderTransform(
            -0.5F, -0.5F, -0.5F, 0.0F, 0.0F, 0.0F, 1.0F);

    /**
     * 平移并绕三轴旋转的姿态，缩放取默认值。
     */
    public static RenderTransform of(float x, float y, float z, float rotateX, float rotateY, float rotateZ) {
        return new RenderTransform(x, y, z, rotateX, rotateY, rotateZ, 1.0F);
    }

    /**
     * 姿态表中的一条：某个物品使用哪一种摆放姿态。
     *
     * @param item      物品 ID
     * @param transform 该物品的摆放姿态
     */
    public record Entry(Identifier item, RenderTransform transform) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("item").forGetter(Entry::item),
                RenderTransform.CODEC.fieldOf("transform").forGetter(Entry::transform)
        ).apply(instance, Entry::new));

        /**
         * 在姿态表中查找物品对应的姿态。
         *
         * @param entries 姿态表
         * @param item    待查找的物品
         * @return 表中首个匹配项的姿态，未登记时返回 {@code null}
         */
        public static RenderTransform find(List<Entry> entries, Item item) {
            Identifier id = Registries.ITEM.getId(item);
            for (Entry entry : entries) {
                if (entry.item().equals(id)) {
                    return entry.transform();
                }
            }
            return null;
        }

        /**
         * 合并内置姿态表与其他模组提交的姿态条目，同一物品以后提交者为准。
         * <p>
         * 影响器载荷可以是单个 {@link Entry}，也可以是它的列表；其余类型忽略。
         * </p>
         *
         * @param builtIn     内置姿态表
         * @param influencers 其他模组提交的影响器
         * @return 合并后的姿态表
         */
        public static List<Entry> merge(List<Entry> builtIn, List<ConfigInfluencer<?>> influencers) {
            Map<Identifier, RenderTransform> merged = new LinkedHashMap<>();
            for (Entry entry : builtIn) {
                merged.put(entry.item(), entry.transform());
            }

            for (ConfigInfluencer<?> influencer : influencers) {
                Object payload = influencer.payload();
                if (payload instanceof Entry entry) {
                    merged.put(entry.item(), entry.transform());
                } else if (payload instanceof List<?> list) {
                    for (Object element : list) {
                        if (element instanceof Entry entry) {
                            merged.put(entry.item(), entry.transform());
                        }
                    }
                }
            }

            List<Entry> entries = new ArrayList<>();
            merged.forEach((item, transform) -> entries.add(new Entry(item, transform)));
            return entries;
        }
    }
}
