package com.blackclover.client;

import com.blackclover.GrimoireType;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Estado de animacion del grimorio de cada jugador (apertura y paso de paginas). */
public class GrimoireState {
    private static final Map<UUID, GrimoireState> STATES = new ConcurrentHashMap<>();

    public GrimoireType type;
    public float open, prevOpen;
    public float phase, prevPhase;
    private int boost;
    private boolean wasHolding;

    public static GrimoireState get(UUID id) {
        return STATES.computeIfAbsent(id, k -> new GrimoireState());
    }

    public static void clear() {
        STATES.clear();
    }

    public void tick(boolean holding) {
        prevOpen = open;
        prevPhase = phase;

        if (holding) {
            if (!wasHolding) {
                boost = 36; // casi 2 segundos pasando paginas rapido al abrir
            }
            open = Math.min(1.0F, open + 0.1F);
        } else {
            open = Math.max(0.0F, open - 0.15F);
            boost = 0;
        }
        wasHolding = holding;

        if (open > 0.0F) {
            if (boost > 0) {
                boost--;
                phase += 0.4F;   // paginas rapidas
            } else {
                phase += 0.02F;  // pagina ocasional
            }
        }
    }

    public float openAt(float partialTick) {
        return Mth.lerp(partialTick, prevOpen, open);
    }

    public float phaseAt(float partialTick) {
        return Mth.lerp(partialTick, prevPhase, phase);
    }
}
