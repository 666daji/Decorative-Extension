package org.dfoodexpand.registry;

import net.minecraftforge.eventbus.api.IEventBus;

public class RegistryInit {
    public static void init(IEventBus modEventBus) {
        ModBlocks.registerAll(modEventBus);
        ModItems.registerAll(modEventBus);
        ModBlockEntityTypes.registerAll(modEventBus);
        ModEntities.registerAll(modEventBus);
        ModItemGroups.registerAll(modEventBus);
    }
}
