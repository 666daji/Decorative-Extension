package org.dfoodexpand.config;

import org.dfoodexpand.DFoodExpand;
import org.twcore.api.config.ConfigInfluencer;
import org.twcore.api.config.ConfigType;
import org.twcore.api.config.TwConfig;

public final class ModConfigs {
    // ==================== 容器内容（双端通用） ====================

    /** 告示牌可悬挂物品的配置。 */
    public static final ConfigType<SignHangingContentConfig> SIGN_HANGING = ConfigType.of(
            "SignHanging",
            SignHangingContentConfig.CODEC,
            SignHangingContentConfig.DEFAULT,
            null
    );

    /** 鸡蛋盒可放物品的配置。 */
    public static final ConfigType<EggCartonContentConfig> EGG_CARTON_CONTENT = ConfigType.of(
            "EggCartonContent",
            EggCartonContentConfig.CODEC,
            EggCartonContentConfig.DEFAULT,
            null
    );

    /** 单钩可挂物品的配置。 */
    public static final ConfigType<HookContentConfig> HOOK_CONTENT = ConfigType.of(
            "HookContent",
            HookContentConfig.CODEC,
            HookContentConfig.DEFAULT,
            null
    );

    /** 横杆钩可挂物品的配置。 */
    public static final ConfigType<HangingHookContentConfig> HANGING_HOOK_CONTENT = ConfigType.of(
            "HangingHookContent",
            HangingHookContentConfig.CODEC,
            HangingHookContentConfig.DEFAULT,
            null
    );

    /** 野餐篮可放物品及其数量上限的配置。 */
    public static final ConfigType<PicnicBasketContentConfig> PICNIC_BASKET_CONTENT = ConfigType.of(
            "PicnicBasketContent",
            PicnicBasketContentConfig.CODEC,
            PicnicBasketContentConfig.DEFAULT,
            null
    );

    /** 木架子可放物品的配置。 */
    public static final ConfigType<ShelfContentConfig> SHELF_CONTENT = ConfigType.of(
            "ShelfContent",
            ShelfContentConfig.CODEC,
            ShelfContentConfig.DEFAULT,
            null
    );

    private ModConfigs() {}

    /**
     * 注册全部容器内容配置。须在 {@code TwModManager.IMPL.register(modId, ...)} 之后调用。
     */
    public static void registerAll() {
        TwConfig config = TwConfig.forMod(DFoodExpand.MOD_ID);

        config.registerConfig(SIGN_HANGING);
        config.registerConfig(EGG_CARTON_CONTENT);
        config.registerConfig(HOOK_CONTENT);
        config.registerConfig(HANGING_HOOK_CONTENT);
        config.registerConfig(PICNIC_BASKET_CONTENT);
        config.registerConfig(SHELF_CONTENT);
    }

    /**
     * 读取告示牌内容配置。
     *
     * @return 当前生效的告示牌内容配置
     */
    public static SignHangingContentConfig signHanging() {
        return TwConfig.get(DFoodExpand.MOD_ID, SIGN_HANGING);
    }

    /**
     * 读取鸡蛋盒内容配置。
     *
     * @return 当前生效的鸡蛋盒内容配置
     */
    public static EggCartonContentConfig eggCartonContent() {
        return TwConfig.get(DFoodExpand.MOD_ID, EGG_CARTON_CONTENT);
    }

    /**
     * 读取单钩内容配置。
     *
     * @return 当前生效的单钩内容配置
     */
    public static HookContentConfig hookContent() {
        return TwConfig.get(DFoodExpand.MOD_ID, HOOK_CONTENT);
    }

    /**
     * 读取横杆钩内容配置。
     *
     * @return 当前生效的横杆钩内容配置
     */
    public static HangingHookContentConfig hangingHookContent() {
        return TwConfig.get(DFoodExpand.MOD_ID, HANGING_HOOK_CONTENT);
    }

    /**
     * 读取野餐篮内容配置。
     *
     * @return 当前生效的野餐篮内容配置
     */
    public static PicnicBasketContentConfig picnicBasketContent() {
        return TwConfig.get(DFoodExpand.MOD_ID, PICNIC_BASKET_CONTENT);
    }

    /**
     * 读取木架子内容配置。
     *
     * @return 当前生效的木架子内容配置
     */
    public static ShelfContentConfig shelfContent() {
        return TwConfig.get(DFoodExpand.MOD_ID, SHELF_CONTENT);
    }
}
