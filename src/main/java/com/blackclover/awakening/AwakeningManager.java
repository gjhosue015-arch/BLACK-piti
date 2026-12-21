package com.blackclover.awakening;

import com.blackclover.GrimoireType;
import com.blackclover.block.AltarBlock;
import com.blackclover.block.AltarBlockEntity;
import com.blackclover.config.BlackCloverConfig;
import com.blackclover.network.AwakeningEndPacket;
import com.blackclover.network.AwakeningStartPacket;
import com.blackclover.network.ModNetwork;
import com.blackclover.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Toda la logica del despertar vive aqui, en el servidor: validacion, cobro del token, sorteo, bloqueo del jugador y entrega.
 * El cliente solo recibe un paquete para reproducir camara, audio y VFX.
 */
public final class AwakeningManager {
    /** Duracion total de la secuencia en ticks (6,5 s). */
    public static final int DURATION = 130;

    private record Session(BlockPos altar, long start, Vec3 anchor, float yaw) {}

    private record Confirm(BlockPos pos, long expires) {}

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Confirm> CONFIRMS = new HashMap<>();

    private AwakeningManager() {}

    public static boolean isActive(Player player) {
        return SESSIONS.containsKey(player.getUUID());
    }

    /** Clic izquierdo sobre el altar (siempre servidor). */
    public static void handleLeftClick(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        if (!(level.getBlockState(pos).getBlock() instanceof AltarBlock)) return;
        if (!(level.getBlockEntity(pos) instanceof AltarBlockEntity altar)) return;
        BlackCloverConfig.Common cfg = BlackCloverConfig.COMMON;
        UUID id = player.getUUID();
        long now = level.getGameTime();

        // ---- validaciones ----
        if (!player.isAlive() || player.isSpectator()) return;
        if (SESSIONS.containsKey(id)) return;
        if (!player.hasPermissions(cfg.permissionLevel.get())) {
            message(player, "message.blackclover.altar.no_permission");
            return;
        }
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 36.0D) return;
        if (altar.isActive(now)) {
            message(player, "message.blackclover.altar.busy");
            return;
        }
        Long cooldownEnd = COOLDOWNS.get(id);
        if (cooldownEnd != null && now < cooldownEnd) {
            message(player, "message.blackclover.altar.cooldown", Math.max(1, (int) Math.ceil((cooldownEnd - now) / 20.0D)));
            return;
        }

        // ---- coste: primer despertar gratis, luego Clover Tokens con confirmacion ----
        boolean free = cfg.freeFirstAwakening.get() && !AwakeningData.freeUsed(player);
        if (!free) {
            int cost = cfg.tokensPerSpin.get();
            if (countTokens(player) < cost) {
                message(player, "message.blackclover.altar.need_token", cost);
                return;
            }
            Confirm confirm = CONFIRMS.get(id);
            if (confirm == null || !confirm.pos().equals(pos) || now > confirm.expires()) {
                CONFIRMS.put(id, new Confirm(pos.immutable(), now + cfg.confirmSeconds.get() * 20L));
                player.displayClientMessage(Component.translatable("message.blackclover.altar.confirm",
                        cost, cfg.confirmSeconds.get()), true);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 0.7F);
                return;
            }
            CONFIRMS.remove(id);
            consumeTokens(player, cost);
        } else {
            AwakeningData.setFreeUsed(player);
        }

        // ---- sorteo (servidor) y reserva del resultado ----
        AwakeningRoller.Roll roll = AwakeningRoller.roll(player, level.random);
        AwakeningData.setPending(player, roll.type());

        // El jugador se queda en su sitio mirando en sentido contrario al altar
        Vec3 center = Vec3.atCenterOf(pos);
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        float yaw = dx * dx + dz * dz < 1.0E-4D ? player.getYRot() : (float) Math.toDegrees(Math.atan2(-dx, dz));
        Vec3 anchor = player.position();
        player.connection.teleport(anchor.x, anchor.y, anchor.z, yaw, 8.0F);

        SESSIONS.put(id, new Session(pos.immutable(), now, anchor, yaw));
        altar.start(now, DURATION, roll.type().leaves);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new AwakeningStartPacket(pos, roll.type().leaves, DURATION, yaw));
    }

    /** Se llama cada tick del jugador (servidor): mantiene el bloqueo y termina la secuencia. */
    public static void tick(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        ServerLevel level = player.serverLevel();

        if (!player.isAlive()) {
            // El resultado queda guardado como pendiente y se entrega al reaparecer
            SESSIONS.remove(player.getUUID());
            clearAltar(level, session);
            return;
        }
        if (player.distanceToSqr(session.anchor()) > 0.25D) {
            player.connection.teleport(session.anchor().x, session.anchor().y, session.anchor().z, session.yaw(), 8.0F);
        }
        player.setDeltaMovement(Vec3.ZERO);

        boolean altarGone = !(level.getBlockState(session.altar()).getBlock() instanceof AltarBlock);
        if (altarGone || level.getGameTime() - session.start() >= DURATION) {
            finish(player);
        }
    }

    /** Termina la secuencia y entrega el grimorio. */
    public static void finish(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session != null) {
            COOLDOWNS.put(player.getUUID(), player.serverLevel().getGameTime()
                    + BlackCloverConfig.COMMON.cooldownSeconds.get() * 20L);
            clearAltar(player.serverLevel(), session);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AwakeningEndPacket());
        }
        deliverPending(player);
    }

    /** Sin sesion activa (por ejemplo al volver a entrar o reaparecer): entrega lo que quedo pendiente. */
    public static void deliverPending(ServerPlayer player) {
        GrimoireType type = AwakeningData.pending(player);
        if (type == null) return;
        AwakeningData.clearPending(player);

        ItemStack stack = new ItemStack(ModItems.GRIMOIRES.get(type).get());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        AwakeningData.markOwned(player, type);

        player.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 24));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.translatable("title.blackclover.awakening.subtitle", Component.translatable("item.blackclover." + type.id))));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.blackclover.awakening")));
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.3F);
    }

    public static void forget(ServerPlayer player) {
        SESSIONS.remove(player.getUUID());
        CONFIRMS.remove(player.getUUID());
    }

    private static void clearAltar(ServerLevel level, Session session) {
        if (level.getBlockEntity(session.altar()) instanceof AltarBlockEntity altar) {
            altar.clear();
        }
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    private static int countTokens(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.CLOVER_TOKEN.get())) count += stack.getCount();
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModItems.CLOVER_TOKEN.get())) count += stack.getCount();
        }
        return count;
    }

    private static void consumeTokens(Player player, int amount) {
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) return;
            if (stack.is(ModItems.CLOVER_TOKEN.get())) {
                int take = Math.min(stack.getCount(), remaining);
                stack.shrink(take);
                remaining -= take;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (remaining <= 0) return;
            if (stack.is(ModItems.CLOVER_TOKEN.get())) {
                int take = Math.min(stack.getCount(), remaining);
                stack.shrink(take);
                remaining -= take;
            }
        }
    }
}
