package dev.jammersmurph.astronauticscompat.client;

import com.encdata.astronautics.registry.AstronauticsBlockEntities;
import dev.jammersmurph.astronauticscompat.Compat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Compat.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent public static void screens(RegisterMenuScreensEvent event) {
        event.register(Compat.COMPRESSOR.get(), OxygenScreen::new);
        event.register(Compat.DISTRIBUTOR.get(), OxygenScreen::new);
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AstronauticsBlockEntities.OXYGEN_COMPRESSOR.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(AstronauticsBlockEntities.OXYGEN_DISTRIBUTOR.get(), ShaftRenderer::new);
    }
}
