package dev.nyxane.framedperfect.client;

import dev.nyxane.framedperfect.client.render.FreeFrameRenderer;
import dev.nyxane.framedperfect.common.registrar.EntityTypeRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientSubscriber {
  
  @SubscribeEvent
  public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(
      EntityTypeRegistry.FREE_FRAME_ENTITY.get(),
      FreeFrameRenderer::new
    );
  }
}
