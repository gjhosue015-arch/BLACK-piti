package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Orejas largas y puntiagudas. Las posiciones son relativas a la cabeza. */
public class DarkElfEarsModel {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(BlackCloverMod.MODID, "dark_elf_ears"), "main");

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // En el modelo, +x es la izquierda del jugador y -y es hacia arriba
        root.addOrReplaceChild("left_ear", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -1.5F, -0.5F, 3F, 3F, 1F)
                        .texOffs(0, 8).addBox(3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(4F, -4.5F, 1F, 0F, -0.35F, -0.55F));

        root.addOrReplaceChild("right_ear", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, -1.5F, -0.5F, 3F, 3F, 1F)
                        .texOffs(0, 8).addBox(-6F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(-4F, -4.5F, 1F, 0F, 0.35F, 0.55F));

        return LayerDefinition.create(mesh, 16, 16);
    }
}
