package com.chunkbiome.command;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.mutable.MutableInt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class BiomeChunkEditor {
    private BiomeChunkEditor() {
    }

    public static int setBiome(ServerLevel level, ChunkPos chunkPos, Holder<Biome> biome) {
        List<ChunkAccess> chunks = new ArrayList<>();
        LevelChunk chunk = level.getChunk(chunkPos.x(), chunkPos.z());
        chunks.add(chunk);
        BoundingBox box = chunkBox(level, chunkPos);
        MutableInt changed = new MutableInt();
        BiomeResolver resolver = (qx, qy, qz, sampler) -> {
            if (box.isInside(QuartPos.toBlock(qx), QuartPos.toBlock(qy), QuartPos.toBlock(qz))) {
                changed.increment();
                return biome;
            }
            return chunk.getNoiseBiome(qx, qy, qz);
        };
        apply(level, chunk, resolver, changed);
        resend(level, chunks);
        return changed.getValue();
    }

    public static int resetBiome(ServerLevel level, ChunkPos chunkPos) {
        List<ChunkAccess> chunks = new ArrayList<>();
        LevelChunk chunk = level.getChunk(chunkPos.x(), chunkPos.z());
        chunks.add(chunk);
        BoundingBox box = chunkBox(level, chunkPos);

        // Recompute every biome cell from the world generator's noise biome source,
        // which is deterministic for the world seed (randomState sampler).
        BiomeSource biomeSource = level.getChunkSource().getGenerator().getBiomeSource();
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();

        MutableInt changed = new MutableInt();
        BiomeResolver resolver = (qx, qy, qz, ignored) -> {
            if (box.isInside(QuartPos.toBlock(qx), QuartPos.toBlock(qy), QuartPos.toBlock(qz))) {
                changed.increment();
                return biomeSource.getNoiseBiome(QuartPos.toBlock(qx), QuartPos.toBlock(qy), QuartPos.toBlock(qz), sampler);
            }
            return chunk.getNoiseBiome(qx, qy, qz);
        };
        apply(level, chunk, resolver, changed);
        resend(level, chunks);
        return changed.getValue();
    }

    private static void apply(ServerLevel level, LevelChunk chunk, BiomeResolver resolver, MutableInt changed) {
        chunk.fillBiomesFromNoise(resolver, level.getChunkSource().randomState().sampler());
        chunk.markUnsaved();
    }

    private static void resend(ServerLevel level, List<ChunkAccess> chunks) {
        level.getChunkSource().chunkMap.resendBiomesForChunks(chunks);
    }

    private static BoundingBox chunkBox(ServerLevel level, ChunkPos pos) {
        return BoundingBox.fromCorners(
                new BlockPos(pos.getMinBlockX(), level.getMinY(), pos.getMinBlockZ()),
                new BlockPos(pos.getMaxBlockX(), level.getMaxY() - 1, pos.getMaxBlockZ()));
    }

    public static List<ChunkPos> aroundPlayer(ServerPlayer player, int chunkRadius) {
        return ChunkPos.rangeClosed(ChunkPos.containing(player.blockPosition()), chunkRadius).toList();
    }
}
