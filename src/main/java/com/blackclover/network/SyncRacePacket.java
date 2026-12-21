package com.blackclover.network;

import com.blackclover.race.Race;
import com.blackclover.race.RaceData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Servidor -> cliente: la raza de un jugador (vacio = sin raza). */
public class SyncRacePacket {
    public final UUID player;
    public final String raceId;

    public SyncRacePacket(UUID player, String raceId) {
        this.player = player;
        this.raceId = raceId;
    }

    public static void encode(SyncRacePacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.player);
        buf.writeUtf(msg.raceId);
    }

    public static SyncRacePacket decode(FriendlyByteBuf buf) {
        return new SyncRacePacket(buf.readUUID(), buf.readUtf());
    }

    public static void handle(SyncRacePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Race race = Race.fromId(msg.raceId);
            if (race == null) {
                RaceData.CLIENT.remove(msg.player);
            } else {
                RaceData.CLIENT.put(msg.player, race);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
