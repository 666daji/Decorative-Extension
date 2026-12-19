package org.dfoodexpand.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.ChairBlock;
import org.dfoodexpand.block.HangingHookBlock;
import org.dfoodexpand.block.HookBlock;
import org.dfoodexpand.block.EggCartonBlock;
import org.dfoodexpand.block.PicnicBasketBlock;
import org.dfoodexpand.block.ShelfBlock;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DFoodExpand.MOD_ID);

    // 挂钩
    public static final RegistryObject<Block> IRON_HANGING_HOOK = register("iron_hanging_hook",
            () -> new HangingHookBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 3.0F).sound(SoundType.COPPER).noOcclusion()));
    public static final RegistryObject<Block> COPPER_HANGING_HOOK = register("copper_hanging_hook",
            () -> new HangingHookBlock(Block.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0F, 6.0F).sound(SoundType.COPPER).noOcclusion()));
    public static final RegistryObject<Block> IRON_RACK_HANGING_HOOK = register("iron_rack_hanging_hook",
            () -> new HangingHookBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> COPPER_RACK_HANGING_HOOK = register("copper_rack_hanging_hook",
            () -> new HangingHookBlock(Block.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0F, 6.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> PICNIC_BASKET = register("picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion(), null));

    // 野餐篮
    public static final RegistryObject<Block> WHITE_PICNIC_BASKET = register("white_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.WHITE_CARPET));
    public static final RegistryObject<Block> ORANGE_PICNIC_BASKET = register("orange_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.ORANGE_CARPET));
    public static final RegistryObject<Block> MAGENTA_PICNIC_BASKET = register("magenta_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.MAGENTA_CARPET));
    public static final RegistryObject<Block> LIGHT_BLUE_PICNIC_BASKET = register("light_blue_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.LIGHT_BLUE_CARPET));
    public static final RegistryObject<Block> YELLOW_PICNIC_BASKET = register("yellow_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.YELLOW_CARPET));
    public static final RegistryObject<Block> LIME_PICNIC_BASKET = register("lime_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.LIME_CARPET));
    public static final RegistryObject<Block> PINK_PICNIC_BASKET = register("pink_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.PINK_CARPET));
    public static final RegistryObject<Block> GRAY_PICNIC_BASKET = register("gray_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.GRAY_CARPET));
    public static final RegistryObject<Block> LIGHT_GRAY_PICNIC_BASKET = register("light_gray_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.LIGHT_GRAY_CARPET));
    public static final RegistryObject<Block> CYAN_PICNIC_BASKET = register("cyan_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.CYAN_CARPET));
    public static final RegistryObject<Block> PURPLE_PICNIC_BASKET = register("purple_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.PURPLE_CARPET));
    public static final RegistryObject<Block> BLUE_PICNIC_BASKET = register("blue_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.BLUE_CARPET));
    public static final RegistryObject<Block> BROWN_PICNIC_BASKET = register("brown_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.BROWN_CARPET));
    public static final RegistryObject<Block> GREEN_PICNIC_BASKET = register("green_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.GREEN_CARPET));
    public static final RegistryObject<Block> RED_PICNIC_BASKET = register("red_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.RED_CARPET));
    public static final RegistryObject<Block> BLACK_PICNIC_BASKET = register("black_picnic_basket",
            () -> new PicnicBasketBlock(Block.Properties.copy(PICNIC_BASKET.get()), (WoolCarpetBlock) Blocks.BLACK_CARPET));

    // 椅子
    public static final RegistryObject<Block> BIRCH_CHAIR = register("birch_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.SAND).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> JUNGLE_CHAIR = register("jungle_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.DIRT).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> ACACIA_CHAIR = register("acacia_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> OAK_CHAIR = register("oak_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> DARK_OAK_CHAIR = register("dark_oak_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> CHERRY_CHAIR = register("cherry_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.0F, 2.0F).sound(SoundType.CHERRY_WOOD).noOcclusion()));
    public static final RegistryObject<Block> SPRUCE_CHAIR = register("spruce_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.PODZOL).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> BAMBOO_CHAIR = register("bamboo_chair",
            () -> new ChairBlock(Block.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.0F, 2.0F).sound(SoundType.BAMBOO_WOOD).noOcclusion()));

    // 钩子
    public static final RegistryObject<Block> HOOK = register("hook", () -> new HookBlock(Block.Properties.of()));

    public static final RegistryObject<Block> EGG_CARTON = register("egg_carton",
            () -> new EggCartonBlock(Block.Properties.of().mapColor(MapColor.WOOL).strength(1.0F, 1.0F).sound(SoundType.WOOL).noOcclusion()));

    public static final RegistryObject<Block> WOODEN_SHELF = register("wooden_shelf",
            () -> new ShelfBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 2.0F).sound(SoundType.WOOD).noOcclusion()));

    private static RegistryObject<Block> register(String id, Supplier<Block> blockSupplier) {
        return BLOCKS.register(id, blockSupplier);
    }

    public static void registerAll(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}