package mc959.flamingo;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class FlamingoRingEntityRenderer extends EntityRenderer<FlamingoRingEntity> {
    private static final Identifier TEXTURE = Identifier.of("minecraft", "textures/block/white_concrete.png");

    public FlamingoRingEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.65f;
    }

    @Override
    public void render(FlamingoRingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bob = (float) Math.sin((entity.age + tickDelta) * 0.08) * 0.018f;
        matrices.translate(-1.0, bob, -1.0);
        matrices.scale(2.0f, 2.0f, 2.0f);
        FlamingoRingGeometry.render(matrices, vertexConsumers, light, 0);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(FlamingoRingEntity entity) {
        return TEXTURE;
    }
}
