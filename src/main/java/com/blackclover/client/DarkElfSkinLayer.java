package com.blackclover.client;

import com.blackclover.race.Race;
import com.blackclover.race.RaceData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/** Oscurece la piel del elfo oscuro dibujando el modelo encima con un tinte gris oscuro. */
public class DarkElfSkinLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    // Color del tinte (R, G, B) y que tanto tapa la piel original (A). Ajustable.
    private static final float R = 0.35F, G = 0.35F, B = 0.50F, A = 0.85F;

    public DarkElfSkinLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible() || RaceData.get(player) != Race.DARK_ELF) return;

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation()));
        getParentModel().renderToBuffer(pose, vc, light,
                LivingEntityRenderer.getOverlayCoords(player, 0.0F), R, G, B, A);
    }
}
