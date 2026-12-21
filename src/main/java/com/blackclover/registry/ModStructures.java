package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.world.CloverRuinPiece;
import com.blackclover.world.CloverRuinStructure;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, BlackCloverMod.MODID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, BlackCloverMod.MODID);

    public static final RegistryObject<StructureType<CloverRuinStructure>> CLOVER_RUIN =
            STRUCTURE_TYPES.register("clover_ruin", () -> typed(CloverRuinStructure.CODEC));

    public static final RegistryObject<StructurePieceType> CLOVER_RUIN_PIECE =
            STRUCTURE_PIECES.register("clover_ruin_piece",
                    () -> (StructurePieceType.ContextlessType) CloverRuinPiece::new);

    private static <S extends Structure> StructureType<S> typed(Codec<S> codec) {
        return () -> codec;
    }
}
