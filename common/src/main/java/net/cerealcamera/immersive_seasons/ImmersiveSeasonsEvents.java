package net.cerealcamera.immersive_seasons;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ImmersiveSeasonsEvents {

    public static void onLevelLoad(ServerLevel level) {
        if (Logic.isDimensionBlacklisted(level)) return;
        new DimensionManager(level);
    }

    public static void onLevelUnload(ServerLevel level) {
        if (Logic.isDimensionBlacklisted(level)) return;
        DimensionManager.remove(level);
    }

    public static void onChunkLoad(ServerLevel level, ChunkAccess chunk) {
        if (Logic.isDimensionBlacklisted(level)) return;
        DimensionManager.get(level).onChunkLoad(level, chunk);
    }

    public static void onChunkUnload(ServerLevel level, ChunkAccess chunk) {
        if (Logic.isDimensionBlacklisted(level)) return;
        DimensionManager.get(level).onChunkUnload(level, chunk);
    }

    public static void onWorldTick(ServerLevel level) {
        if (Logic.isDimensionBlacklisted(level)) return;
        DimensionManager.get(level).onLevelTick(level);
    }
}
