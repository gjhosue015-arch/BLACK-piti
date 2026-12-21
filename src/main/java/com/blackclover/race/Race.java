package com.blackclover.race;

import com.blackclover.BlackCloverMod;
import com.blackclover.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public enum Race {
    HUMAN("human"),
    DARK_ELF("dark_elf");

    public final String id;

    Race(String id) {
        this.id = id;
    }

    public String translationKey() {
        return "race." + BlackCloverMod.MODID + "." + id;
    }

    @Nullable
    public static Race fromId(String id) {
        for (Race r : values()) {
            if (r.id.equals(id)) return r;
        }
        return null;
    }

    /** Se ejecuta al elegir la raza. El elfo oscuro recibe su armadura. */
    public void applyBenefits(ServerPlayer player) {
        if (this == DARK_ELF) {
            giveOrEquip(player, EquipmentSlot.CHEST, new ItemStack(ModItems.DARK_ELF_CHESTPLATE.get()));
            giveOrEquip(player, EquipmentSlot.LEGS, new ItemStack(ModItems.DARK_ELF_LEGGINGS.get()));
            giveOrEquip(player, EquipmentSlot.FEET, new ItemStack(ModItems.DARK_ELF_BOOTS.get()));
        }
    }

    private static void giveOrEquip(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, stack);
        } else {
            player.addItem(stack);
        }
    }
}
