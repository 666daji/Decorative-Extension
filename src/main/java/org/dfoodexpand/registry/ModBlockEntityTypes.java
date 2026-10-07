package org.dfoodexpand.registry;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dfood.DecorativeFood;
import org.dfoodexpand.block.PicnicBasketBlock;
import org.dfoodexpand.block.entity.*;

public class ModBlockEntityTypes {
    public static final BlockEntityType<HangingHookBlockEntity> HANGING_HOOK = register("hanging_hook", BlockEntityType.Builder.create(
            HangingHookBlockEntity::new, ModBlocks.IRON_HANGING_HOOK, ModBlocks.COPPER_HANGING_HOOK,
            ModBlocks.IRON_RACK_HANGING_HOOK, ModBlocks.COPPER_RACK_HANGING_HOOK
    ));

    public static final BlockEntityType<PicnicBasketBlockEntity> PICNIC_BASKET = register("picnic_basket", BlockEntityType.Builder.create(
            PicnicBasketBlockEntity::new, PicnicBasketBlock.getAll()
    ));

    public static final BlockEntityType<HookBlockEntity> HOOK = register("hook", BlockEntityType.Builder.create(
            HookBlockEntity::new, ModBlocks.HOOK));

    public static final BlockEntityType<EggCartonBlockEntity> EGG_CARTON = register("egg_carton", BlockEntityType.Builder.create(
            EggCartonBlockEntity::new, ModBlocks.EGG_CARTON));

    public static final BlockEntityType<ShelfBlockEntity> SHELF = register("shelf", BlockEntityType.Builder.create(
            ShelfBlockEntity::new,
            ModBlocks.WOODEN_SHELF
    ));

    private static <T extends BlockEntity> BlockEntityType<T> register(String id, BlockEntityType.Builder<T> builder) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, new Identifier(DecorativeFood.MOD_ID, id), builder.build(null));
    }

    public static void registerAll() {}
}
