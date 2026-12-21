package com.blackclover.client;

import com.blackclover.GrimoireItem;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Datos compartidos por los renders del grimorio y su aura. */
public final class GrimoireFloat {
    /** Libro cerrado flotando: distancia a la izquierda y altura respecto a los hombros. */
    public static final float SIDE = 0.6F;
    public static final float HEIGHT = -0.35F;
    /** Libro abierto en la mano: distancia al frente y altura respecto a los hombros. */
    public static final float FRONT_DIST = 0.62F;
    public static final float FRONT_HEIGHT = -0.25F;
    /** Altura de los hombros sobre los pies. */
    public static final double SHOULDER_Y = 1.5D;

    private GrimoireFloat() {}

    public static float bob(float ticks) {
        return Mth.sin(ticks * 0.1F) * 0.05F;
    }

    /** Primer grimorio del inventario que NO esta en la mano principal (flota cerrado al lado). */
    public static ItemStack find(Player player) {
        ItemStack held = player.getMainHandItem();
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof GrimoireItem && stack != held) {
                return stack;
            }
        }
        if (player.getOffhandItem().getItem() instanceof GrimoireItem) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }
}
