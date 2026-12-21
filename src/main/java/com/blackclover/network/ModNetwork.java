package com.blackclover.network;

import com.blackclover.BlackCloverMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BlackCloverMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ChooseRacePacket.class,
                ChooseRacePacket::encode, ChooseRacePacket::decode, ChooseRacePacket::handle);
        CHANNEL.registerMessage(id++, SyncRacePacket.class,
                SyncRacePacket::encode, SyncRacePacket::decode, SyncRacePacket::handle);
        CHANNEL.registerMessage(id++, MarkSyncPacket.class,
                MarkSyncPacket::encode, MarkSyncPacket::decode, MarkSyncPacket::handle);
        CHANNEL.registerMessage(id++, AwakeningStartPacket.class,
                AwakeningStartPacket::encode, AwakeningStartPacket::decode, AwakeningStartPacket::handle);
        CHANNEL.registerMessage(id++, AwakeningEndPacket.class,
                AwakeningEndPacket::encode, AwakeningEndPacket::decode, AwakeningEndPacket::handle);
    }
}
