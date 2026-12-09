package net.cerealcamera.immersive_seasons;

import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class ChunkMap {
    private static final ArrayList<ChunkPos> loadedChunks = new ArrayList<>();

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
