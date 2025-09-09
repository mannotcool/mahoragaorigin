package nick.mahoragaorigin.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.OverlayTexture;


/** Immediate-mode helpers for the 3D wheel (1.20.1 mappings). */
public class RenderHelper {
    private static final RenderLayer WHEEL_LAYER =
            RenderLayer.getEntityTranslucent(new Identifier("textures/misc/white.png"));

    public static RenderLayer getWheelLayer() { return WHEEL_LAYER; }

    public static void drawEightSpokeWheel(MatrixStack ms, VertexConsumer vc,
                                           float radius, float spokeHalfWidth, int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8)  & 0xFF;
        int b = (argb)        & 0xFF;

        // rim
        final int seg = 32;
        float inner = radius * 0.85f;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.toRadians(i * (360.0 / seg));
            double a1 = Math.toRadians((i + 1) * (360.0 / seg));
            float x0o = (float) (Math.cos(a0) * radius), z0o = (float) (Math.sin(a0) * radius);
            float x1o = (float) (Math.cos(a1) * radius), z1o = (float) (Math.sin(a1) * radius);
            float x0i = (float) (Math.cos(a0) * inner),  z0i = (float) (Math.sin(a0) * inner);
            float x1i = (float) (Math.cos(a1) * inner),  z1i = (float) (Math.sin(a1) * inner);
            quad(ms, vc, x0i, z0i, x1i, z1i, x1o, z1o, x0o, z0o, r, g, b, a);
        }

        // 8 spokes
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(i * 45.0);
            float cx = (float) Math.cos(ang);
            float cz = (float) Math.sin(ang);
            float start = 0.15f;
            float end   = inner;
            float px = -cz * spokeHalfWidth;
            float pz =  cx * spokeHalfWidth;

            float x0 = cx * start + px, z0 = cz * start + pz;
            float x1 = cx * start - px, z1 = cz * start - pz;
            float x2 = cx * end   - px, z2 = cz * end   - pz;
            float x3 = cx * end   + px, z3 = cz * end   + pz;
            quad(ms, vc, x0, z0, x1, z1, x2, z2, x3, z3, r, g, b, a);
        }
    }

    public static void drawWheelGlow(MatrixStack ms, VertexConsumerProvider vcp, float alpha) {
        VertexConsumer vc = vcp.getBuffer(
                RenderLayer.getEnergySwirl(new Identifier("textures/misc/white.png"), 0.0f, 0.0f)
        );
        int a = (int) (alpha * 180.0f);
        quad(ms, vc, -1.0f, -1.0f, 1.0f, -1.0f, 1.0f, 1.0f, -1.0f, 1.0f,
                255, 215, 0, a);
    }

    private static void quad(MatrixStack ms, VertexConsumer vc,
                             float x0, float z0, float x1, float z1, float x2, float z2, float x3, float z3,
                             int r, int g, int b, int a) {
        var pose = ms.peek().getPositionMatrix();
        final int light = 0x00F000F0; // full-bright-ish
        final int overlay = OverlayTexture.DEFAULT_UV;

        vc.vertex(pose, x0, 0.0f, z0).color(r, g, b, a).texture(0.0f, 0.0f)
                .overlay(overlay).light(light).normal(0.0f, 1.0f, 0.0f).next();

        vc.vertex(pose, x1, 0.0f, z1).color(r, g, b, a).texture(1.0f, 0.0f)
                .overlay(overlay).light(light).normal(0.0f, 1.0f, 0.0f).next();

        vc.vertex(pose, x2, 0.0f, z2).color(r, g, b, a).texture(1.0f, 1.0f)
                .overlay(overlay).light(light).normal(0.0f, 1.0f, 0.0f).next();

        vc.vertex(pose, x3, 0.0f, z3).color(r, g, b, a).texture(0.0f, 1.0f)
                .overlay(overlay).light(light).normal(0.0f, 1.0f, 0.0f).next();
    }

}
