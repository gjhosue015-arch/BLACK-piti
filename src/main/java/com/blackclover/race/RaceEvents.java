package com.blackclover.race;

import com.blackclover.BlackCloverMod;
import com.blackclover.network.ModNetwork;
import com.blackclover.network.SyncRacePacket;
import com.blackclover.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID)
public class RaceEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceData.sync(player);
            giveBookIfNeeded(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceData.sync(player);
            giveBookIfNeeded(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceData.sync(player);
        }
    }

    /** Conserva la raza al morir. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        String id = event.getOriginal().getPersistentData().getString(RaceData.KEY);
        if (!id.isEmpty()) {
            event.getEntity().getPersistentData().putString(RaceData.KEY, id);
        }
    }

    /** Cuando un jugador empieza a ver a otro, le mandamos la raza del otro. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            Race race = RaceData.get(target);
            if (race != null) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                        new SyncRacePacket(target.getUUID(), race.id));
            }
        }
    }

    /** Si el jugador aun no tiene raza y no tiene el libro, se lo damos. */
    private static void giveBookIfNeeded(ServerPlayer player) {
        if (RaceData.get(player) != null) return;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.RACE_BOOK.get())) return;
        }
        if (player.getOffhandItem().is(ModItems.RACE_BOOK.get())) return;
        player.addItem(new ItemStack(ModItems.RACE_BOOK.get()));
    }
}
