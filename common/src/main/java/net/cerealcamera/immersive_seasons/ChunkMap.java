package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.mixin.ChunkMapAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class ChunkMap {
    private static final ArrayList<ChunkPos> loadedChunks = new ArrayList<>();

    public static void init(ServerLevel level) {
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        ChunkMap.clear();

        ChunkMapAccessor chunkMap = (ChunkMapAccessor) level.getChunkSource().chunkMap;
        for (ChunkHolder chunk : chunkMap.is$getChunks().values()) {
            ChunkMap.tryAdd(chunk.getPos());
        }
    }

    public static void tryAdd(ChunkPos chunkPos) {
        if (!loadedChunks.contains(chunkPos))
            loadedChunks.add(chunkPos);
    }

    public static void remove(ChunkPos chunkPos) {
        loadedChunks.remove(chunkPos);
    }

    public static ArrayList<ChunkPos> getChunks() {
        return loadedChunks;
    }

    public static void clear() {
        loadedChunks.clear();
    }
}
