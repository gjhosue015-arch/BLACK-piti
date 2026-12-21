package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.race.Race;
import com.blackclover.race.RaceData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Ojos rojos que brillan (misma tecnica que los ojos de la arana). */
public class DarkElfEyesLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation EYES =
            new ResourceLocation(BlackCloverMod.MODID, "textures/entity/dark_elf_eyes.png");

    public DarkElfEyesLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible() || RaceData.get(player) != Race.DARK_ELF) return;

        getParentModel().head.render(pose, buffer.getBuffer(RenderType.eyes(EYES)),
                15728640, OverlayTexture.NO_OVERLAY);
    }
}
