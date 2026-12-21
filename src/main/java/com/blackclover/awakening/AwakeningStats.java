package com.blackclover.awakening;

import com.blackclover.GrimoireType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Estadisticas globales del mundo y marca de que el altar inicial ya se coloco. */
public class AwakeningStats extends SavedData {
    private static final String NAME = "blackclover_awakening";

    private final int[] counts = new int[GrimoireType.values().length];
    private int total;
    private int hardPityTriggers;
    private boolean altarPlaced;

    public static AwakeningStats get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AwakeningStats::load, AwakeningStats::new, NAME);
    }

    public static AwakeningStats load(CompoundTag tag) {
        AwakeningStats stats = new AwakeningStats();
        int[] saved = tag.getIntArray("Counts");
        System.arraycopy(saved, 0, stats.counts, 0, Math.min(saved.length, stats.counts.length));
        stats.total = tag.getInt("Total");
        stats.hardPityTriggers = tag.getInt("HardPity");
        stats.altarPlaced = tag.getBoolean("AltarPlaced");
        return stats;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putIntArray("Counts", counts);
        tag.putInt("Total", total);
        tag.putInt("HardPity", hardPityTriggers);
        tag.putBoolean("AltarPlaced", altarPlaced);
        return tag;
    }

    public void record(GrimoireType type, boolean hardPity) {
        counts[type.ordinal()]++;
        total++;
        if (hardPity) hardPityTriggers++;
        setDirty();
    }

    public int count(GrimoireType type) {
        return counts[type.ordinal()];
    }

    public int total() {
        return total;
    }

    public int hardPityTriggers() {
        return hardPityTriggers;
    }

    public boolean isAltarPlaced() {
        return altarPlaced;
    }

    public void setAltarPlaced() {
        altarPlaced = true;
        setDirty();
    }
}
