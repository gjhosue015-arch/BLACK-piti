package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Dibuja la armadura del elfo oscuro: piel de alta resolucion (calaveras, telarana, gema) con brillo rojo
 * en las lineas, mas las piezas 3D (hombreras, puas, hebilla, botas). La armadura de vanilla queda invisible.
 */
public class DarkElfArmorLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEX1 = tex("dark_elf_armor_1");
    private static final ResourceLocation GLOW1 = tex("dark_elf_armor_1_glow");
    private static final ResourceLocation TEX2 = tex("dark_elf_armor_2");
    private static final ResourceLocation GLOW2 = tex("dark_elf_armor_2_glow");
    private static final ResourceLocation EXTRA = tex("dark_elf_armor_extra");

    // alta resolucion
    private final ModelPart body1, rightArm, leftArm, rightLeg1, leftLeg1, body2, rightLeg2, leftLeg2;
    // piezas 3D
    private final ModelPart rPauldron, rSpikeUp, rSpikeOut, rArmSpikes, lPauldron, lSpikeUp, lSpikeOut, lArmSpikes;
    private final ModelPart collar, dorsal, buckle, buckleGem;
    private final ModelPart fauld, hipRight, hipLeft;
    private final ModelPart rBoot, rFin, lBoot, lFin;

    public DarkElfArmorLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                             EntityModelSet models) {
        super(parent);
        ModelPart hi = models.bakeLayer(DarkElfArmorModel.HIRES_LAYER);
        body1 = hi.getChild("body1");
        rightArm = hi.getChild("right_arm");
        leftArm = hi.getChild("left_arm");
        rightLeg1 = hi.getChild("right_leg1");
        leftLeg1 = hi.getChild("left_leg1");
        body2 = hi.getChild("body2");
        rightLeg2 = hi.getChild("right_leg2");
        leftLeg2 = hi.getChild("left_leg2");

        ModelPart root = models.bakeLayer(DarkElfArmorModel.LAYER);
        rPauldron = root.getChild("right_pauldron");
        rSpikeUp = root.getChild("right_spike_up");
        rSpikeOut = root.getChild("right_spike_out");
        rArmSpikes = root.getChild("right_arm_spikes");
        lPauldron = root.getChild("left_pauldron");
        lSpikeUp = root.getChild("left_spike_up");
        lSpikeOut = root.getChild("left_spike_out");
        lArmSpikes = root.getChild("left_arm_spikes");
        collar = root.getChild("collar");
        dorsal = root.getChild("dorsal");
        buckle = root.getChild("buckle");
        buckleGem = root.getChild("buckle_gem");
        fauld = root.getChild("fauld");
        hipRight = root.getChild("hip_right");
        hipLeft = root.getChild("hip_left");
        rBoot = root.getChild("right_boot");
        rFin = root.getChild("right_boot_fin");
        lBoot = root.getChild("left_boot");
        lFin = root.getChild("left_boot_fin");
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(BlackCloverMod.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;

        boolean chest = player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.DARK_ELF_CHESTPLATE.get());
        boolean legs = player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.DARK_ELF_LEGGINGS.get());
        boolean feet = player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.DARK_ELF_BOOTS.get());
        if (!chest && !legs && !feet) return;

        PlayerModel<AbstractClientPlayer> m = getParentModel();
        VertexConsumer extra = buffer.getBuffer(RenderType.entityCutoutNoCull(EXTRA));

        if (chest) {
            hires(pose, buffer, light, TEX1, GLOW1, m.body, body1);
            hires(pose, buffer, light, TEX1, GLOW1, m.rightArm, rightArm);
            hires(pose, buffer, light, TEX1, GLOW1, m.leftArm, leftArm);
            parts(pose, m.rightArm, extra, light, rPauldron, rSpikeUp, rSpikeOut, rArmSpikes);
            parts(pose, m.leftArm, extra, light, lPauldron, lSpikeUp, lSpikeOut, lArmSpikes);
            parts(pose, m.body, extra, light, collar, dorsal, buckle, buckleGem);
        }
        if (legs) {
            hires(pose, buffer, light, TEX2, GLOW2, m.body, body2);
            hires(pose, buffer, light, TEX2, GLOW2, m.rightLeg, rightLeg2);
            hires(pose, buffer, light, TEX2, GLOW2, m.leftLeg, leftLeg2);
            parts(pose, m.body, extra, light, fauld, hipRight, hipLeft);
        }
        if (feet) {
            hires(pose, buffer, light, TEX1, GLOW1, m.rightLeg, rightLeg1);
            hires(pose, buffer, light, TEX1, GLOW1, m.leftLeg, leftLeg1);
            parts(pose, m.rightLeg, extra, light, rBoot, rFin);
            parts(pose, m.leftLeg, extra, light, lBoot, lFin);
        }
    }

    /** Pieza de alta resolucion: va escalada a 1/4 y brilla en las lineas rojas. */
    private static void hires(PoseStack pose, MultiBufferSource buffer, int light, ResourceLocation tex,
                              ResourceLocation glow, ModelPart anchor, ModelPart part) {
        pose.pushPose();
        anchor.translateAndRotate(pose);
        float s = 1.0F / DarkElfArmorModel.K;
        pose.scale(s, s, s);
        part.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY);
        part.render(pose, buffer.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Se pega a una parte del cuerpo: sigue su posicion y su giro (brazos, agacharse, etc). */
    private static void parts(PoseStack pose, ModelPart anchor, VertexConsumer vc, int light, ModelPart... parts) {
        pose.pushPose();
        anchor.translateAndRotate(pose);
        for (ModelPart part : parts) {
            part.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
    }
}
