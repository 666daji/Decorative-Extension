package org.dfoodexpand.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.dfoodexpand.DFoodExpand;

public class ModItemTags {
    public static final TagKey<Item> HANGABLE_ITEMS = ofItem("hangable_items");
    public static final TagKey<Item> EGG_CARTON_ITEMS = ofItem("egg_carton_items");

    private static TagKey<Item> ofItem(String id) {
        return TagKey.of(RegistryKeys.ITEM, new Identifier(DFoodExpand.MOD_ID, id));
    }
}
