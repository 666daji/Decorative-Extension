package org.dfoodexpand.config;

import net.minecraft.util.Identifier;
import org.twcore.api.config.ConfigInfluencer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 容器内容配置共用的物品清单处理。
 * <p>
 * 各容器"能放什么"的清单都由内置物品与其他模组提交的物品合并而成，合并规则一致：
 * 去重、保持先后顺序、内置物品在前。
 * </p>
 */
final class ContentItems {
    private ContentItems() {}

    /**
     * 合并内置清单与其他模组提交的物品标识符。
     * <p>
     * 影响器载荷须为 {@code List<Identifier>}；载荷类型不符时忽略该影响器，不影响其余来源。
     * </p>
     *
     * @param builtIn     内置物品清单
     * @param influencers 其他模组提交的影响器
     * @return 合并后的物品清单
     */
    static List<Identifier> merge(List<Identifier> builtIn, List<ConfigInfluencer<?>> influencers) {
        LinkedHashSet<Identifier> items = new LinkedHashSet<>(builtIn);

        for (ConfigInfluencer<?> influencer : influencers) {
            if (!(influencer.payload() instanceof List<?> payload)) {
                continue;
            }
            for (Object element : payload) {
                if (element instanceof Identifier itemId) {
                    items.add(itemId);
                }
            }
        }

        return new ArrayList<>(items);
    }
}
