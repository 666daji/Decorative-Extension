package org.dfoodexpand.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.dfoodexpand.DFoodExpand;

import java.util.Objects;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DFoodExpand.MOD_ID);

    // 挂钩
    public static final RegistryObject<Item> IRON_HANGING_HOOK = registerItem(ModBlocks.IRON_HANGING_HOOK, new Item.Properties());
    public static final RegistryObject<Item> COPPER_HANGING_HOOK = registerItem(ModBlocks.COPPER_HANGING_HOOK, new Item.Properties());
    public static final RegistryObject<Item> IRON_RACK_HANGING_HOOK = registerItem(ModBlocks.IRON_RACK_HANGING_HOOK, new Item.Properties());
    public static final RegistryObject<Item> COPPER_RACK_HANGING_HOOK = registerItem(ModBlocks.COPPER_RACK_HANGING_HOOK, new Item.Properties());

    // 野餐篮
    public static final RegistryObject<Item> PICNIC_BASKET = registerItem(ModBlocks.PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> WHITE_PICNIC_BASKET = registerItem(ModBlocks.WHITE_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> ORANGE_PICNIC_BASKET = registerItem(ModBlocks.ORANGE_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> MAGENTA_PICNIC_BASKET = registerItem(ModBlocks.MAGENTA_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> LIGHT_BLUE_PICNIC_BASKET = registerItem(ModBlocks.LIGHT_BLUE_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> YELLOW_PICNIC_BASKET = registerItem(ModBlocks.YELLOW_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> LIME_PICNIC_BASKET = registerItem(ModBlocks.LIME_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> PINK_PICNIC_BASKET = registerItem(ModBlocks.PINK_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> GRAY_PICNIC_BASKET = registerItem(ModBlocks.GRAY_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> LIGHT_GRAY_PICNIC_BASKET = registerItem(ModBlocks.LIGHT_GRAY_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> CYAN_PICNIC_BASKET = registerItem(ModBlocks.CYAN_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> PURPLE_PICNIC_BASKET = registerItem(ModBlocks.PURPLE_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> BLUE_PICNIC_BASKET = registerItem(ModBlocks.BLUE_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> BROWN_PICNIC_BASKET = registerItem(ModBlocks.BROWN_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> GREEN_PICNIC_BASKET = registerItem(ModBlocks.GREEN_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> RED_PICNIC_BASKET = registerItem(ModBlocks.RED_PICNIC_BASKET, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> BLACK_PICNIC_BASKET = registerItem(ModBlocks.BLACK_PICNIC_BASKET, new Item.Properties().stacksTo(1));

    // 椅子
    public static final RegistryObject<Item> BIRCH_CHAIR = registerItem(ModBlocks.BIRCH_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> JUNGLE_CHAIR = registerItem(ModBlocks.JUNGLE_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> ACACIA_CHAIR = registerItem(ModBlocks.ACACIA_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> OAK_CHAIR = registerItem(ModBlocks.OAK_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> DARK_OAK_CHAIR = registerItem(ModBlocks.DARK_OAK_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> CHERRY_CHAIR = registerItem(ModBlocks.CHERRY_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> SPRUCE_CHAIR = registerItem(ModBlocks.SPRUCE_CHAIR, new Item.Properties().stacksTo(1));
    public static final RegistryObject<Item> BAMBOO_CHAIR = registerItem(ModBlocks.BAMBOO_CHAIR, new Item.Properties().stacksTo(1));

    // 钩子
    public static final RegistryObject<Item> HOOK = registerItem(ModBlocks.HOOK, new Item.Properties());

    public static final RegistryObject<Item> EGG_CARTON = registerItem(ModBlocks.EGG_CARTON, new Item.Properties());

    public static final RegistryObject<Item> WOODEN_SHELF = registerItem(ModBlocks.WOODEN_SHELF, new Item.Properties().stacksTo(1));

    private static RegistryObject<Item> registerItem(RegistryObject<Block> block) {
        return registerItem(block, new Item.Properties());
    }


    private static RegistryObject<Item> registerItem(RegistryObject<Block> block, Item.Properties settings) {
        return ITEMS.register(Objects.requireNonNull(block.getId()).getPath(), () -> new BlockItem(block.get(), settings));
    }

    public static void registerAll(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}