package com.blackclover.world;

import com.blackclover.BlackCloverMod;
import com.blackclover.block.CloverChestBlock;
import com.blackclover.registry.ModBlocks;
import com.blackclover.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Ruina negra de trebol (nivel 1 a 5): plataforma circular de piedra oscura con espigas radiales, pilares con linternas,
 * acentos de color por nivel, pedestal con pararrayos de cobre y, en el centro, el Cofre de Treboles del nivel.
 * Los niveles altos son mas grandes y llevan torres adicionales.
 */
public class CloverRuinPiece extends StructurePiece {
    private final int tier;
    private final BlockPos origin;

    public CloverRuinPiece(int tier, BlockPos origin) {
        super(ModStructures.CLOVER_RUIN_PIECE.get(), 0, boundsFor(tier, origin));
        this.tier = tier;
        this.origin = origin;
    }

    public CloverRuinPiece(CompoundTag tag) {
        super(ModStructures.CLOVER_RUIN_PIECE.get(), tag);
        this.tier = tag.getInt("Tier");
        this.origin = new BlockPos(tag.getInt("OriginX"), tag.getInt("OriginY"), tag.getInt("OriginZ"));
    }

    public static int radius(int tier) {
        return 7 + tier;
    }

    private static BoundingBox boundsFor(int tier, BlockPos origin) {
        int r = radius(tier) + 1;
        return new BoundingBox(origin.getX() - r, origin.getY() - 16, origin.getZ() - r,
                origin.getX() + r, origin.getY() + 20, origin.getZ() + r);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Tier", tier);
        tag.putInt("OriginX", origin.getX());
        tag.putInt("OriginY", origin.getY());
        tag.putInt("OriginZ", origin.getZ());
    }

    private static BlockState accent(int tier) {
        return switch (tier) {
            case 1 -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
            case 2 -> Blocks.GILDED_BLACKSTONE.defaultBlockState();
            case 3 -> Blocks.LAPIS_BLOCK.defaultBlockState();
            case 4 -> Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
            default -> Blocks.RED_NETHER_BRICKS.defaultBlockState();
        };
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        if (box.isInside(x, y, z)) {
            level.setBlock(new BlockPos(x, y, z), state, 2);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int radius = radius(tier);
        int y0 = origin.getY() - 1;
        int ox = origin.getX();
        int oz = origin.getZ();
        BlockState accent = accent(tier);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // ---- 1) Cimientos, despeje y suelo de la plataforma ----
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > radius + 0.4D) continue;
                int x = ox + dx;
                int z = oz + dz;
                if (!box.isInside(x, y0, z)) continue;

                for (int y = y0 - 1; y >= y0 - 14; y--) {
                    pos.set(x, y, z);
                    BlockState below = level.getBlockState(pos);
                    boolean empty = below.isAir() || !below.getFluidState().isEmpty() || below.canBeReplaced();
                    if (!empty) break;
                    level.setBlock(pos, Blocks.BLACKSTONE.defaultBlockState(), 2);
                }
                for (int y = y0 + 1; y <= y0 + 16; y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                level.setBlock(pos.set(x, y0, z), floorBlock(dx, dz, r, radius, accent, random), 2);
            }
        }

        // ---- 2) Pedestal central con pararrayos de cobre ----
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockState block = (dx == 0 && dz == 0)
                        ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
                        : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                set(level, box, ox + dx, y0 + 1, oz + dz, block);
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                set(level, box, ox + sx, y0 + 2, oz + sz, Blocks.LIGHTNING_ROD.defaultBlockState());
            }
        }

        // ---- 3) Pilares con acento y linterna ----
        int pillars = Math.min(8, 4 + tier);
        for (int i = 0; i < pillars; i++) {
            double a = (i + 0.5D) * Math.PI * 2.0D / pillars;
            int px = ox + (int) Math.round(Math.cos(a) * (radius - 2));
            int pz = oz + (int) Math.round(Math.sin(a) * (radius - 2));
            int height = 4 + tier + (i % 2);
            for (int y = 1; y <= height; y++) {
                set(level, box, px, y0 + y, pz, y % 3 == 0
                        ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
                        : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
            set(level, box, px, y0 + height + 1, pz, accent);
            set(level, box, px, y0 + height + 2, pz, Blocks.SOUL_LANTERN.defaultBlockState());
        }

        // ---- 4) Torres en las diagonales (nivel 3 en adelante) ----
        if (tier >= 3) {
            int height = 7 + tier * 2;
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sz = -1; sz <= 1; sz += 2) {
                    int tx = ox + sx * (radius - 1);
                    int tz = oz + sz * (radius - 1);
                    for (int y = 1; y <= height; y++) {
                        BlockState block = y > height - 3
                                ? Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState()
                                : (y % 4 == 0 ? accent : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                        set(level, box, tx, y0 + y, tz, block);
                    }
                    set(level, box, tx, y0 + height + 1, tz, Blocks.END_ROD.defaultBlockState());
                }
            }
        }

        // ---- 5) Cofre de Treboles con su tabla de loot ----
        BlockPos chestPos = new BlockPos(ox, y0 + 2, oz);
        if (box.isInside(chestPos)) {
            BlockState chest = ModBlocks.chest(tier).defaultBlockState().setValue(CloverChestBlock.FACING, Direction.SOUTH);
            level.setBlock(chestPos, chest, 2);
            RandomizableContainerBlockEntity.setLootTable(level, random, chestPos,
                    new ResourceLocation(BlackCloverMod.MODID, "chests/clover_" + tier));
        }
    }

    private BlockState floorBlock(int dx, int dz, double r, int radius, BlockState accent, RandomSource random) {
        if (r <= 1.6D) {
            return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        }
        if (r >= radius - 1.2D) {
            return ((dx + dz) & 1) == 0 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : accent;
        }
        if (r >= 2.6D && r <= 3.6D) {
            return accent;
        }
        double angle = Math.atan2(dz, dx);
        if (r > 3.6D && Math.abs(Math.sin(angle * 4.0D)) < 0.11D) {
            return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        }
        int roll = random.nextInt(10);
        if (roll == 0) return Blocks.BLACKSTONE.defaultBlockState();
        if (roll <= 2) return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    }
}
