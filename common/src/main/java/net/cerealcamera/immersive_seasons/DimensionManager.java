package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.cerealcamera.immersive_seasons.mixin.MinecraftServerInvoker;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import sereneseasons.api.season.Season;

import java.util.HashMap;

public class DimensionManager {
    private static final HashMap<ResourceKey<Level>, DimensionManager> dimensions = new HashMap<>();
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    public Queue queue;

    private SeasonalLogic seasonalLogic;
    private DeferredQueue deferredQueue;
    private final ChunkMap chunkMap;

    public DimensionManager(ServerLevel level) {
        if (SERENE_SEASONS) {
            this.seasonalLogic = new SeasonalLogic(level);
            this.deferredQueue = new DeferredQueue(this.seasonalLogic);
        }

        // After SeasonalLogic has initialized to avoid NPE
        this.chunkMap = new ChunkMap(level);
        this.queue = new Queue(this.chunkMap);

        dimensions.put(level.dimension(), this);
    }

    public static DimensionManager getOrCreate(ServerLevel level) {
        DimensionManager manager = dimensions.get(level.dimension());
        if (manager == null)
            manager = new DimensionManager(level);
        return manager;
    }

    public static void replace(ServerLevel level, DimensionManager manager) {
        dimensions.replace(level.dimension(), manager);
    }

    public static void remove(ServerLevel level) {
        dimensions.remove(level.dimension());
    }

    public SeasonalLogic getSeasonalLogic() {
        return this.seasonalLogic;
    }

    public void onChunkLoad(ServerLevel level, ChunkAccess chunk) {
        if (Logic.isDimensionBlacklisted(level)) return;

        ChunkPos pos = chunk.getPos();

        this.queue.tryAdd(pos, false);
        this.chunkMap.tryAdd(pos);
    }

    public void onChunkUnload(ServerLevel level, ChunkAccess chunk) {
        if (Logic.isDimensionBlacklisted(level)) return;

        ChunkPos pos = chunk.getPos();

        this.queue.remove(pos);
        this.deferredQueue.remove(pos);
        this.chunkMap.remove(pos);
    }

    public void onLevelTick(ServerLevel level) {
        if (Logic.isDimensionBlacklisted(level)) return;

        if (SERENE_SEASONS) {
            this.seasonalLogic.tick(level);
            this.queue = this.deferredQueue.tick(level, this.seasonalLogic, this.chunkMap, this.queue);
        }

        if (this.queue.isEmpty()) {
            this.queue.shuffle();
            return;
        }

        MinecraftServerInvoker server = (MinecraftServerInvoker) level.getServer();
        for (int i = 0; i < Math.min(this.queue.size(), Configuration.data.maxChunksToProcessPerTick); i++) {
            ChunkPos chunkPos = this.queue.pop();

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
                this.queue.add(chunkPos, false);
                i--;
                continue;
            }

            Logic.processChunk(level, chunkPos);

            // Stop if there's no time left, and we've processed the minimum number of chunks.
            if (!server.is$hasTimeRemaining() && i >= Configuration.data.minChunksToProcessPerTick || this.queue.isEmpty()) {
                break;
            }
        }
    }

    public void onSeasonChange(ServerLevel level, Season.SubSeason prevSeason, Season.SubSeason newSeason) {
        if (prevSeason != SereneSeasonsHook.getPrevSeason(newSeason)) {
            this.seasonalLogic.setApproximateSeasonalTicks(level);
            this.queue.addAll(this.chunkMap);
        } else if (newSeason == Season.SubSeason.EARLY_SPRING || newSeason == Season.SubSeason.EARLY_WINTER) {
            this.seasonalLogic.flipSeasonalTicks(false);
        } else if (newSeason == Season.SubSeason.MID_SPRING || newSeason == Season.SubSeason.LATE_AUTUMN) {
            this.seasonalLogic.flipSeasonalTicks(true);
        }
    }

    public void addAll() {
        this.queue.clear();
        if (SERENE_SEASONS) {
            this.deferredQueue.resetValues(this.seasonalLogic);
            this.deferredQueue.clear();
        }

        for (ChunkPos pos : this.chunkMap.getChunks()) {
            this.queue.tryAdd(pos, false);
        }
    }
}
