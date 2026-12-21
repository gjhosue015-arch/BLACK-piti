package com.blackclover.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Utilidades de dibujo para efectos aditivos (RenderType.eyes): el brillo se controla con el color. */
public final class VfxUtil {
    private VfxUtil() {}

    private static int toByte(float v) {
        return Mth.clamp((int) (v * 255.0F), 0, 255);
    }

    /** Cuadrado en el plano XY, visible por las dos caras. r, g, b = color * intensidad (0..1). */
    public static void flatQuad(PoseStack pose, VertexConsumer vc, float half, float r, float g, float b) {
        PoseStack.Pose last = pose.last();
        Matrix4f m = last.pose();
        Matrix3f n = last.normal();
        int ri = toByte(r);
        int gi = toByte(g);
        int bi = toByte(b);
        vertex(vc, m, n, -half, -half, 0.0F, 1.0F, ri, gi, bi, 1.0F);
        vertex(vc, m, n, half, -half, 1.0F, 1.0F, ri, gi, bi, 1.0F);
        vertex(vc, m, n, half, half, 1.0F, 0.0F, ri, gi, bi, 1.0F);
        vertex(vc, m, n, -half, half, 0.0F, 0.0F, ri, gi, bi, 1.0F);
        vertex(vc, m, n, -half, half, 0.0F, 0.0F, ri, gi, bi, -1.0F);
        vertex(vc, m, n, half, half, 1.0F, 0.0F, ri, gi, bi, -1.0F);
        vertex(vc, m, n, half, -half, 1.0F, 1.0F, ri, gi, bi, -1.0F);
        vertex(vc, m, n, -half, -half, 0.0F, 1.0F, ri, gi, bi, -1.0F);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float u, float v,
                               int r, int g, int b, float normalZ) {
        vc.vertex(m, x, y, 0.0F).color(r, g, b, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(n, 0.0F, 0.0F, normalZ).endVertex();
    }

    public static float smooth(float v) {
        float c = Mth.clamp(v, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }
}
