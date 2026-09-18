package org.dfoodexpand.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.dfoodexpand.DFoodExpand;

public class ModTags {
    public static final TagKey<Item> HANGABLE_ITEMS = ofItem("hangable_items");

    private static TagKey<Item> ofItem(String id) {
        return TagKey.create(Registries.ITEM, DFoodExpand.createResourceLocation(DFoodExpand.MOD_ID, id));
    }
}