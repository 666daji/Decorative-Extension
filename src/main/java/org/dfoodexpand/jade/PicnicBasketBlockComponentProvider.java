package org.dfoodexpand.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.PicnicBasketBlock;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class PicnicBasketBlockComponentProvider implements IBlockComponentProvider {
    public static final ResourceLocation ID = DFoodExpand.createResourceLocation(DFoodExpand.MOD_ID, "picnic_basket");

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockState state = blockAccessor.getBlockState();
        boolean current = state.getValue(PicnicBasketBlock.IS_OPEN);
        boolean haveCarpet = state.getBlock() instanceof PicnicBasketBlock block && block.dyedCarpet != null;

        if (!current) {
            iTooltip.add(Component.translatable("jade.dfood_expand.basket.open"));
        }

        if (!haveCarpet && current) {
            iTooltip.add(Component.translatable("jade.dfood_expand.basket.add_carpet"));
        }

        if (haveCarpet && current) {
            iTooltip.add(Component.translatable("jade.dfood_expand.basket.remove_carpet"));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return ID;
    }
}
