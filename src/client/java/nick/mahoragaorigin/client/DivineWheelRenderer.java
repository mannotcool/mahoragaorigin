package nick.mahoragaorigin.client;

import nick.mahoragaorigin.net.ClientPackets;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;

/** Feature that renders the divine wheel above players. */
public class DivineWheelRenderer<T extends LivingEntity, M extends EntityModel<T>>
        extends FeatureRenderer<T, M> {

    public DivineWheelRenderer(FeatureRendererContext<T, M> ctx) {
        super(ctx);
        // ensure hooks are wired in case client init hasn't yet
        ClientPackets.DivineWheelHooks.setHooks(
                MahoragaClientData::rotateOnce,
                MahoragaClientData::triggerGlow
        );
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light, T entity,
                       float limbAngle, float limbDist, float tickDelta, float animProgress,
                       float headYaw, float headPitch) {
        if (!(entity instanceof PlayerEntity player)) return;

        matrices.push();

        float h = player.getDimensions(player.getPose()).height;
        matrices.translate(0.0, h + 0.25f, 0.0);
        float s = 0.7f * (h / 2.0f);
        matrices.scale(s, s, s);

        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MahoragaClientData.currentRotation));

        RenderHelper.drawEightSpokeWheel(
                matrices,
                vcp.getBuffer(RenderHelper.getWheelLayer()),
                0.9f, 0.08f,
                0xFFD700FF // golden yellow with alpha
        );

        if (MahoragaClientData.glowTicks > 0) {
            RenderHelper.drawWheelGlow(matrices, vcp, 1.0f);
        }

        matrices.pop();
    }
}
