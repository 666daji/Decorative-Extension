package org.dfoodexpand.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.PicnicBasketBlock;
import org.dfoodexpand.block.ShelfBlock;
import org.dfoodexpand.block.entity.*;

public class ModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DFoodExpand.MOD_ID);

    public static final RegistryObject<BlockEntityType<HangingHookBlockEntity>> HANGING_HOOK =
            BLOCK_ENTITY_TYPES.register("hanging_hook",
                    () -> BlockEntityType.Builder.of(
                            HangingHookBlockEntity::new,
                            ModBlocks.IRON_HANGING_HOOK.get(),
                            ModBlocks.COPPER_HANGING_HOOK.get(),
                            ModBlocks.IRON_RACK_HANGING_HOOK.get(),
                            ModBlocks.COPPER_RACK_HANGING_HOOK.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<PicnicBasketBlockEntity>> PICNIC_BASKET =
            BLOCK_ENTITY_TYPES.register("picnic_basket",
                    () -> BlockEntityType.Builder.of(
                            PicnicBasketBlockEntity::new,
                            PicnicBasketBlock.getAll()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<HookBlockEntity>> HOOK =
            BLOCK_ENTITY_TYPES.register("hook",
                    () -> BlockEntityType.Builder.of(
                            HookBlockEntity::new,
                            ModBlocks.HOOK.get()
                    ).build(null));;

    public static final RegistryObject<BlockEntityType<EggCartonBlockEntity>> EGG_CARTON =
            BLOCK_ENTITY_TYPES.register("egg_carton", () -> BlockEntityType.Builder.of(
                    EggCartonBlockEntity::new, ModBlocks.EGG_CARTON.get()).build(null));

    public static final RegistryObject<BlockEntityType<ShelfBlockEntity>> SHELF =
            BLOCK_ENTITY_TYPES.register("shelf", () -> BlockEntityType.Builder.of(
                    ShelfBlockEntity::new, ModBlocks.WOODEN_SHELF.get()).build(null));

    public static void registerAll(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}