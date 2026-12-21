package com.blackclover.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/** Configuracion editable (carpeta config/): sorteo, pity, telemetria y efectos visuales. */
public final class BlackCloverConfig {
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> common = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = common.getLeft();
        COMMON_SPEC = common.getRight();
        Pair<Client, ForgeConfigSpec> client = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private BlackCloverConfig() {}

    public static final class Common {
        public final ForgeConfigSpec.IntValue permissionLevel;
        public final ForgeConfigSpec.IntValue cooldownSeconds;
        public final ForgeConfigSpec.BooleanValue freeFirstAwakening;
        public final ForgeConfigSpec.IntValue tokensPerSpin;
        public final ForgeConfigSpec.IntValue confirmSeconds;
        public final ForgeConfigSpec.BooleanValue preventDuplicates;
        public final ForgeConfigSpec.BooleanValue placeAltarAtSpawn;

        private final ForgeConfigSpec.IntValue[] weights = new ForgeConfigSpec.IntValue[5];

        public final ForgeConfigSpec.BooleanValue pityEnabled;
        public final ForgeConfigSpec.IntValue pitySoft;
        public final ForgeConfigSpec.IntValue pityHard;
        public final ForgeConfigSpec.DoubleValue pityBoost;

        public final ForgeConfigSpec.BooleanValue telemetryLog;
        public final ForgeConfigSpec.BooleanValue telemetryStats;

        Common(ForgeConfigSpec.Builder b) {
            b.push("awakening");
            permissionLevel = b.comment("Nivel de permiso minimo para usar el altar (0 = todos, 2 = solo operadores).")
                    .defineInRange("permissionLevel", 0, 0, 4);
            cooldownSeconds = b.comment("Segundos de espera entre despertares de un mismo jugador.")
                    .defineInRange("cooldownSeconds", 5, 0, 600);
            freeFirstAwakening = b.comment("El primer despertar de cada jugador no cuesta Clover Token.")
                    .define("freeFirstAwakening", true);
            tokensPerSpin = b.comment("Clover Tokens que cuesta cada nuevo sorteo (despues del gratis).")
                    .defineInRange("tokensPerSpin", 1, 1, 64);
            confirmSeconds = b.comment("Segundos para confirmar con un segundo clic izquierdo el gasto del token.")
                    .defineInRange("confirmSeconds", 6, 2, 30);
            preventDuplicates = b.comment("Evita que salga un grimorio que el jugador ya obtuvo en el altar (hasta que tenga los 5).")
                    .define("preventDuplicates", true);
            placeAltarAtSpawn = b.comment("Coloca automaticamente un Altar Inicial cerca del spawn del mundo (una sola vez).")
                    .define("placeAltarAtSpawn", true);
            b.pop();

            b.push("weights");
            b.comment("Pesos del sorteo (no tienen que sumar 100). 1 y 5 hojas = muy raros, 4 hojas = dificil, 2 y 3 = comunes.");
            weights[0] = b.defineInRange("oneLeaf", 4, 0, 100000);
            weights[1] = b.defineInRange("twoLeaf", 40, 0, 100000);
            weights[2] = b.defineInRange("threeLeaf", 40, 0, 100000);
            weights[3] = b.defineInRange("fourLeaf", 12, 0, 100000);
            weights[4] = b.defineInRange("fiveLeaf", 4, 0, 100000);
            b.pop();

            b.push("pity");
            pityEnabled = b.comment("Activa el pity: cuantas mas tiradas seguidas sin grimorio raro (1, 4 o 5 hojas), mas probable es que salga.")
                    .define("enabled", true);
            pitySoft = b.comment("Tiradas sin raro a partir de las cuales sube la probabilidad de los raros.")
                    .defineInRange("softThreshold", 6, 1, 1000);
            pityHard = b.comment("Tiradas sin raro tras las cuales el siguiente grimorio es seguro un raro.")
                    .defineInRange("hardThreshold", 12, 1, 1000);
            pityBoost = b.comment("Multiplicador extra por cada tirada pasada el umbral suave (0.25 = +25% por tirada).")
                    .defineInRange("boostPerSpin", 0.25D, 0.0D, 10.0D);
            b.pop();

            b.push("telemetry");
            telemetryLog = b.comment("Escribe en el log del servidor cada tirada (jugador, resultado, pity, pesos).")
                    .define("logRolls", false);
            telemetryStats = b.comment("Guarda estadisticas globales de resultados (se ven con /blackclover stats).")
                    .define("trackStats", true);
            b.pop();
        }

        public int weight(int index) {
            return weights[index].get();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.IntValue vfxQuality;
        public final ForgeConfigSpec.IntValue maxParticlesPerTick;
        public final ForgeConfigSpec.DoubleValue cameraShake;
        public final ForgeConfigSpec.BooleanValue fovEffect;
        public final ForgeConfigSpec.BooleanValue cinematicCamera;
        public final ForgeConfigSpec.BooleanValue letterbox;

        Client(ForgeConfigSpec.Builder b) {
            b.push("awakening_vfx");
            vfxQuality = b.comment("Calidad de los efectos: 0 = baja, 1 = media, 2 = alta.")
                    .defineInRange("quality", 2, 0, 2);
            maxParticlesPerTick = b.comment("Presupuesto maximo de particulas por tick durante el despertar.")
                    .defineInRange("maxParticlesPerTick", 48, 4, 300);
            cameraShake = b.comment("Intensidad del temblor de camara (0 = sin temblor).")
                    .defineInRange("cameraShake", 1.0D, 0.0D, 2.0D);
            fovEffect = b.comment("Efecto sutil de zoom (FOV) durante la secuencia.")
                    .define("fovEffect", true);
            cinematicCamera = b.comment("Cambia a una camara frontal durante la secuencia.")
                    .define("cinematicCamera", true);
            letterbox = b.comment("Barras negras cinematograficas arriba y abajo.")
                    .define("letterbox", true);
            b.pop();
        }
    }
}
