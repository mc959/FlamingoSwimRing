package mc959.flamingo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class FlamingoRingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(FlamingoSwimRing.FLAMINGO_RING_ENTITY, FlamingoRingEntityRenderer::new);
        BuiltinItemRendererRegistry.INSTANCE.register(FlamingoSwimRing.FLAMINGO_RING_ITEM,
                (stack, mode, matrices, consumers, light, overlay) -> {
                    matrices.push();
                    matrices.translate(-0.5f, -0.18f, -0.5f);
                    matrices.scale(0.95f, 0.95f, 0.95f);
                    FlamingoRingGeometry.render(matrices, consumers, light, overlay);
                    matrices.pop();
                });
    }
}
