package com.blackclover.race;

import com.blackclover.BlackCloverMod;
import com.blackclover.network.MarkSyncPacket;
import com.blackclover.network.ModNetwork;
import com.blackclover.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.UUID;

/**
 * Pasiva de la armadura del elfo oscuro (set completo): cada golpe marca al enemigo
 * y 3 segundos despues le quita 1 corazon. Cada golpe cuenta por separado.
 */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID)
public class DarkElfMarkEvents {
    private static final String KEY = "blackclover_marks";
    private static final String OWNER = "blackclover_marks_owner";
    private static final int DELAY_TICKS = 60;     // 3 segundos
    private static final float DAMAGE_PER_MARK = 2.0F; // 1 corazon

    public static boolean hasFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.DARK_ELF_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.DARK_ELF_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.DARK_ELF_BOOTS.get());
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;

        DamageSource source = event.getSource();
        // Solo golpes cuerpo a cuerpo del jugador (el dano de la marca no cuenta, asi no hay bucle)
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        if (!(source.getEntity() instanceof ServerPlayer player) || target == player) return;
        if (!hasFullSet(player)) return;

        CompoundTag data = target.getPersistentData();
        long[] old = data.getLongArray(KEY);
        long[] marks = Arrays.copyOf(old, old.length + 1);
        marks[old.length] = target.level().getGameTime() + DELAY_TICKS;
        data.putLongArray(KEY, marks);
        data.putUUID(OWNER, player.getUUID());
        sync(target, marks.length);
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        CompoundTag data = entity.getPersistentData();
        if (!data.contains(KEY, Tag.TAG_LONG_ARRAY)) return;

        long now = entity.level().getGameTime();
        long[] marks = data.getLongArray(KEY);
        long[] left = new long[marks.length];
        int remaining = 0;
        int due = 0;
        for (long t : marks) {
            if (t <= now) {
                due++;
            } else {
                left[remaining++] = t;
            }
        }
        if (due == 0) return;

        if (remaining == 0) {
            data.remove(KEY);
        } else {
            data.putLongArray(KEY, Arrays.copyOf(left, remaining));
        }
        sync(entity, remaining);

        if (!entity.isAlive()) return;

        Entity owner = null;
        if (data.hasUUID(OWNER)) {
            UUID id = data.getUUID(OWNER);
            owner = entity.level().getPlayerByUUID(id);
        }
        DamageSource source = owner != null
                ? entity.level().damageSources().indirectMagic(owner, owner)
                : entity.level().damageSources().magic();
        entity.invulnerableTime = 0;
        entity.hurt(source, DAMAGE_PER_MARK * due);
    }

    private static void sync(LivingEntity entity, int count) {
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),
                new MarkSyncPacket(entity.getId(), count));
    }
}
