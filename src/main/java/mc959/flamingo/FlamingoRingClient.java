package mc959.flamingo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class FlamingoRingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(FlamingoSwimRing.FLAMINGO_RING_ENTITY, FlamingoRingEntityRenderer::new);
    }
}
