package org.dfoodexpand.registry;

import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingHandler;

public class RegistryInit {
    public static void init() {
        ModBlocks.registerAll();
        ModItems.registerAll();
        ModBlockEntityTypes.registerAll();
        ModEntities.registerAll();
        ModItemGroups.RegistryModItemGroups();

        SignHanging.init();
        SignHangingHandler.register();
    }
}
