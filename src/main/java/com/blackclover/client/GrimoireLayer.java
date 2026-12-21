package com.blackclover.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Tercera persona:
 *  - grimorio en la mano principal -> libro ABIERTO flotando al frente, con halo y circulo magico
 *  - grimorio solo en el inventario -> libro cerrado flotando a tu izquierda
 */
public class GrimoireLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public GrimoireLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible() || player.isSpectator()) return;

        GrimoireState state = GrimoireState.get(player.getUUID());
        if (state.type != null && state.openAt(partialTick) > 0.001F) {
            pose.pushPose();
            // Deshace el volteo del modelo: +x = derecha, +y = arriba, -z = adelante
            pose.mulPose(Axis.ZP.rotationDegrees(180.0F));

            // Libro abierto delante del pecho
            pose.pushPose();
            pose.translate(0.0D, GrimoireFloat.FRONT_HEIGHT + GrimoireFloat.bob(ageInTicks), -GrimoireFloat.FRONT_DIST);
            GrimoireBookRenderer.renderOpenBook(state.type, state, partialTick, ageInTicks, pose, buffer, light, 0.8F);
            pose.popPose();

            // Circulo magico mas adelante, a la altura de la cara (ahi iran los poderes)
            pose.pushPose();
            pose.translate(0.0D, -0.05D, -1.35D);
            GrimoireBookRenderer.renderCircle(state.type, state, partialTick, ageInTicks, pose, buffer, 0.65F);
            pose.popPose();

            pose.popPose();
            return;
        }

        ItemStack stack = GrimoireFloat.find(player);
        if (stack.isEmpty()) return;

        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        pose.translate(-GrimoireFloat.SIDE, GrimoireFloat.HEIGHT + GrimoireFloat.bob(ageInTicks), 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(ageInTicks * 0.05F) * 15.0F));
        pose.scale(1.2F, 1.2F, 1.2F);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                pose, buffer, player.level(), player.getId());

        pose.popPose();
    }
}
