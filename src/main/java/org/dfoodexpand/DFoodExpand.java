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
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.render.blockentity.EggCartonBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.HangingHookBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.HookBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.PicnicBasketBlockEntityRenderer;
import org.dfoodexpand.client.render.blockentity.ShelfBlockEntityRenderer;
import org.dfoodexpand.client.render.entity.ChairEntityRenderer;
import org.dfoodexpand.client.render.model.ModModelLoader;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.registry.ModBlockEntityTypes;
import org.dfoodexpand.registry.ModEntities;
import org.dfoodexpand.registry.RegistryInit;
import org.dfoodexpand.sign.SignHangingHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.twcore.api.TwModManager;
import org.twcore.api.event.TwCoreClientRegisterEvent;
import org.twcore.api.event.TwCoreRegisterEvent;

@Mod(DFoodExpand.MOD_ID)
public class DFoodExpand {
    public static final String MOD_ID = "dfood_expand";
    private static final Logger LOGGER = LoggerFactory.getLogger("TW`s Decoration Extension");

    public DFoodExpand() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        RegistryInit.init(modEventBus);
        // TW Core publishes these events on the Forge mod event bus.
        modEventBus.register(this);
        MinecraftForge.EVENT_BUS.register(this);
        // SignHangingHandler is an automatic Forge event-bus subscriber; this also
        // registers its SimpleChannel packet exactly once (the method is idempotent).
        SignHangingHandler.register();
    }

    @SubscribeEvent
    public void onTwCoreRegister(TwCoreRegisterEvent event) {
        TwModManager.IMPL.register(MOD_ID, 1);
        // Keep the complete Stage 3A common config set; do not narrow this to phase one.
        ModConfigs.registerAll();
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        LOGGER.info("TW`s Decoration Extension is initializing!");
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onTwCoreClientRegister(TwCoreClientRegisterEvent event) {
            ClientConfigs.register();
        }

        @SubscribeEvent
        public static void customModelLoading(ModelEvent.RegisterAdditional event) {
            // Stage 3A's config-driven picnic-basket model registration remains authoritative.
            ModModelLoader.initModels(event);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntityTypes.EGG_CARTON.get(), EggCartonBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntityTypes.HANGING_HOOK.get(), HangingHookBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntityTypes.PICNIC_BASKET.get(), PicnicBasketBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntityTypes.HOOK.get(), HookBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntityTypes.SHELF.get(), ShelfBlockEntityRenderer::new);
            event.registerEntityRenderer(ModEntities.CHAIR.get(), ChairEntityRenderer::new);
        }
    }

    public static ResourceLocation createResourceLocation(String nameSpace, String path) {
        return new ResourceLocation(nameSpace, path);
    }
}
