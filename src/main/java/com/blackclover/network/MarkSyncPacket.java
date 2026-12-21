package com.blackclover.network;

import com.blackclover.race.MarkData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: cuantas marcas tiene una entidad (0 = ninguna). */
public class MarkSyncPacket {
    public final int entityId;
    public final int count;

    public MarkSyncPacket(int entityId, int count) {
        this.entityId = entityId;
        this.count = count;
    }

    public static void encode(MarkSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.count);
    }

    public static MarkSyncPacket decode(FriendlyByteBuf buf) {
        return new MarkSyncPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(MarkSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (msg.count <= 0) {
                MarkData.CLIENT.remove(msg.entityId);
            } else {
                MarkData.CLIENT.put(msg.entityId, msg.count);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
