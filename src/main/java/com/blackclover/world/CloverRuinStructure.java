package com.blackclover.world;

import com.blackclover.registry.ModStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** Estructura negra de trebol. El nivel (1 a 5) viene del JSON de cada estructura. */
public class CloverRuinStructure extends Structure {
    public static final Codec<CloverRuinStructure> CODEC = RecordCodecBuilder.<CloverRuinStructure>mapCodec(instance ->
            instance.group(
                    settingsCodec(instance),
                    Codec.intRange(1, 5).fieldOf("tier").forGetter(structure -> structure.tier)
            ).apply(instance, CloverRuinStructure::new)).codec();

    private final int tier;

    public CloverRuinStructure(StructureSettings settings, int tier) {
        super(settings);
        this.tier = tier;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int y = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());

        // No se genera sobre agua ni lava
        NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        BlockState ground = column.getBlock(y - 1);
        if (!ground.getFluidState().isEmpty()) {
            return Optional.empty();
        }

        BlockPos origin = new BlockPos(x, y, z);
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG,
                builder -> builder.addPiece(new CloverRuinPiece(tier, origin)));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CLOVER_RUIN.get();
    }
}
