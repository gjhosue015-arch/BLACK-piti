package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.race.MarkData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Dibuja el simbolo del elfo rojo sobre los enemigos marcados. */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class MarkRenderEvents {
    private static final ResourceLocation ICON = new ResourceLocation(BlackCloverMod.MODID, "textures/entity/elf_mark.png");

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        Integer count = MarkData.CLIENT.get(entity.getId());
        if (count == null || count <= 0 || !entity.isAlive()) return;

        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        float time = entity.tickCount + event.getPartialTick();

        pose.pushPose();
        pose.translate(0.0D, entity.getBbHeight() + 0.8D + Math.sin(time * 0.15D) * 0.05D, 0.0D);
        pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.7F, 0.7F, 0.7F);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(ICON));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float h = 0.5F;
        vertex(vc, m, n, -h, -h, 1.0F, 1.0F);
        vertex(vc, m, n, -h, h, 1.0F, 0.0F);
        vertex(vc, m, n, h, h, 0.0F, 0.0F);
        vertex(vc, m, n, h, -h, 0.0F, 1.0F);

        if (count > 1) {
            Font font = Minecraft.getInstance().font;
            pose.pushPose();
            pose.translate(-0.55D, 0.15D, 0.0D);
            pose.scale(-0.04F, -0.04F, 0.04F);
            font.drawInBatch("x" + count, 0.0F, 0.0F, 0xFFFF5555, true, pose.last().pose(), buffer,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }

        pose.popPose();
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float u, float v) {
        vc.vertex(m, x, y, 0.0F).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(n, 0.0F, 0.0F, 1.0F).endVertex();
    }
}
