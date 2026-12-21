package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireType;
import com.blackclover.block.AltarBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * Altar de Despertar: tres anillos runicos que giran en el suelo (se encienden de fuera hacia dentro durante el despertar)
 * y una piedra tallada de seis caras que flota y gira. La piedra se dibuja con triangulos planos, sin curvas.
 */
public class AltarRenderer implements BlockEntityRenderer<AltarBlockEntity> {
    private static final ResourceLocation OUTER = tex("altar_ring_outer");
    private static final ResourceLocation MID = tex("altar_ring_mid");
    private static final ResourceLocation INNER = tex("altar_ring_inner");
    private static final ResourceLocation CRYSTAL = tex("altar_crystal");
    private static final ResourceLocation CRYSTAL_GLOW = tex("altar_crystal_glow");
    private static final float[] IDLE_TINT = {0.62F, 0.36F, 1.0F};

    // Geometria de la piedra: bipiramide hexagonal irregular (anillo con radios y alturas alternados).
    private static final int SIDES = 6;
    private static final float[] TOP = {0.0F, 0.62F, 0.0F};
    private static final float[] BOTTOM = {0.0F, -0.42F, 0.0F};
    private static final float[][] RING = new float[SIDES][];

    static {
        for (int i = 0; i < SIDES; i++) {
            double angle = i * Math.PI * 2.0D / SIDES + 0.26D;
            float radius = (i % 2 == 0) ? 0.30F : 0.22F;
            float y = (i % 2 == 0) ? 0.04F : -0.05F;
            RING[i] = new float[]{(float) Math.cos(angle) * radius, y, (float) Math.sin(angle) * radius};
        }
    }

    public AltarRenderer(BlockEntityRendererProvider.Context context) {}

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(BlackCloverMod.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public void render(AltarBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int light, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        float time = level.getGameTime() + partialTick;
        float progress = be.progress(time);
        boolean active = progress >= 0.0F;

        float[] tint = IDLE_TINT;
        if (active) {
            GrimoireType type = GrimoireType.values()[Mth.clamp(be.getResultLeaves(), 1, 5) - 1];
            tint = new float[]{type.r, type.g, type.b};
        }
        float idle = 0.34F + 0.08F * Mth.sin(time * 0.07F);
        float flash = active ? Math.max(0.0F, 1.0F - Math.abs(progress - 0.72F) * 12.0F) * 0.45F : 0.0F;

        // ---- anillos del suelo ----
        pose.pushPose();
        pose.translate(0.5D, 0.03D, 0.5D);
        ring(pose, buffer, OUTER, 3.3F, -time * 0.35F, tint, intensity(idle, progress, 0, flash));
        ring(pose, buffer, MID, 2.4F, time * 0.6F, tint, intensity(idle, progress, 1, flash));
        ring(pose, buffer, INNER, 1.5F, -time * 0.9F, tint, intensity(idle, progress, 2, flash));
        pose.popPose();

        // ---- piedra central ----
        float charge = active ? VfxUtil.smooth(progress * 3.0F) * (1.0F - VfxUtil.smooth((progress - 1.0F) / 0.12F)) : 0.0F;
        pose.pushPose();
        pose.translate(0.5D, 1.12D + Mth.sin(time * 0.06F) * 0.05D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(time * (2.0F + 12.0F * charge)));
        float scale = 1.0F + 0.10F * charge * Mth.sin(time * 0.6F);
        pose.scale(scale, scale, scale);
        emitCrystal(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(CRYSTAL)), 255, 255, 255);
        float glow = Mth.clamp(0.45F + 0.55F * charge + flash, 0.0F, 1.0F);
        emitCrystal(pose, buffer.getBuffer(RenderType.eyes(CRYSTAL_GLOW)),
                (int) (tint[0] * glow * 255), (int) (tint[1] * glow * 255), (int) (tint[2] * glow * 255));
        pose.popPose();
    }

    /** Los anillos se encienden uno tras otro (fuera -> dentro) y se apagan al final. */
    private static float intensity(float idle, float progress, int ring, float flash) {
        if (progress < 0.0F) return idle;
        float lit = VfxUtil.smooth(progress * 4.5F - ring * 0.9F);
        float fade = 1.0F - VfxUtil.smooth((progress - 1.0F) / 0.12F);
        float value = idle + (1.0F - idle) * lit * fade + flash;
        return Mth.clamp(value, 0.0F, 1.0F);
    }

    private static void ring(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture, float half,
                             float rotation, float[] tint, float intensity) {
        if (intensity <= 0.02F) return;
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(rotation));
        VfxUtil.flatQuad(pose, buffer.getBuffer(RenderType.eyes(texture)), half,
                tint[0] * intensity, tint[1] * intensity, tint[2] * intensity);
        pose.popPose();
    }

    private static void emitCrystal(PoseStack pose, VertexConsumer vc, int r, int g, int b) {
        for (int i = 0; i < SIDES; i++) {
            float[] a = RING[i];
            float[] c = RING[(i + 1) % SIDES];
            triangle(pose, vc, TOP, a, c, r, g, b);
            triangle(pose, vc, BOTTOM, c, a, r, g, b);
        }
    }

    /** Un triangulo plano (se envia como cuadrilatero degenerado) con la normal de la cara. */
    private static void triangle(PoseStack pose, VertexConsumer vc, float[] p0, float[] p1, float[] p2,
                                 int r, int g, int b) {
        float ux = p1[0] - p0[0], uy = p1[1] - p0[1], uz = p1[2] - p0[2];
        float vx = p2[0] - p0[0], vy = p2[1] - p0[1], vz = p2[2] - p0[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float cx = (p0[0] + p1[0] + p2[0]) / 3.0F;
        float cy = (p0[1] + p1[1] + p2[1]) / 3.0F;
        float cz = (p0[2] + p1[2] + p2[2]) / 3.0F;
        if (nx * cx + ny * cy + nz * cz < 0.0F) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-5F) {
            nx /= len;
            ny /= len;
            nz /= len;
        }
        vertex(pose, vc, p0, 0.5F, 0.0F, nx, ny, nz, r, g, b);
        vertex(pose, vc, p1, 0.0F, 1.0F, nx, ny, nz, r, g, b);
        vertex(pose, vc, p2, 1.0F, 1.0F, nx, ny, nz, r, g, b);
        vertex(pose, vc, p2, 1.0F, 1.0F, nx, ny, nz, r, g, b);
    }

    private static void vertex(PoseStack pose, VertexConsumer vc, float[] p, float u, float v,
                               float nx, float ny, float nz, int r, int g, int b) {
        vc.vertex(pose.last().pose(), p[0], p[1], p[2]).color(r, g, b, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.last().normal(), nx, ny, nz).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(AltarBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
