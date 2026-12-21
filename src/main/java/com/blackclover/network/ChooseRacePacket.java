package com.blackclover.network;

import com.blackclover.race.Race;
import com.blackclover.race.RaceData;
import com.blackclover.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: el jugador eligio una raza en el libro. */
public class ChooseRacePacket {
    public final String raceId;

    public ChooseRacePacket(String raceId) {
        this.raceId = raceId;
    }

    public static void encode(ChooseRacePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.raceId);
    }

    public static ChooseRacePacket decode(FriendlyByteBuf buf) {
        return new ChooseRacePacket(buf.readUtf());
    }

    public static void handle(ChooseRacePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Race race = Race.fromId(msg.raceId);
            if (race == null || RaceData.get(player) != null) return;

            // Debe tener el libro; se consume al elegir
            boolean consumed = false;
            for (ItemStack stack : player.getInventory().items) {
                if (stack.is(ModItems.RACE_BOOK.get())) {
                    stack.shrink(1);
                    consumed = true;
                    break;
                }
            }
            if (!consumed && player.getOffhandItem().is(ModItems.RACE_BOOK.get())) {
                player.getOffhandItem().shrink(1);
                consumed = true;
            }
            if (!consumed) return;

            RaceData.set(player, race);
            player.displayClientMessage(Component.translatable("message.blackclover.race_chosen",
                    Component.translatable(race.translationKey())), false);
        });
        ctx.get().setPacketHandled(true);
    }
}
