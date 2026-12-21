package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.block.AltarBlockEntity;
import com.blackclover.block.CloverChestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BlackCloverMod.MODID);

    public static final RegistryObject<BlockEntityType<AltarBlockEntity>> ALTAR = BLOCK_ENTITIES.register("altar",
            () -> BlockEntityType.Builder.of(AltarBlockEntity::new, ModBlocks.ALTAR.get()).build(null));

    public static final RegistryObject<BlockEntityType<CloverChestBlockEntity>> CLOVER_CHEST = BLOCK_ENTITIES.register(
            "clover_chest", () -> BlockEntityType.Builder.of(CloverChestBlockEntity::new,
                    ModBlocks.CLOVER_CHESTS.stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
}
