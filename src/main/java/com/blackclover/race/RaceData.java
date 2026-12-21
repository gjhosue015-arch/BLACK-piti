package com.blackclover.race;

import com.blackclover.network.ModNetwork;
import com.blackclover.network.SyncRacePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RaceData {
    public static final String KEY = "blackclover_race";

    /** Cache del cliente: raza de cada jugador visible (se llena con SyncRacePacket). */
    public static final Map<UUID, Race> CLIENT = new ConcurrentHashMap<>();

    private RaceData() {}

    /** Devuelve la raza del jugador, o null si todavia no la ha elegido. */
    @Nullable
    public static Race get(Player player) {
        if (player.level().isClientSide) {
            return CLIENT.get(player.getUUID());
        }
        return Race.fromId(player.getPersistentData().getString(KEY));
    }

    public static void set(ServerPlayer player, Race race) {
        player.getPersistentData().putString(KEY, race.id);
        race.applyBenefits(player);
        sync(player);
    }

    /** Envia la raza del jugador a si mismo y a quienes lo ven. */
    public static void sync(ServerPlayer player) {
        Race race = get(player);
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new SyncRacePacket(player.getUUID(), race == null ? "" : race.id));
    }
}
