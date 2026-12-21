package com.blackclover.network;

import com.blackclover.client.AwakeningClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: la secuencia termino (se entrego el grimorio o se cancelo). */
public class AwakeningEndPacket {

    public static void encode(AwakeningEndPacket msg, FriendlyByteBuf buf) {
    }

    public static AwakeningEndPacket decode(FriendlyByteBuf buf) {
        return new AwakeningEndPacket();
    }

    public static void handle(AwakeningEndPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> AwakeningClient::end));
        ctx.get().setPacketHandled(true);
    }
}
