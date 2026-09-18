package org.dfoodexpand;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.dfoodexpand.client.render.blockentity.HangingHookBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.HookBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.PicnicBasketBlockEntityRenderer;
import org.dfoodexpand.client.render.entity.ChairEntityRenderer;
import org.dfoodexpand.client.render.model.ModModelLoader;
import org.dfoodexpand.registry.ModBlockEntityTypes;
import org.dfoodexpand.registry.ModEntities;
import org.dfoodexpand.registry.RegistryInit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DFoodExpand.MOD_ID)
public class DFoodExpand {
    public static final String MOD_ID = "dfood_expand";
    private static final Logger LOGGER = LoggerFactory.getLogger("TW`s Decoration Extension");

    public DFoodExpand() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        RegistryInit.init(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        LOGGER.info("TW`s Decoration Extension is initializing!");
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void customModelLoading(ModelEvent.RegisterAdditional event) {
            ModModelLoader.initModels(event);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            // 注册方块实体渲染器
            event.registerBlockEntityRenderer(
                    ModBlockEntityTypes.HANGING_HOOK.get(),
                    HangingHookBlockEntityRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntityTypes.PICNIC_BASKET.get(),
                    PicnicBasketBlockEntityRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntityTypes.HOOK.get(),
                    HookBlockEntityRenderer::new
            );

            // 注册实体渲染器
            event.registerEntityRenderer(
                    ModEntities.CHAIR.get(),
                    ChairEntityRenderer::new
            );
        }
    }

    public static ResourceLocation createResourceLocation(String nameSpace, String path) {
        return new ResourceLocation(nameSpace, path);
    }
}
