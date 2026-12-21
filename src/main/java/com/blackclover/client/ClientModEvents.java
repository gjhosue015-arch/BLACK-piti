package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import com.blackclover.registry.ModBlockEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ALTAR.get(), AltarRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DarkElfEarsModel.LAYER, DarkElfEarsModel::createLayer);
        event.registerLayerDefinition(GrimoireBookModel.LAYER, GrimoireBookModel::createLayer);
        event.registerLayerDefinition(DarkElfArmorModel.LAYER, DarkElfArmorModel::createLayer);
        event.registerLayerDefinition(DarkElfArmorModel.HIRES_LAYER, DarkElfArmorModel::createHiResLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new DarkElfSkinLayer(renderer));
                renderer.addLayer(new DarkElfEarsLayer(renderer, event.getEntityModels()));
                renderer.addLayer(new DarkElfEyesLayer(renderer));
                renderer.addLayer(new DarkElfArmorLayer(renderer, event.getEntityModels()));
                renderer.addLayer(new GrimoireLayer(renderer));
            }
        }
    }
}
