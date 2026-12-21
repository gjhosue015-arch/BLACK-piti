package com.blackclover.block;

import com.blackclover.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Estado del altar: cuando empezo el despertar y que grimorio se esta revelando (se sincroniza a los clientes). */
public class AltarBlockEntity extends BlockEntity {
    private long activeStart = -1L;
    private int activeDuration;
    private int resultLeaves = 1;

    public AltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTAR.get(), pos, state);
    }

    public boolean isActive(long gameTime) {
        return activeStart >= 0 && gameTime < activeStart + activeDuration + 5;
    }

    public void start(long gameTime, int duration, int leaves) {
        this.activeStart = gameTime;
        this.activeDuration = duration;
        this.resultLeaves = leaves;
        sync();
    }

    public void clear() {
        if (activeStart >= 0) {
            activeStart = -1L;
            sync();
        }
    }

    /** Progreso 0..1 del despertar, o -1 si el altar esta en reposo. */
    public float progress(float time) {
        if (activeStart < 0) return -1.0F;
        float p = (time - activeStart) / (float) Math.max(1, activeDuration);
        return p > 1.15F ? -1.0F : Math.max(0.0F, p);
    }

    public int getResultLeaves() {
        return resultLeaves;
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AltarBlockEntity be) {
        if (be.activeStart >= 0 && level.getGameTime() > be.activeStart + be.activeDuration + 10) {
            be.clear();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("ActiveStart", activeStart);
        tag.putInt("ActiveDuration", activeDuration);
        tag.putInt("ResultLeaves", resultLeaves);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        activeStart = tag.contains("ActiveStart") ? tag.getLong("ActiveStart") : -1L;
        activeDuration = tag.getInt("ActiveDuration");
        resultLeaves = Math.max(1, Math.min(5, tag.getInt("ResultLeaves")));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Los circulos del suelo se dibujan fuera del bloque: ampliamos la caja de render. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-4, -1, -4), worldPosition.offset(5, 6, 5));
    }
}
