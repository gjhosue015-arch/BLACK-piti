package com.blackclover.awakening;

import com.blackclover.GrimoireType;
import com.blackclover.config.BlackCloverConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;

import java.util.Arrays;

/**
 * Sorteo ponderado de los 5 grimorios. Todo se resuelve en el servidor.
 * Jerarquia por defecto: 1 y 5 hojas muy raros, 4 hojas dificil, 2 y 3 hojas comunes.
 * Incluye evitar duplicados, pity suave/duro y telemetria opcional.
 */
public final class AwakeningRoller {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Indice = hojas - 1. Los raros son 1, 4 y 5 hojas. */
    private static final boolean[] RARE = {true, false, false, true, true};

    public record Roll(GrimoireType type, double[] weights, int pityBefore, boolean hardPity) {}

    private AwakeningRoller() {}

    public static Roll roll(ServerPlayer player, RandomSource random) {
        BlackCloverConfig.Common cfg = BlackCloverConfig.COMMON;
        GrimoireType[] types = GrimoireType.values();
        int count = types.length;

        double[] base = new double[count];
        for (int i = 0; i < count; i++) {
            base[i] = Math.max(0, cfg.weight(i));
        }
        double[] w = base.clone();

        // 1) Sin duplicados accidentales (hasta que tenga los 5)
        int owned = AwakeningData.owned(player);
        int all = (1 << count) - 1;
        if (cfg.preventDuplicates.get() && (owned & all) != all) {
            for (int i = 0; i < count; i++) {
                if ((owned & (1 << i)) != 0) w[i] = 0;
            }
        }

        // 2) Pity
        int pity = AwakeningData.pity(player);
        boolean hard = false;
        if (cfg.pityEnabled.get()) {
            if (pity >= cfg.pityHard.get()) {
                double rareTotal = 0;
                for (int i = 0; i < count; i++) {
                    if (RARE[i]) rareTotal += w[i];
                }
                if (rareTotal > 0) {
                    for (int i = 0; i < count; i++) {
                        if (!RARE[i]) w[i] = 0;
                    }
                    hard = true;
                }
            } else if (pity >= cfg.pitySoft.get()) {
                double boost = 1.0D + cfg.pityBoost.get() * (pity - cfg.pitySoft.get() + 1);
                for (int i = 0; i < count; i++) {
                    if (RARE[i]) w[i] *= boost;
                }
            }
        }

        // 3) Configuracion invalida o todo excluido: usar los pesos base, y si tampoco hay, todos iguales
        double total = sum(w);
        if (total <= 0) {
            w = base.clone();
            total = sum(w);
            if (total <= 0) {
                Arrays.fill(w, 1.0D);
                total = count;
            }
        }

        // 4) Tirada
        double roll = random.nextDouble() * total;
        int chosen = count - 1;
        for (int i = 0; i < count; i++) {
            roll -= w[i];
            if (roll < 0 && w[i] > 0) {
                chosen = i;
                break;
            }
        }
        while (w[chosen] <= 0 && chosen > 0) {
            chosen--;
        }

        AwakeningData.setPity(player, RARE[chosen] ? 0 : pity + 1);
        AwakeningData.addSpin(player);
        GrimoireType result = types[chosen];

        if (cfg.telemetryStats.get()) {
            AwakeningStats.get(player.server).record(result, hard);
        }
        if (cfg.telemetryLog.get()) {
            LOGGER.info("[Awakening] {} -> {} | pity={} hardPity={} weights={}",
                    player.getGameProfile().getName(), result.id, pity, hard, Arrays.toString(w));
        }
        return new Roll(result, w, pity, hard);
    }

    private static double sum(double[] values) {
        double total = 0;
        for (double v : values) total += v;
        return total;
    }
}
