package com.blackclover;

import net.minecraft.world.item.Rarity;

public enum GrimoireType {
    ONE_LEAF("grimoire_1_leaf", 1, Rarity.UNCOMMON, 0.65F, 0.20F, 1.00F),   // Fuego morado (personalizado)
    TWO_LEAF("grimoire_2_leaf", 2, Rarity.UNCOMMON, 0.90F, 0.60F, 0.20F),   // Tierra
    THREE_LEAF("grimoire_3_leaf", 3, Rarity.RARE, 0.25F, 0.60F, 1.00F),     // Agua
    FOUR_LEAF("grimoire_4_leaf", 4, Rarity.EPIC, 0.30F, 1.00F, 0.50F),      // Viento
    FIVE_LEAF("grimoire_5_leaf", 5, Rarity.EPIC, 0.95F, 0.95F, 1.00F);      // Antimagia

    public final String id;
    public final int leaves;
    public final Rarity rarity;
    /** Color del aura y del circulo magico. */
    public final float r, g, b;

    GrimoireType(String id, int leaves, Rarity rarity, float r, float g, float b) {
        this.id = id;
        this.leaves = leaves;
        this.rarity = rarity;
        this.r = r;
        this.g = g;
        this.b = b;
    }
}
