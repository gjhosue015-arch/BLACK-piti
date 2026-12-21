package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.block.AltarBlock;
import com.blackclover.block.CloverChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BlackCloverMod.MODID);

    public static final RegistryObject<Block> ALTAR = BLOCKS.register("grimoire_awakening_altar", AltarBlock::new);

    /** Indice 0 = cofre de 1 hoja ... indice 4 = cofre de 5 hojas. */
    public static final List<RegistryObject<Block>> CLOVER_CHESTS = new ArrayList<>();

    static {
        for (int t = 1; t <= 5; t++) {
            final int tier = t;
            CLOVER_CHESTS.add(BLOCKS.register("clover_chest_" + t, () -> new CloverChestBlock(tier)));
        }
    }

    public static Block chest(int tier) {
        return CLOVER_CHESTS.get(tier - 1).get();
    }
}
