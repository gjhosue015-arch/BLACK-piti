package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireItem;
import com.blackclover.GrimoireType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Anima el libro y genera un aura sutil que sale del borde superior del grimorio. */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GrimoireAura {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.side.isClient()) return;

        Player player = event.player;
        GrimoireState state = GrimoireState.get(player.getUUID());

        ItemStack held = player.getMainHandItem();
        boolean holding = held.getItem() instanceof GrimoireItem;
        if (holding) {
            state.type = ((GrimoireItem) held.getItem()).getType();
        }
        state.tick(holding);

        if (player.isInvisible() || player.isSpectator()) return;

        boolean open = state.open > 0.3F && state.type != null;
        GrimoireType type;
        double x, y, z;
        double yaw = Math.toRadians(player.yBodyRot);
        // Vector "derecha" del libro: el aura se reparte a lo ancho de la portada
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        Minecraft mc = Minecraft.getInstance();

        if (open) {
            type = state.type;
            if (player == mc.player && mc.options.getCameraType().isFirstPerson()) {
                Vec3 eye = player.getEyePosition();
                Vec3 look = player.getViewVector(1.0F);
                Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                rightX = right.x;
                rightZ = right.z;
                x = eye.x + look.x * 0.85D - right.x * 0.22D;
                y = eye.y + look.y * 0.85D - 0.22D;
                z = eye.z + look.z * 0.85D - right.z * 0.22D;
            } else {
                x = player.getX() - Math.sin(yaw) * GrimoireFloat.FRONT_DIST;
                z = player.getZ() + Math.cos(yaw) * GrimoireFloat.FRONT_DIST;
                y = player.getY() + GrimoireFloat.SHOULDER_Y + GrimoireFloat.FRONT_HEIGHT
                        + GrimoireFloat.bob(player.tickCount);
            }
        } else {
            ItemStack stack = GrimoireFloat.find(player);
            if (!(stack.getItem() instanceof GrimoireItem grimoire)) return;
            type = grimoire.getType();
            x = player.getX() + Math.cos(yaw) * GrimoireFloat.SIDE;
            z = player.getZ() + Math.sin(yaw) * GrimoireFloat.SIDE;
            y = player.getY() + GrimoireFloat.SHOULDER_Y + GrimoireFloat.HEIGHT
                    + GrimoireFloat.bob(player.tickCount) + 0.15D;
        }

        spawn(player.level(), type, x, y, z, rightX, rightZ, player.tickCount, open);
    }

    /** Pocas particulas, pequenas y que suben despacio (como llamas o brasas), no una nube. */
    private static void spawn(Level level, GrimoireType type, double x, double y, double z,
                              double rightX, double rightZ, int tick, boolean open) {
        RandomSource r = level.random;
        // Con el libro cerrado el aura es todavia mas tenue
        if (r.nextDouble() > (open ? 0.7D : 0.2D)) return;

        double lateral = (r.nextDouble() - 0.5D) * (open ? 0.55D : 0.2D);
        double px = x + rightX * lateral;
        double pz = z + rightZ * lateral;
        double py = y + (open ? 0.26D : 0.1D);
        double sway = (r.nextDouble() - 0.5D) * 0.006D;
        double a = tick * 0.3D;

        switch (type) {
            case ONE_LEAF -> { // Fuego morado
                level.addParticle(new DustColorTransitionOptions(
                        new Vector3f(0.70F, 0.20F, 1.0F), new Vector3f(0.20F, 0.0F, 0.40F), 0.7F),
                        px, py, pz, sway, 0.035D, sway);
                if (r.nextInt(5) == 0) {
                    level.addParticle(ParticleTypes.DRAGON_BREATH, px, py, pz, 0.0D, 0.015D, 0.0D);
                }
                if (r.nextInt(8) == 0) {
                    level.addParticle(ParticleTypes.WITCH, px, py, pz, 0.0D, 0.01D, 0.0D);
                }
            }
            case TWO_LEAF -> { // Tierra
                level.addParticle(new DustParticleOptions(new Vector3f(0.55F, 0.35F, 0.15F), 0.7F),
                        px, py, pz, sway, 0.025D, sway);
                if (r.nextInt(6) == 0) {
                    level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST,
                            Blocks.DIRT.defaultBlockState()), px, py, pz, 0.0D, 0.0D, 0.0D);
                }
            }
            case THREE_LEAF -> { // Agua
                level.addParticle(new DustParticleOptions(new Vector3f(0.25F, 0.60F, 1.0F), 0.7F),
                        px, py, pz, sway, 0.025D, sway);
                if (r.nextInt(6) == 0) {
                    level.addParticle(ParticleTypes.DRIPPING_WATER, px, py - 0.1D, pz, 0.0D, 0.0D, 0.0D);
                }
            }
            case FOUR_LEAF -> { // Viento
                level.addParticle(new DustParticleOptions(new Vector3f(0.30F, 0.90F, 0.45F), 0.7F),
                        px, py, pz, sway, 0.03D, sway);
                if (r.nextInt(4) == 0) {
                    level.addParticle(ParticleTypes.CLOUD, px, py, pz,
                            Math.cos(a) * 0.012D, 0.012D, Math.sin(a) * 0.012D);
                }
            }
            case FIVE_LEAF -> { // Antimagia: rojo y negro
                level.addParticle(new DustParticleOptions(new Vector3f(0.02F, 0.0F, 0.02F), 0.9F),
                        px, py, pz, sway, 0.03D, sway);
                if (r.nextInt(2) == 0) {
                    level.addParticle(new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.1F), 0.6F),
                            px, py, pz, sway, 0.035D, sway);
                }
                if (r.nextInt(8) == 0) {
                    level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0.0D, 0.02D, 0.0D);
                }
                if (r.nextInt(12) == 0) {
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, px, py, pz, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }
}
