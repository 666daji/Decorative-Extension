package org.dfoodexpand.client.config;

import org.dfoodexpand.DFoodExpand;
import org.twcore.api.config.ConfigInfluencer;
import org.twcore.api.config.ConfigType;
import org.twcore.api.config.TwConfig;
import java.util.List;

/** Client-only render configuration registered through TW Core's client registration event. */
public final class ClientConfigs {
    private static ConfigType<HookRenderConfig> hook;
    private static ConfigType<EggCartonRenderConfig> eggCarton;
    private static ConfigType<HangingHookRenderConfig> hangingHook;
    private static ConfigType<SignHangingRenderConfig> signHanging;
    private ClientConfigs() {}
    public static void register() {
        TwConfig config = TwConfig.forMod(DFoodExpand.MOD_ID);
        hook = ConfigType.of("HookRender", HookRenderConfig.CODEC, HookRenderConfig.DEFAULT, null, ConfigInfluencer.ConfigSide.CLIENT);
        eggCarton = ConfigType.of("EggCartonRender", EggCartonRenderConfig.CODEC, EggCartonRenderConfig.DEFAULT, null, ConfigInfluencer.ConfigSide.CLIENT);
        hangingHook = ConfigType.of("HangingHookRender", HangingHookRenderConfig.CODEC, HangingHookRenderConfig.DEFAULT, null, ConfigInfluencer.ConfigSide.CLIENT);
        signHanging = ConfigType.of("SignHangingRender", SignHangingRenderConfig.CODEC, SignHangingRenderConfig.DEFAULT, null, ConfigInfluencer.ConfigSide.CLIENT);
        config.registerClientConfig(hook); config.registerClientConfig(eggCarton); config.registerClientConfig(hangingHook); config.registerClientConfig(signHanging);
    }
    public static HookRenderConfig hook() { return org.twcore.api.config.TwConfig.get(DFoodExpand.MOD_ID, hook); }
    public static EggCartonRenderConfig eggCarton() { return org.twcore.api.config.TwConfig.get(DFoodExpand.MOD_ID, eggCarton); }
    public static HangingHookRenderConfig hangingHook() { return org.twcore.api.config.TwConfig.get(DFoodExpand.MOD_ID, hangingHook); }
    public static SignHangingRenderConfig signHanging() { return org.twcore.api.config.TwConfig.get(DFoodExpand.MOD_ID, signHanging); }
}
