package com.blackclover.awakening;

import com.blackclover.BlackCloverMod;
import com.blackclover.config.BlackCloverConfig;
import com.blackclover.registry.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/** Coloca un Altar Inicial de Despertar junto al spawn del mundo, una sola vez. */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID)
public class AltarSpawner {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!BlackCloverConfig.COMMON.placeAltarAtSpawn.get()) return;
        AwakeningStats stats = AwakeningStats.get(event.getServer());
        if (stats.isAltarPlaced()) return;

        ServerLevel level = event.getServer().overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos site = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.offset(4, 0, 4));
        build(level, site);
        stats.setAltarPlaced();
        LOGGER.info("[BlackClover] Altar Inicial de Despertar colocado en {}", site);
    }

    /** Plataforma de piedra oscura con el altar en el centro. site = primer bloque libre sobre el suelo. */
    private static void build(ServerLevel level, BlockPos site) {
        int floorY = site.getY() - 1;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > 4.4D) continue;
                BlockPos floor = new BlockPos(site.getX() + dx, floorY, site.getZ() + dz);
                level.setBlock(floor, r >= 3.3D
                        ? Blocks.GILDED_BLACKSTONE.defaultBlockState()
                        : (((dx + dz) & 1) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                                : Blocks.POLISHED_BLACKSTONE.defaultBlockState()), 2);
                for (int y = 1; y <= 4; y++) {
                    BlockPos above = floor.above(y);
                    if (!level.getBlockState(above).isAir()) {
                        level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(site, ModBlocks.ALTAR.get().defaultBlockState(), 3);
    }
}
