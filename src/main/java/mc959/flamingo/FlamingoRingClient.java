package mc959.flamingo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class FlamingoRingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(FlamingoSwimRing.FLAMINGO_RING_ENTITY, FlamingoRingRenderer::new);
        BuiltinItemRendererRegistry.INSTANCE.register(FlamingoSwimRing.FLAMINGO_RING_ITEM,
                (stack, mode, matrices, consumers, light, overlay) -> {
                    matrices.push();
                    matrices.scale(0.78f, 0.78f, 0.78f);
                    matrices.translate(-0.5f, -0.28f, -0.5f);
                    FlamingoRingGeometry.render(matrices, consumers, light, overlay);
                    matrices.pop();
                });
    }
}
