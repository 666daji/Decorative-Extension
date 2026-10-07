package org.dfoodexpand.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.network.ClientSignHangingNetwork;
import org.dfoodexpand.client.render.entity.ChairEntityRenderer;
import org.dfoodexpand.client.render.model.ModModelLoader;
import org.dfoodexpand.client.render.model.ModRenderLayers;
import org.dfoodexpand.registry.ModEntities;
import org.twcore.api.event.TwCoreClientRegisterEvent;

public class DFoodExpandClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // 渲染姿态配置属客户端专属配置，须在 TW Core 的客户端注册阶段登记，由 Core 统一加载
        TwCoreClientRegisterEvent.TW_CORE_CLIENT_REGISTRAR.register(ClientConfigs::registerAll);

        ModelLoadingPlugin.register(new ModModelLoader());
        ModRenderLayers.registryRenderLayer();
        EntityRendererRegistry.register(ModEntities.CHAIR, ChairEntityRenderer::new);
        ClientSignHangingNetwork.register();
    }
}
