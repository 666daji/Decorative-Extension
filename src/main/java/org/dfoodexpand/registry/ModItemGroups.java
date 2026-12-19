package org.dfoodexpand.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.dfoodexpand.DFoodExpand;

public class ModItemGroups {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DFoodExpand.MOD_ID);

    public static final RegistryObject<CreativeModeTab> DFOOD_EXPAND_GROUP =
            CREATIVE_MODE_TABS.register("dfood_expand_group",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemgroup.dfood_expand"))
                            .icon(() -> new ItemStack(Items.BREAD))
                            .displayItems((parameters, output) -> {
                                output.accept(ModItems.IRON_HANGING_HOOK.get());
                                output.accept(ModItems.COPPER_HANGING_HOOK.get());
                                output.accept(ModItems.IRON_RACK_HANGING_HOOK.get());
                                output.accept(ModItems.COPPER_RACK_HANGING_HOOK.get());

                                output.accept(ModItems.PICNIC_BASKET.get());
                                output.accept(ModItems.WHITE_PICNIC_BASKET.get());
                                output.accept(ModItems.ORANGE_PICNIC_BASKET.get());
                                output.accept(ModItems.MAGENTA_PICNIC_BASKET.get());
                                output.accept(ModItems.LIGHT_BLUE_PICNIC_BASKET.get());
                                output.accept(ModItems.YELLOW_PICNIC_BASKET.get());
                                output.accept(ModItems.LIME_PICNIC_BASKET.get());
                                output.accept(ModItems.PINK_PICNIC_BASKET.get());
                                output.accept(ModItems.GRAY_PICNIC_BASKET.get());
                                output.accept(ModItems.LIGHT_GRAY_PICNIC_BASKET.get());
                                output.accept(ModItems.CYAN_PICNIC_BASKET.get());
                                output.accept(ModItems.PURPLE_PICNIC_BASKET.get());
                                output.accept(ModItems.BLUE_PICNIC_BASKET.get());
                                output.accept(ModItems.BROWN_PICNIC_BASKET.get());
                                output.accept(ModItems.GREEN_PICNIC_BASKET.get());
                                output.accept(ModItems.RED_PICNIC_BASKET.get());
                                output.accept(ModItems.BLACK_PICNIC_BASKET.get());

                                output.accept(ModItems.BIRCH_CHAIR.get());
                                output.accept(ModItems.JUNGLE_CHAIR.get());
                                output.accept(ModItems.ACACIA_CHAIR.get());
                                output.accept(ModItems.OAK_CHAIR.get());
                                output.accept(ModItems.DARK_OAK_CHAIR.get());
                                output.accept(ModItems.CHERRY_CHAIR.get());
                                output.accept(ModItems.SPRUCE_CHAIR.get());
                                output.accept(ModItems.BAMBOO_CHAIR.get());

                                output.accept(ModItems.HOOK.get());
                                output.accept(ModItems.EGG_CARTON.get());
                                output.accept(ModItems.WOODEN_SHELF.get());
                            })
                            .build());

    public static void registerAll(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
