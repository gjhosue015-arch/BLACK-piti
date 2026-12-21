package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.CloverTokenItem;
import com.blackclover.DarkElfArmorItem;
import com.blackclover.GrimoireItem;
import com.blackclover.GrimoireType;
import com.blackclover.RaceBookItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BlackCloverMod.MODID);

    /** Acceso por tipo (lo usa el sorteo del altar). Debe declararse ANTES de registrar los grimorios. */
    public static final Map<GrimoireType, RegistryObject<Item>> GRIMOIRES = new EnumMap<>(GrimoireType.class);

    // Grimorios
    public static final RegistryObject<Item> GRIMOIRE_1_LEAF = grimoire(GrimoireType.ONE_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_2_LEAF = grimoire(GrimoireType.TWO_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_3_LEAF = grimoire(GrimoireType.THREE_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_4_LEAF = grimoire(GrimoireType.FOUR_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_5_LEAF = grimoire(GrimoireType.FIVE_LEAF);

    // Libro para elegir raza
    public static final RegistryObject<Item> RACE_BOOK = ITEMS.register("race_book", RaceBookItem::new);

    // Armadura del elfo oscuro (sin casco)
    public static final RegistryObject<Item> DARK_ELF_CHESTPLATE = ITEMS.register("dark_elf_chestplate",
            () -> new DarkElfArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<Item> DARK_ELF_LEGGINGS = ITEMS.register("dark_elf_leggings",
            () -> new DarkElfArmorItem(ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<Item> DARK_ELF_BOOTS = ITEMS.register("dark_elf_boots",
            () -> new DarkElfArmorItem(ArmorItem.Type.BOOTS));

    // Altar de despertar, Clover Token y cofres de treboles
    public static final RegistryObject<Item> ALTAR = ITEMS.register("grimoire_awakening_altar",
            () -> new BlockItem(ModBlocks.ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLOVER_TOKEN = ITEMS.register("clover_token", CloverTokenItem::new);

    static {
        for (int t = 1; t <= 5; t++) {
            final int tier = t;
            ITEMS.register("clover_chest_" + t, () -> new BlockItem(ModBlocks.chest(tier), new Item.Properties()));
        }
    }

    private static RegistryObject<Item> grimoire(GrimoireType type) {
        RegistryObject<Item> object = ITEMS.register(type.id, () -> new GrimoireItem(type));
        GRIMOIRES.put(type, object);
        return object;
    }
}
