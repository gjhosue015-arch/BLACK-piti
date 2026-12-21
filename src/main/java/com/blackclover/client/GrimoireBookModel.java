package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Libro que se abre y pasa paginas (igual que el libro de la mesa de encantamientos),
 * pero con una textura 3 veces mas grande para poder dibujar portadas detalladas.
 * Todo el modelo esta multiplicado por S: al dibujarlo se escala por 1/S.
 */
public class GrimoireBookModel {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(BlackCloverMod.MODID, "grimoire_book"), "main");
    public static final int S = 3;

    private final ModelPart root;
    private final ModelPart leftLid, rightLid, leftPages, rightPages, flipPage1, flipPage2;

    public GrimoireBookModel(ModelPart root) {
        this.root = root;
        this.leftLid = root.getChild("left_lid");
        this.rightLid = root.getChild("right_lid");
        this.leftPages = root.getChild("left_pages");
        this.rightPages = root.getChild("right_pages");
        this.flipPage1 = root.getChild("flip_page1");
        this.flipPage2 = root.getChild("flip_page2");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        float s = S;

        // Tapas (6x10 del libro original, por S). Grosor de 1 pixel de textura hacia afuera.
        p.addOrReplaceChild("left_lid", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6F * s, -5F * s, 0F, 6F * s, 10F * s, 1F), PartPose.offset(0F, 0F, -1F * s));
        p.addOrReplaceChild("right_lid", CubeListBuilder.create().texOffs(40, 0)
                .addBox(0F, -5F * s, 0F, 6F * s, 10F * s, 1F), PartPose.offset(0F, 0F, 1F * s));
        // Lomo
        p.addOrReplaceChild("seam", CubeListBuilder.create().texOffs(80, 0)
                .addBox(-1F * s, -5F * s, 0F, 2F * s, 10F * s, 0.01F), PartPose.rotation(0F, (float) (Math.PI / 2), 0F));
        // Bloques de paginas
        p.addOrReplaceChild("left_pages", CubeListBuilder.create().texOffs(0, 34)
                .addBox(0F, -4F * s, -0.99F * s, 5F * s, 8F * s, 1F * s), PartPose.ZERO);
        p.addOrReplaceChild("right_pages", CubeListBuilder.create().texOffs(40, 34)
                .addBox(0F, -4F * s, -0.01F * s, 5F * s, 8F * s, 1F * s), PartPose.ZERO);
        // Dos paginas que se voltean
        CubeListBuilder flip = CubeListBuilder.create().texOffs(80, 34)
                .addBox(0F, -4F * s, 0F, 5F * s, 8F * s, 0.01F);
        p.addOrReplaceChild("flip_page1", flip, PartPose.ZERO);
        p.addOrReplaceChild("flip_page2", flip, PartPose.ZERO);

        return LayerDefinition.create(mesh, 192, 96);
    }

    /** Misma animacion del libro de vanilla: open 0..1, flip0/flip1 = progreso de las paginas que pasan. */
    public void animate(float time, float flip0, float flip1, float open) {
        float f = (Mth.sin(time * 0.02F) * 0.1F + 1.25F) * open;
        leftLid.yRot = (float) Math.PI + f;
        rightLid.yRot = -f;
        leftPages.yRot = f;
        rightPages.yRot = -f;
        flipPage1.yRot = f - f * 2.0F * flip0;
        flipPage2.yRot = f - f * 2.0F * flip1;
        float x = Mth.sin(f) * S;
        leftPages.x = x;
        rightPages.x = x;
        flipPage1.x = x;
        flipPage2.x = x;
    }

    public void render(PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        root.render(pose, consumer, light, overlay);
    }
}
