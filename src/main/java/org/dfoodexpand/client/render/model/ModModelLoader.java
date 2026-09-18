package org.dfoodexpand.client.render.model;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.entity.PicnicBasketBlockEntity;

import java.util.ArrayList;
import java.util.List;

public class ModModelLoader {
    /**
     * 存储所有需要加载的模型标识符。
     */
    private static final List<ResourceLocation> MODELS_TO_LOAD = new ArrayList<>();

    public static void initModels(ModelEvent.RegisterAdditional event) {
        registryAllBasket();

        for (ResourceLocation modelId : MODELS_TO_LOAD) {
            event.register(modelId);
        }
    }

    private static void registryAllBasket() {
        for (Item item : PicnicBasketBlockEntity.CAN_PLACE_COUNT.keySet()) {
            int i = PicnicBasketBlockEntity.CAN_PLACE_COUNT.get(item);
            for (int l = 1; l < i + 1; l++) {
                MODELS_TO_LOAD.add(createBasketPlaceModel(item, l));
            }
        }
    }

    /**
     * 创建放置在野餐篮中的模型标识符。
     *
     * @param item 放置的物品
     * @param count 放置的数量
     * @return 对应的模型标识符
     */
    public static ResourceLocation createBasketPlaceModel(Item item, int count) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        if (itemId != null) {
            String nameSpace = itemId.getNamespace();
            String itemPath = itemId.getPath();

            return DFoodExpand.createResourceLocation(nameSpace, "basket/" + itemPath + "_" + count);
        }

        throw new IllegalArgumentException("Unknown item:" + item);
    }
}
