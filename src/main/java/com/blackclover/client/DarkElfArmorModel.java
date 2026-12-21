package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Armadura del elfo oscuro. Dos modelos:
 *  - HIRES: copia de la armadura normal pero con una textura 4 veces mas grande (para dibujar calaveras,
 *    telarana, filigrana...). Todo esta multiplicado por 4 y se dibuja escalado a 1/4.
 *  - LAYER (piezas 3D): hombreras con puas, cuello, hebilla con gema, faldon, botas con aletas.
 * En los modelos +x es la izquierda del jugador y -y es hacia arriba.
 */
public class DarkElfArmorModel {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(BlackCloverMod.MODID, "dark_elf_armor"), "main");
    public static final ModelLayerLocation HIRES_LAYER =
            new ModelLayerLocation(new ResourceLocation(BlackCloverMod.MODID, "dark_elf_armor_hires"), "main");
    public static final int K = 4;

    /** Misma forma que la armadura de vanilla (UV x4). Capa 1 = peto/botas (inflado 1.0), capa 2 = pantalones (0.5). */
    public static LayerDefinition createHiResLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        CubeDeformation outer = new CubeDeformation(1.0F * K);
        CubeDeformation inner = new CubeDeformation(0.5F * K);

        p.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(16 * K, 16 * K)
                .addBox(-4F * K, 0F, -2F * K, 8F * K, 12F * K, 4F * K, outer), PartPose.ZERO);
        p.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40 * K, 16 * K)
                .addBox(-3F * K, -2F * K, -2F * K, 4F * K, 12F * K, 4F * K, outer), PartPose.ZERO);
        p.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40 * K, 16 * K).mirror()
                .addBox(-1F * K, -2F * K, -2F * K, 4F * K, 12F * K, 4F * K, outer), PartPose.ZERO);
        p.addOrReplaceChild("right_leg1", CubeListBuilder.create().texOffs(0, 16 * K)
                .addBox(-2F * K, 0F, -2F * K, 4F * K, 12F * K, 4F * K, outer), PartPose.ZERO);
        p.addOrReplaceChild("left_leg1", CubeListBuilder.create().texOffs(0, 16 * K).mirror()
                .addBox(-2F * K, 0F, -2F * K, 4F * K, 12F * K, 4F * K, outer), PartPose.ZERO);

        p.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(16 * K, 16 * K)
                .addBox(-4F * K, 0F, -2F * K, 8F * K, 12F * K, 4F * K, inner), PartPose.ZERO);
        p.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(0, 16 * K)
                .addBox(-2F * K, 0F, -2F * K, 4F * K, 12F * K, 4F * K, inner), PartPose.ZERO);
        p.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(0, 16 * K).mirror()
                .addBox(-2F * K, 0F, -2F * K, 4F * K, 12F * K, 4F * K, inner), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64 * K, 32 * K);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();

        // ---- Hombreras con puas (pivote = hombro) ----
        p.addOrReplaceChild("right_pauldron", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.8F, -3.4F, -3.3F, 6.6F, 2.2F, 6.6F)
                .texOffs(0, 0).addBox(-4.4F, -1.4F, -2.9F, 5.8F, 2.0F, 5.8F), PartPose.ZERO);
        p.addOrReplaceChild("right_spike_up", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.6F, -5.0F, -0.6F, 1.2F, 5.0F, 1.2F),
                PartPose.offsetAndRotation(-3.4F, -3.2F, 0.0F, 0.0F, 0.0F, -0.45F));
        p.addOrReplaceChild("right_spike_out", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -3.2F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(-4.6F, -0.6F, 0.0F, 0.0F, 0.0F, -1.25F));
        p.addOrReplaceChild("right_arm_spikes", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.45F, 11.2F, -2.7F, 0.9F, 2.4F, 0.9F)
                .texOffs(0, 0).addBox(-1.45F, 11.2F, -0.45F, 0.9F, 2.8F, 0.9F)
                .texOffs(0, 0).addBox(-1.45F, 11.2F, 1.8F, 0.9F, 2.4F, 0.9F), PartPose.ZERO);

        p.addOrReplaceChild("left_pauldron", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.8F, -3.4F, -3.3F, 6.6F, 2.2F, 6.6F)
                .texOffs(0, 0).addBox(-1.4F, -1.4F, -2.9F, 5.8F, 2.0F, 5.8F), PartPose.ZERO);
        p.addOrReplaceChild("left_spike_up", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.6F, -5.0F, -0.6F, 1.2F, 5.0F, 1.2F),
                PartPose.offsetAndRotation(3.4F, -3.2F, 0.0F, 0.0F, 0.0F, 0.45F));
        p.addOrReplaceChild("left_spike_out", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -3.2F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(4.6F, -0.6F, 0.0F, 0.0F, 0.0F, 1.25F));
        p.addOrReplaceChild("left_arm_spikes", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0.55F, 11.2F, -2.7F, 0.9F, 2.4F, 0.9F)
                .texOffs(0, 0).addBox(0.55F, 11.2F, -0.45F, 0.9F, 2.8F, 0.9F)
                .texOffs(0, 0).addBox(0.55F, 11.2F, 1.8F, 0.9F, 2.4F, 0.9F), PartPose.ZERO);

        // ---- Torso (pivote = cuerpo): cuello alto, aleta dorsal, hebilla con gema ----
        p.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.8F, -1.0F, -3.0F, 9.6F, 1.8F, 6.0F), PartPose.ZERO);
        p.addOrReplaceChild("dorsal", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.6F, 0.6F, 3.0F, 1.2F, 8.0F, 1.8F), PartPose.ZERO);
        p.addOrReplaceChild("buckle", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.4F, 8.4F, -3.6F, 4.8F, 3.0F, 0.8F), PartPose.ZERO);
        p.addOrReplaceChild("buckle_gem", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.1F, 9.0F, -4.1F, 2.2F, 1.8F, 0.6F), PartPose.ZERO);

        // ---- Cadera (pivote = cuerpo): faldon y protectores laterales, por fuera del peto ----
        p.addOrReplaceChild("fauld", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.6F, 11.6F, -3.7F, 9.2F, 3.2F, 0.9F), PartPose.ZERO);
        p.addOrReplaceChild("hip_right", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.1F, 9.0F, -2.6F, 1.0F, 4.2F, 5.2F), PartPose.ZERO);
        p.addOrReplaceChild("hip_left", CubeListBuilder.create()
                .texOffs(0, 0).addBox(5.1F, 9.0F, -2.6F, 1.0F, 4.2F, 5.2F), PartPose.ZERO);

        // ---- Botas (pivote = pierna) ----
        p.addOrReplaceChild("right_boot", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 7.8F, -3.5F, 7.0F, 1.4F, 7.0F)
                .texOffs(0, 0).addBox(-3.1F, 10.4F, -4.1F, 6.2F, 1.6F, 1.0F), PartPose.ZERO);
        p.addOrReplaceChild("right_boot_fin", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.4F, -2.4F, -1.8F, 0.8F, 4.8F, 3.6F),
                PartPose.offsetAndRotation(-3.6F, 8.6F, 1.0F, 0.0F, 0.0F, -0.2F));
        p.addOrReplaceChild("left_boot", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 7.8F, -3.5F, 7.0F, 1.4F, 7.0F)
                .texOffs(0, 0).addBox(-3.1F, 10.4F, -4.1F, 6.2F, 1.6F, 1.0F), PartPose.ZERO);
        p.addOrReplaceChild("left_boot_fin", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.4F, -2.4F, -1.8F, 0.8F, 4.8F, 3.6F),
                PartPose.offsetAndRotation(3.6F, 8.6F, 1.0F, 0.0F, 0.0F, 0.2F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
