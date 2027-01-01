package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.mixin.ChunkMapAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class ChunkMap {
    private final ArrayList<ChunkPos> loadedChunks = new ArrayList<>();

    public ChunkMap(ServerLevel level) {
        this.clear();

        ChunkMapAccessor chunkMap = (ChunkMapAccessor) level.getChunkSource().chunkMap;
        for (ChunkHolder chunk : chunkMap.is$getChunks().values()) {
            this.tryAdd(chunk.getPos());
        }
    }

    public void tryAdd(ChunkPos chunkPos) {
        if (!this.loadedChunks.contains(chunkPos))
            this.loadedChunks.add(chunkPos);
    }

    public void remove(ChunkPos chunkPos) {
        this.loadedChunks.remove(chunkPos);
    }

    public ArrayList<ChunkPos> getChunks() {
        return this.loadedChunks;
    }

    public void clear() {
        this.loadedChunks.clear();
    }
}
