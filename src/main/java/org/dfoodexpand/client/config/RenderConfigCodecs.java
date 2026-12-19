package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;

/** Shared codec helpers for per-item client render configuration. */
public final class RenderConfigCodecs {
    private RenderConfigCodecs() {}
    public static final Codec<Map<ResourceLocation, RenderTransform>> TRANSFORMS = Codec.unboundedMap(ResourceLocation.CODEC, RenderTransform.CODEC);
}
