package org.dfoodexpand;

import net.fabricmc.api.ModInitializer;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.registry.RegistryInit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.twcore.api.TwModManager;
import org.twcore.api.event.TwCoreRegisterEvent;

public class DFoodExpand implements ModInitializer {
    public static final String MOD_ID = "dfood_expand";
    public static final Logger LOGGER = LoggerFactory.getLogger("TW`s Decoration Extension");

    @Override
    public void onInitialize() {
        RegistryInit.init();
        TwCoreRegisterEvent.TW_CORE_REGISTRAR.register(DFoodExpand::register);

        LOGGER.info("TW`s Decoration Extension is initializing!");
    }

    /**
     * 向 TW Core 注册本模组。
     *
     * @see TwModManager
     */
    private static void register() {
        TwModManager.IMPL.register(MOD_ID, 1);
        ModConfigs.registerAll();
    }
}
