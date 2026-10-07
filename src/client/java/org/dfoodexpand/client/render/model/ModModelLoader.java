package org.dfoodexpand.client.render.model;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.config.PicnicBasketContentConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * 本模组按配置动态拼装模型的加载入口。
 * <p>
 * 两类模型不在资源包中逐个列出，而是在此按配置生成标识符后统一预载：
 * </p>
 * <ul>
 *     <li><b>野餐篮摆放模型</b>——每种可放物品按其数量上限各有一套模型，见
 *         {@link org.dfoodexpand.config.PicnicBasketContentConfig}。</li>
 *     <li><b>专用模型</b>——鸡蛋盒为部分物品指定了独立模型，见
 *         {@link org.dfoodexpand.client.config.EggCartonRenderConfig#customModels()}。</li>
 * </ul>
 * <p>
 * 本插件在资源重载时执行，此时容器内容配置与渲染配置均已由 TW Core 加载完毕。
 * </p>
 */
public class ModModelLoader implements ModelLoadingPlugin {
    /**
     * 存储所有需要加载的模型标识符。
     */
    private static final List<Identifier> MODELS_TO_LOAD = new ArrayList<>();

    @Override
    public void onInitializeModelLoader(Context context) {
        registryAllBasket();
        registryEggCartonSpecialModel();

        context.addModels(MODELS_TO_LOAD.toArray(new Identifier[0]));
    }

    private static void registryAllBasket() {
        for (PicnicBasketContentConfig.Entry item : ModConfigs.picnicBasketContent().items()) {
            for (int count = 1; count <= item.maxCount(); count++) {
                MODELS_TO_LOAD.add(createBasketPlaceModel(item.item(), count));
            }
        }
    }

    private static void registryEggCartonSpecialModel() {
        MODELS_TO_LOAD.addAll(ClientConfigs.eggCartonRender().customModels());
    }

    /**
     * 创建放置在野餐篮中的模型标识符。
     *
     * @param item  放置的物品 ID
     * @param count 放置的数量
     * @return 对应的模型标识符
     */
    public static Identifier createBasketPlaceModel(Identifier item, int count) {
        return new Identifier(item.getNamespace(), "basket/" + item.getPath() + "_" + count);
    }

    /**
     * 创建放置在野餐篮中的模型标识符。
     *
     * @param item  放置的物品
     * @param count 放置的数量
     * @return 对应的模型标识符
     */
    public static Identifier createBasketPlaceModel(Item item, int count) {
        return createBasketPlaceModel(Registries.ITEM.getId(item), count);
    }
}
