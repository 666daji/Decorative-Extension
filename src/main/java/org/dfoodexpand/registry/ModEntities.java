package org.dfoodexpand.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.entity.ChairEntity;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DFoodExpand.MOD_ID);

    public static final RegistryObject<EntityType<ChairEntity>> CHAIR =
            ENTITY_TYPES.register("chair",
                    () -> EntityType.Builder.<ChairEntity>of(ChairEntity::new, MobCategory.MISC)
                            .sized(0.0F, 0.0F)
                            .setTrackingRange(10)
                            .setUpdateInterval(1)
                            .build(DFoodExpand.MOD_ID + ":chair"));

    public static void registerAll(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}