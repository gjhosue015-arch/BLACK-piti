package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Primera persona: en vez de la mano, se ve el grimorio abierto flotando delante de ti. */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GrimoireFirstPerson {
    // Ajusta estos valores para mover el libro en pantalla
    private static final double X = -0.30D;   // izquierda (-) / derecha (+)
    private static final double Y = -0.28D;   // abajo (-) / arriba (+)
    private static final double Z = -0.80D;   // distancia a la camara
    private static final float TILT = -18.0F; // inclinacion
    private static final float SCALE = 0.6F;  // tamano
    // Circulo magico
    private static final double CIRCLE_X = 0.0D;
    private static final double CIRCLE_Y = 0.05D;
    private static final double CIRCLE_Z = -1.30D;
    private static final float CIRCLE_RADIUS = 0.55F;

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getItemStack().getItem() instanceof GrimoireItem item)) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        event.setCanceled(true);

        GrimoireState state = GrimoireState.get(player.getUUID());
        state.type = item.getType();

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(X, Y - event.getEquipProgress() * 0.6D, Z);
        pose.mulPose(Axis.XP.rotationDegrees(TILT));
        GrimoireBookRenderer.renderOpenBook(item.getType(), state, event.getPartialTick(),
                player.tickCount + event.getPartialTick(), pose, event.getMultiBufferSource(),
                event.getPackedLight(), SCALE);
        pose.popPose();

        // Circulo magico en el centro de la vista (aqui iran los poderes)
        pose.pushPose();
        pose.translate(CIRCLE_X, CIRCLE_Y, CIRCLE_Z);
        GrimoireBookRenderer.renderCircle(item.getType(), state, event.getPartialTick(),
                player.tickCount + event.getPartialTick(), pose, event.getMultiBufferSource(), CIRCLE_RADIUS);
        pose.popPose();
    }
}
