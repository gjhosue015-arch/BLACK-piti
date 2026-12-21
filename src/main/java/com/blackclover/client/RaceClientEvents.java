package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.race.MarkData;
import com.blackclover.race.Race;
import com.blackclover.race.RaceData;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class RaceClientEvents {
    private static boolean heartsTinted = false;

    /** Corazones rojo oscuro para el elfo oscuro: se tiñe la barra de vida al dibujarla. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.isCanceled() || event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;
        Player player = Minecraft.getInstance().player;
        if (player != null && RaceData.get(player) == Race.DARK_ELF) {
            RenderSystem.setShaderColor(0.62F, 0.5F, 0.5F, 1.0F);
            heartsTinted = true;
        }
    }

    @SubscribeEvent
    public static void afterOverlay(RenderGuiOverlayEvent.Post event) {
        if (heartsTinted && event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            heartsTinted = false;
        }
    }

    /** Seguro por si el overlay se cancelo y el color quedo puesto. */
    @SubscribeEvent
    public static void afterGui(RenderGuiEvent.Post event) {
        if (heartsTinted) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            heartsTinted = false;
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        RaceData.CLIENT.clear();
        MarkData.CLIENT.clear();
        GrimoireState.clear();
    }
}
