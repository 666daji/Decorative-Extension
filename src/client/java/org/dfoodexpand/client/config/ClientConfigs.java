package org.dfoodexpand.client.config;

import com.mojang.serialization.Codec;
import org.dfoodexpand.DFoodExpand;
import org.twcore.api.config.ConfigInfluencer;
import org.twcore.api.config.ConfigType;
import org.twcore.api.config.TwConfig;

import java.util.List;
import java.util.function.Function;

public final class ClientConfigs {
    /** 告示牌悬挂物摆放姿态的配置。 */
    public static final ConfigType<SignHangingRenderConfig> SIGN_HANGING_RENDER = clientConfig(
            "SignHangingRender",
            SignHangingRenderConfig.CODEC,
            SignHangingRenderConfig.DEFAULT
    );

    /** 单钩悬挂物摆放姿态的配置。 */
    public static final ConfigType<HookRenderConfig> HOOK_RENDER = clientConfig(
            "HookRender",
            HookRenderConfig.CODEC,
            HookRenderConfig.DEFAULT
    );

    /** 横杆钩悬挂物摆放姿态的配置。 */
    public static final ConfigType<HangingHookRenderConfig> HANGING_HOOK_RENDER = clientConfig(
            "HangingHookRender",
            HangingHookRenderConfig.CODEC,
            HangingHookRenderConfig.DEFAULT
    );

    /** 鸡蛋盒内物品摆放参数的配置。 */
    public static final ConfigType<EggCartonRenderConfig> EGG_CARTON_RENDER = clientConfig(
            "EggCartonRender",
            EggCartonRenderConfig.CODEC,
            EggCartonRenderConfig.DEFAULT
    );

    private ClientConfigs() {}

    /**
     * 注册全部渲染配置。须在 TW Core 的客户端注册阶段调用。
     */
    public static void registerAll() {
        TwConfig config = TwConfig.forMod(DFoodExpand.MOD_ID);

        config.registerClientConfig(SIGN_HANGING_RENDER);
        config.registerClientConfig(HOOK_RENDER);
        config.registerClientConfig(HANGING_HOOK_RENDER);
        config.registerClientConfig(EGG_CARTON_RENDER);
    }

    /**
     * 读取告示牌悬挂物姿态配置。
     *
     * @return 当前生效的告示牌悬挂物姿态配置
     */
    public static SignHangingRenderConfig signHangingRender() {
        return TwConfig.get(DFoodExpand.MOD_ID, SIGN_HANGING_RENDER);
    }

    /**
     * 读取单钩悬挂物姿态配置。
     *
     * @return 当前生效的单钩悬挂物姿态配置
     */
    public static HookRenderConfig hookRender() {
        return TwConfig.get(DFoodExpand.MOD_ID, HOOK_RENDER);
    }

    /**
     * 读取横杆钩悬挂物姿态配置。
     *
     * @return 当前生效的横杆钩悬挂物姿态配置
     */
    public static HangingHookRenderConfig hangingHookRender() {
        return TwConfig.get(DFoodExpand.MOD_ID, HANGING_HOOK_RENDER);
    }

    /**
     * 读取鸡蛋盒摆放参数配置。
     *
     * @return 当前生效的鸡蛋盒摆放参数配置
     */
    public static EggCartonRenderConfig eggCartonRender() {
        return TwConfig.get(DFoodExpand.MOD_ID, EGG_CARTON_RENDER);
    }

    private static <T> ConfigType<T> clientConfig(String name,
                                                  Codec<T> codec,
                                                  Function<List<ConfigInfluencer<?>>, T> defaultFactory) {
        return ConfigType.of(name, codec, defaultFactory, null, ConfigInfluencer.ConfigSide.CLIENT);
    }
}
