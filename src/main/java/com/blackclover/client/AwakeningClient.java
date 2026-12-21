package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireType;
import com.blackclover.config.BlackCloverConfig;
import com.blackclover.network.AwakeningStartPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/**
 * Cinematica del despertar (solo cliente: camara, audio y VFX). El resultado y la entrega los decide el servidor.
 *
 * Linea de tiempo (progreso 0..1 de la duracion):
 *   0.00  el altar empieza a encenderse (lo dibuja AltarRenderer), pulso grave, camara frontal
 *   0.14  se abre el circulo magico flotante sobre el jugador, lluvia de glifos hacia el
 *   0.14-0.72  tension: el temblor y el zoom crecen, energia del altar -> jugador -> circulo
 *   0.72  destello: el grimorio emerge del circulo
 *   0.72-0.95  el libro desciende abriendose hasta quedar delante del pecho
 *   1.00  el servidor entrega el item y manda el paquete de fin
 */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AwakeningClient {
    private static final float T_CIRCLE = 0.14F;
    private static final float T_FLASH = 0.72F;
    private static final float T_LAND = 0.95F;
    private static final double CIRCLE_HEIGHT = 3.4D;

    private static final ResourceLocation RING_MID =
            new ResourceLocation(BlackCloverMod.MODID, "textures/entity/altar_ring_mid.png");
    private static final ResourceLocation[] CIRCLES = new ResourceLocation[5];

    static {
        for (int i = 0; i < 5; i++) {
            CIRCLES[i] = new ResourceLocation(BlackCloverMod.MODID, "textures/entity/circle_" + (i + 1) + ".png");
        }
    }

    private static boolean active;
    private static int ticks;
    private static int duration = 130;
    private static int leaves = 1;
    private static BlockPos altar = BlockPos.ZERO;
    private static float lockYaw;
    private static CameraType previousCamera;
    private static boolean flashed;
    private static int budget;
    private static final GrimoireState BOOK = new GrimoireState();

    private AwakeningClient() {}

    // ------------------------------------------------------------------ inicio / fin

    public static void start(AwakeningStartPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        active = true;
        ticks = 0;
        duration = Math.max(20, packet.duration);
        leaves = Mth.clamp(packet.leaves, 1, 5);
        altar = packet.altar;
        lockYaw = packet.yaw;
        flashed = false;
        BOOK.open = BOOK.prevOpen = 0.0F;
        BOOK.phase = BOOK.prevPhase = 0.0F;
        BOOK.type = GrimoireType.values()[leaves - 1];
        if (BlackCloverConfig.CLIENT.cinematicCamera.get()) {
            previousCamera = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        } else {
            previousCamera = null;
        }
    }

    public static void end() {
        if (!active) return;
        active = false;
        Minecraft mc = Minecraft.getInstance();
        if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
        if (mc.screen == null && !mc.mouseHandler.isMouseGrabbed()) {
            mc.mouseHandler.grabMouse();
        }
    }

    public static boolean isActive() {
        return active;
    }

    private static float progress(float partialTick) {
        return Mth.clamp((ticks + partialTick) / duration, 0.0F, 1.2F);
    }

    private static GrimoireType type() {
        return GrimoireType.values()[leaves - 1];
    }

    // ------------------------------------------------------------------ tick: bloqueo, sonido y particulas

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !active) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            active = false;
            return;
        }
        ticks++;
        if (ticks > duration + 60) { // seguro por si se pierde el paquete de fin
            end();
            return;
        }
        lockView(mc, player);
        tickBook();
        playSounds(mc, player);
        spawnParticles(mc.level, player);
    }

    private static void lockView(Minecraft mc, LocalPlayer player) {
        if (BlackCloverConfig.CLIENT.cinematicCamera.get() && mc.options.getCameraType() != CameraType.THIRD_PERSON_FRONT) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
        player.setYRot(lockYaw);
        player.setXRot(8.0F);
        player.yRotO = lockYaw;
        player.xRotO = 8.0F;
        player.yHeadRot = lockYaw;
        player.yHeadRotO = lockYaw;
        player.yBodyRot = lockYaw;
        player.yBodyRotO = lockYaw;
        if (mc.mouseHandler.isMouseGrabbed()) {
            mc.mouseHandler.releaseMouse();
        }
        if (mc.screen instanceof AbstractContainerScreen<?>) {
            mc.setScreen(null);
        }
    }

    private static void tickBook() {
        float t = ticks / (float) duration;
        float p = Mth.clamp((t - T_FLASH) / (T_LAND - T_FLASH), 0.0F, 1.0F);
        BOOK.prevOpen = BOOK.open;
        BOOK.prevPhase = BOOK.phase;
        BOOK.open = VfxUtil.smooth((p - 0.25F) / 0.6F);
        BOOK.phase += 0.45F;
    }

    private static void playSounds(Minecraft mc, LocalPlayer player) {
        int flashTick = (int) (duration * T_FLASH);
        int circleTick = (int) (duration * T_CIRCLE);
        if (ticks == 1) {
            sound(mc, player, SoundEvents.BEACON_ACTIVATE, 0.7F, 0.7F);
            sound(mc, player, SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 0.6F);
        }
        if (ticks % 14 == 0 && ticks < flashTick) {
            float k = ticks / (float) flashTick;
            sound(mc, player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 0.6F + 0.9F * k);
            sound(mc, player, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.25F, 0.5F + k);
        }
        if (ticks == circleTick) {
            sound(mc, player, SoundEvents.END_PORTAL_SPAWN, 0.2F, 1.9F);
            sound(mc, player, SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9F, 0.7F);
        }
        if (ticks == flashTick) {
            sound(mc, player, SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.3F);
            sound(mc, player, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.0F, 0.6F);
            sound(mc, player, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.25F, 1.8F);
        }
        if (ticks == (int) (duration * 0.80F)) {
            sound(mc, player, SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.4F);
        }
    }

    private static void sound(Minecraft mc, LocalPlayer player, SoundEvent sound, float volume, float pitch) {
        mc.level.playLocalSound(player.getX(), player.getY() + 1.0D, player.getZ(), sound,
                SoundSource.PLAYERS, volume, pitch, false);
    }

    // ------------------------------------------------------------------ particulas (con presupuesto)

    private static void emit(ClientLevel level, ParticleOptions particle, double x, double y, double z,
                             double vx, double vy, double vz) {
        if (budget <= 0) return;
        budget--;
        level.addParticle(particle, x, y, z, vx, vy, vz);
    }

    private static void spawnParticles(ClientLevel level, LocalPlayer player) {
        BlackCloverConfig.Client cfg = BlackCloverConfig.CLIENT;
        int quality = cfg.vfxQuality.get();
        budget = (int) (cfg.maxParticlesPerTick.get() * (quality == 0 ? 0.35D : quality == 1 ? 0.7D : 1.0D));
        int per = quality == 0 ? (ticks % 2 == 0 ? 1 : 0) : quality;

        RandomSource random = level.random;
        float t = ticks / (float) duration;
        GrimoireType type = type();
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(type.r, type.g, type.b), 0.8F);
        Vec3 center = Vec3.atCenterOf(altar);
        Vec3 feet = player.position();
        Vec3 circle = feet.add(0.0D, CIRCLE_HEIGHT, 0.0D);

        // Anillo del suelo: motas que suben despacio
        if (t < T_FLASH) {
            for (int i = 0; i < per; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double radius = 1.4D + random.nextDouble() * 1.9D;
                emit(level, dust, center.x + Math.cos(angle) * radius, center.y - 0.35D, center.z + Math.sin(angle) * radius,
                        0.0D, 0.05D, 0.0D);
            }
        }
        // Energia direccional: de la piedra del altar hacia el jugador
        if (t > 0.05F && t < T_FLASH) {
            Vec3 from = center.add(0.0D, 0.7D, 0.0D);
            Vec3 dir = feet.add(0.0D, 1.2D, 0.0D).subtract(from).normalize().scale(0.18D);
            emit(level, ParticleTypes.END_ROD, from.x, from.y, from.z, dir.x, dir.y, dir.z);
        }
        // Glifos que bajan del circulo flotante hacia el jugador
        if (t > T_CIRCLE && t < T_FLASH) {
            float scale = circleScale(t);
            for (int i = 0; i < per; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double radius = 1.5D * scale;
                double sx = circle.x + Math.cos(angle) * radius;
                double sz = circle.z + Math.sin(angle) * radius;
                Vec3 toPlayer = feet.add(0.0D, 1.7D, 0.0D).subtract(sx, circle.y, sz);
                emit(level, ParticleTypes.ENCHANT, sx, circle.y, sz, toPlayer.x, toPlayer.y, toPlayer.z);
            }
            // Columna de luz que asciende del jugador al circulo
            emit(level, dust, feet.x + (random.nextDouble() - 0.5D) * 0.5D, feet.y + 0.2D,
                    feet.z + (random.nextDouble() - 0.5D) * 0.5D, 0.0D, 0.16D, 0.0D);
        }
        // Destello (una sola vez): rafaga direccional hacia abajo
        if (!flashed && t >= T_FLASH) {
            flashed = true;
            emit(level, ParticleTypes.FLASH, circle.x, circle.y, circle.z, 0.0D, 0.0D, 0.0D);
            int sparks = quality == 0 ? 8 : quality == 1 ? 16 : 28;
            for (int i = 0; i < sparks; i++) {
                emit(level, ParticleTypes.END_ROD, circle.x, circle.y, circle.z,
                        (random.nextDouble() - 0.5D) * 0.35D, -0.12D - random.nextDouble() * 0.25D,
                        (random.nextDouble() - 0.5D) * 0.35D);
            }
            for (int i = 0; i < sparks / 2; i++) {
                emit(level, ParticleTypes.ELECTRIC_SPARK, circle.x + (random.nextDouble() - 0.5D),
                        circle.y, circle.z + (random.nextDouble() - 0.5D), 0.0D, -0.1D, 0.0D);
            }
        }
        // Estela del grimorio mientras desciende
        if (t >= T_FLASH && t < T_LAND) {
            Vec3 book = bookPosition(player, t, 0.0F);
            emit(level, ParticleTypes.END_ROD, book.x, book.y, book.z,
                    (random.nextDouble() - 0.5D) * 0.03D, 0.02D, (random.nextDouble() - 0.5D) * 0.03D);
            emit(level, dust, book.x, book.y, book.z, 0.0D, 0.03D, 0.0D);
        }
    }

    // ------------------------------------------------------------------ geometria de la secuencia

    private static float circleScale(float t) {
        float open = VfxUtil.smooth((t - T_CIRCLE) / 0.30F);
        float close = 1.0F - VfxUtil.smooth((t - T_LAND) / 0.05F);
        return open * close;
    }

    private static Vec3 bookPosition(LocalPlayer player, float t, float partialTick) {
        float p = Mth.clamp((t - T_FLASH) / (T_LAND - T_FLASH), 0.0F, 1.0F);
        float e = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
        Vec3 base = player.getPosition(partialTick);
        double yaw = Math.toRadians(lockYaw);
        Vec3 forward = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        Vec3 start = base.add(0.0D, CIRCLE_HEIGHT, 0.0D);
        Vec3 end = base.add(forward.x * 0.95D, 1.45D, forward.z * 0.95D);
        double spiral = (1.0F - e) * 0.25D;
        return start.lerp(end, e).add(Math.cos(p * 7.0F) * spiral, 0.0D, Math.sin(p * 7.0F) * spiral);
    }

    // ------------------------------------------------------------------ camara

    private static float shakeAmplitude(float t) {
        if (t < T_FLASH) {
            return 0.12F + 0.88F * VfxUtil.smooth((t - 0.30F) / (T_FLASH - 0.30F));
        }
        return 1.5F * (float) Math.exp(-(t - T_FLASH) * 18.0F);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!active) return;
        float partial = (float) event.getPartialTick();
        float t = progress(partial);
        float time = ticks + partial;
        float amp = (float) (BlackCloverConfig.CLIENT.cameraShake.get() * shakeAmplitude(t));
        float lookUp = 7.0F * VfxUtil.smooth((t - T_CIRCLE) / 0.30F) * (1.0F - VfxUtil.smooth((t - T_LAND) / 0.05F));

        event.setYaw(event.getYaw() + Mth.sin(time * 1.7F) * 0.35F * amp);
        event.setPitch(event.getPitch() - lookUp + Mth.sin(time * 2.3F + 1.0F) * 0.30F * amp);
        event.setRoll(event.getRoll() + Mth.sin(time * 1.1F + 2.0F) * 0.50F * amp);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!active || !BlackCloverConfig.CLIENT.fovEffect.get()) return;
        float t = progress((float) event.getPartialTick());
        float zoom = 0.06F * VfxUtil.smooth(t / 0.5F);
        if (t >= T_FLASH) {
            zoom += 0.05F * (float) Math.exp(-(t - T_FLASH) * 14.0F);
        }
        zoom *= 1.0F - VfxUtil.smooth((t - T_LAND) / 0.05F);
        event.setFOV(event.getFOV() * (1.0D - zoom));
    }

    // ------------------------------------------------------------------ bloqueo de entradas

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!active) return;
        var input = event.getInput();
        input.leftImpulse = 0.0F;
        input.forwardImpulse = 0.0F;
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (active) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        active = false;
        previousCamera = null;
    }

    // ------------------------------------------------------------------ pantalla: barras y destello

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Post event) {
        if (!active) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float t = progress(event.getPartialTick());

        if (BlackCloverConfig.CLIENT.letterbox.get()) {
            float ease = VfxUtil.smooth(t / 0.08F) * (1.0F - VfxUtil.smooth((t - 0.96F) / 0.04F));
            int bar = (int) (height * 0.11F * ease);
            if (bar > 0) {
                graphics.fill(0, 0, width, bar, 0xFF000000);
                graphics.fill(0, height - bar, width, height, 0xFF000000);
            }
        }

        float flash = Math.max(0.0F, 1.0F - Math.abs(t - T_FLASH) / 0.045F);
        if (flash > 0.01F) {
            GrimoireType type = type();
            int r = (int) (255 - (255 - type.r * 255) * 0.25F);
            int g = (int) (255 - (255 - type.g * 255) * 0.25F);
            int b = (int) (255 - (255 - type.b * 255) * 0.25F);
            int alpha = (int) (flash * 215.0F);
            graphics.fill(0, 0, width, height, (alpha << 24) | (r << 16) | (g << 8) | b);
        }
    }

    // ------------------------------------------------------------------ mundo: circulo flotante y grimorio

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!active || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        float partial = event.getPartialTick();
        float t = progress(partial);
        float time = ticks + partial;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        GrimoireType type = type();
        Vec3 base = player.getPosition(partial);

        // Circulo magico flotante, horizontal y bien separado de la cabeza
        float scale = circleScale(t);
        if (scale > 0.01F) {
            float pulse = 0.85F + 0.15F * Mth.sin(time * 0.2F);
            pose.pushPose();
            pose.translate(base.x - cam.x, base.y + CIRCLE_HEIGHT - cam.y, base.z - cam.z);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));

            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(time * 1.4F));
            float a = 0.95F * pulse * scale;
            VfxUtil.flatQuad(pose, buffer.getBuffer(RenderType.eyes(CIRCLES[leaves - 1])), 1.7F * scale,
                    type.r * a, type.g * a, type.b * a);
            pose.popPose();

            pose.pushPose();
            pose.translate(0.0D, 0.0D, -0.01D);
            pose.mulPose(Axis.ZP.rotationDegrees(-time * 2.2F));
            float b = 0.55F * pulse * scale;
            VfxUtil.flatQuad(pose, buffer.getBuffer(RenderType.eyes(RING_MID)), 2.3F * scale,
                    type.r * b, type.g * b, type.b * b);
            pose.popPose();

            pose.popPose();
        }

        // Grimorio emergiendo del circulo: reutiliza el mismo libro que se abre en la mano
        if (t >= T_FLASH && t < 1.0F) {
            float p = Mth.clamp((t - T_FLASH) / (T_LAND - T_FLASH), 0.0F, 1.0F);
            float e = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
            Vec3 pos = bookPosition(player, t, partial);
            BOOK.prevOpen = BOOK.open;
            BOOK.prevPhase = BOOK.phase;

            pose.pushPose();
            pose.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(cam.x - pos.x, cam.z - pos.z)));
            float size = (0.25F + 0.65F * e) * (1.0F - VfxUtil.smooth((t - 0.97F) / 0.03F));
            GrimoireBookRenderer.renderOpenBook(type, BOOK, 0.0F, time, pose, buffer, LightTexture.FULL_BRIGHT, size);
            pose.popPose();
        }

        buffer.endBatch();
    }
}
