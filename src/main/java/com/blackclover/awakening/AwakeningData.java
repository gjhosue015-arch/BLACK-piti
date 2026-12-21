package com.blackclover.awakening;

import com.blackclover.GrimoireType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

/** Datos del despertar guardados en el jugador (sobreviven a la muerte y a reiniciar el servidor). */
public final class AwakeningData {
    private static final String FREE = "blackclover_free_used";
    private static final String PITY = "blackclover_pity";
    private static final String OWNED = "blackclover_owned";
    private static final String PENDING = "blackclover_pending";
    private static final String SPINS = "blackclover_spins";
    private static final String[] KEYS = {FREE, PITY, OWNED, PENDING, SPINS};

    private AwakeningData() {}

    private static CompoundTag data(Player player) {
        return player.getPersistentData();
    }

    public static boolean freeUsed(Player player) {
        return data(player).getBoolean(FREE);
    }

    public static void setFreeUsed(Player player) {
        data(player).putBoolean(FREE, true);
    }

    public static int pity(Player player) {
        return data(player).getInt(PITY);
    }

    public static void setPity(Player player, int value) {
        data(player).putInt(PITY, value);
    }

    public static int spins(Player player) {
        return data(player).getInt(SPINS);
    }

    public static void addSpin(Player player) {
        data(player).putInt(SPINS, spins(player) + 1);
    }

    /** Mascara de bits (bit 0 = 1 hoja ... bit 4 = 5 hojas) de los grimorios ya obtenidos en el altar. */
    public static int owned(Player player) {
        return data(player).getInt(OWNED);
    }

    public static void markOwned(Player player, GrimoireType type) {
        data(player).putInt(OWNED, owned(player) | (1 << type.ordinal()));
    }

    /** Grimorio sorteado pero aun no entregado (protege contra desconexiones y caidas del servidor). */
    @Nullable
    public static GrimoireType pending(Player player) {
        String id = data(player).getString(PENDING);
        for (GrimoireType type : GrimoireType.values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }

    public static void setPending(Player player, GrimoireType type) {
        data(player).putString(PENDING, type.id);
    }

    public static void clearPending(Player player) {
        data(player).remove(PENDING);
    }

    public static void copy(Player from, Player to) {
        for (String key : KEYS) {
            if (data(from).contains(key)) {
                data(to).put(key, data(from).get(key).copy());
            }
        }
    }

    public static void reset(Player player) {
        for (String key : KEYS) {
            data(player).remove(key);
        }
    }
}
