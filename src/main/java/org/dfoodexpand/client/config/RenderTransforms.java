package org.dfoodexpand.client.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;

public final class RenderTransforms {
    private RenderTransforms() {}
    public static void apply(Item item, Map<ResourceLocation, RenderTransform> transforms, PoseStack pose) {
        RenderTransform transform = transforms.get(BuiltInRegistries.ITEM.getKey(item));
        if (transform != null) transform.apply(pose);
    }
}
