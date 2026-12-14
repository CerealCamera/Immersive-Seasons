package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.cerealcamera.immersive_seasons.mixin.MinecraftServerInvoker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import sereneseasons.api.season.Season;

public class ImmersiveSeasonsEvents {
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    public static void onLevelLoad(ServerLevel level) {
        if (SERENE_SEASONS) {
            SeasonalLogic.init(level);
            DeferredQueue.resetValues();
            DeferredQueue.clear();
        }

        // After SeasonalLogic has initialized to avoid NPE
        ChunkMap.init(level);
        Queue.addAll(level);
    }

    public static void onLevelUnload() {
        Queue.clear();
        DeferredQueue.clear();
        ChunkMap.clear();
    }

    public static void onChunkLoad(ServerLevel level, ChunkAccess chunk) {
       if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

       ChunkPos pos = chunk.getPos();

       Queue.tryAdd(pos, false);
       ChunkMap.tryAdd(pos);
    }

    public static void onChunkUnload(ServerLevel level, ChunkAccess chunk) {
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        ChunkPos pos = chunk.getPos();

        Queue.remove(pos);
        DeferredQueue.remove(pos);
        ChunkMap.remove(pos);
    }

    public static void onWorldTick(ServerLevel level) {
        MinecraftServerInvoker server = (MinecraftServerInvoker) level.getServer();
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        if (SERENE_SEASONS) {
            SeasonalLogic.tick(level);
            DeferredQueue.tick(level);
        }

        if (Queue.isEmpty()) {
            Queue.shuffle();
            return;
        }

        for (int i = 0; i < Math.min(Queue.size(), Configuration.data.maxChunksToProcessPerTick); i++) {
            ChunkPos chunkPos = Queue.pop();

            // Check that not only the chunk is loaded, but its neighbors too. This is because, when sending block
            // updates that cross a chunk boundary, it will block until that chunk is loaded, which will cause
            // immense delay. The advantage of doing it all in a massive if-statement is that we immediately break if
            // one of the chunks isn't loaded, instead of waiting to check them all.
            if (!level.hasChunk(chunkPos.x(), chunkPos.z())
                    || !level.hasChunk(chunkPos.x() - 1, chunkPos.z() - 1)
                    || !level.hasChunk(chunkPos.x() + 1, chunkPos.z() - 1)
                    || !level.hasChunk(chunkPos.x() - 1, chunkPos.z() + 1)
                    || !level.hasChunk(chunkPos.x() + 1, chunkPos.z() + 1))
            {
                Queue.add(chunkPos, false);
                i--;
                continue;
            }

            Logic.processChunk(level, chunkPos);

            // Stop if there's no time left, and we've processed the minimum number of chunks.
            if (!server.is$hasTimeRemaining() && i >= Configuration.data.minChunksToProcessPerTick)
                break;
        }
    }

    public static void onSeasonChange(ServerLevel level, Season.SubSeason prevSeason, Season.SubSeason newSeason) {
        if (prevSeason != SereneSeasonsHook.getPrevSeason(newSeason)) {
            SeasonalLogic.setApproximateSeasonalTicks(level);
            Queue.addAll(level);
        } else if (newSeason == Season.SubSeason.EARLY_SPRING || newSeason == Season.SubSeason.EARLY_WINTER) {
            SeasonalLogic.flipSeasonalTicks(false);
        } else if (newSeason == Season.SubSeason.MID_SPRING || newSeason == Season.SubSeason.LATE_AUTUMN) {
            SeasonalLogic.flipSeasonalTicks(true);
        }
    }
}
