package com.blackclover.network;

import com.blackclover.client.AwakeningClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: empieza la secuencia (el resultado ya se decidio en el servidor; el cliente solo lo dramatiza). */
public class AwakeningStartPacket {
    public final BlockPos altar;
    public final int leaves;
    public final int duration;
    public final float yaw;

    public AwakeningStartPacket(BlockPos altar, int leaves, int duration, float yaw) {
        this.altar = altar;
        this.leaves = leaves;
        this.duration = duration;
        this.yaw = yaw;
    }

    public static void encode(AwakeningStartPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.altar);
        buf.writeVarInt(msg.leaves);
        buf.writeVarInt(msg.duration);
        buf.writeFloat(msg.yaw);
    }

    public static AwakeningStartPacket decode(FriendlyByteBuf buf) {
        return new AwakeningStartPacket(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readFloat());
    }

    public static void handle(AwakeningStartPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AwakeningClient.start(msg)));
        ctx.get().setPacketHandled(true);
    }
}
