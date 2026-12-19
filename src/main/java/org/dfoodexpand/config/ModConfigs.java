package org.dfoodexpand.config;

import org.dfoodexpand.DFoodExpand;
import org.twcore.api.config.ConfigType;
import org.twcore.api.config.TwConfig;

/** Common content configuration types backed by TW Core. */
public final class ModConfigs {
    public static final ConfigType<SignHangingContentConfig> SIGN_HANGING = ConfigType.of(
            "SignHanging", SignHangingContentConfig.CODEC, SignHangingContentConfig.DEFAULT, null);
    public static final ConfigType<EggCartonContentConfig> EGG_CARTON_CONTENT = ConfigType.of(
            "EggCartonContent", EggCartonContentConfig.CODEC, EggCartonContentConfig.DEFAULT, null);
    public static final ConfigType<HookContentConfig> HOOK_CONTENT = ConfigType.of(
            "HookContent", HookContentConfig.CODEC, HookContentConfig.DEFAULT, null);
    public static final ConfigType<HangingHookContentConfig> HANGING_HOOK_CONTENT = ConfigType.of(
            "HangingHookContent", HangingHookContentConfig.CODEC, HangingHookContentConfig.DEFAULT, null);
    public static final ConfigType<PicnicBasketContentConfig> PICNIC_BASKET_CONTENT = ConfigType.of(
            "PicnicBasketContent", PicnicBasketContentConfig.CODEC, PicnicBasketContentConfig.DEFAULT, null);
    public static final ConfigType<ShelfContentConfig> SHELF_CONTENT = ConfigType.of(
            "ShelfContent", ShelfContentConfig.CODEC, ShelfContentConfig.DEFAULT, null);

    private ModConfigs() {}

    /** Must be called after TwModManager registration in TwCoreRegisterEvent. */
    public static void registerAll() {
        TwConfig config = TwConfig.forMod(DFoodExpand.MOD_ID);
        config.registerConfig(SIGN_HANGING);
        config.registerConfig(EGG_CARTON_CONTENT);
        config.registerConfig(HOOK_CONTENT);
        config.registerConfig(HANGING_HOOK_CONTENT);
        config.registerConfig(PICNIC_BASKET_CONTENT);
        config.registerConfig(SHELF_CONTENT);
    }

    public static SignHangingContentConfig signHanging() { return TwConfig.get(DFoodExpand.MOD_ID, SIGN_HANGING); }
    public static EggCartonContentConfig eggCartonContent() { return TwConfig.get(DFoodExpand.MOD_ID, EGG_CARTON_CONTENT); }
    public static HookContentConfig hookContent() { return TwConfig.get(DFoodExpand.MOD_ID, HOOK_CONTENT); }
    public static HangingHookContentConfig hangingHookContent() { return TwConfig.get(DFoodExpand.MOD_ID, HANGING_HOOK_CONTENT); }
    public static PicnicBasketContentConfig picnicBasketContent() { return TwConfig.get(DFoodExpand.MOD_ID, PICNIC_BASKET_CONTENT); }
    public static ShelfContentConfig shelfContent() { return TwConfig.get(DFoodExpand.MOD_ID, SHELF_CONTENT); }
}
