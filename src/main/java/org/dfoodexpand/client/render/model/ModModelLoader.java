package org.dfoodexpand.client.render.model;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.config.PicnicBasketContentConfig;


public class ModModelLoader {
    /**
     * 存储所有需要加载的模型标识符。
     */
    public static void initModels(ModelEvent.RegisterAdditional event) {
        for (ResourceLocation modelId : ClientConfigs.eggCarton().customModels()) {
            event.register(modelId);
        }
        for (PicnicBasketContentConfig.Entry entry : ModConfigs.picnicBasketContent().items()) {
            Item item = BuiltInRegistries.ITEM.get(entry.item());
            if (item == null || item == net.minecraft.world.item.Items.AIR) continue;
            for (int count = 1; count <= entry.maxCount(); count++) {
                event.register(createBasketPlaceModel(item, count));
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
