package net.cerealcamera.immersive_seasons;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class DeferredQueue {

    /** Queue for chunks to be processed in the current tick. */
    private final ArrayList<ChunkPos> queue = new ArrayList<>();

    private double lastProcessChance;
    private double lastColdProcessChance;

    public DeferredQueue(SeasonalLogic seasonalLogic) {
        this.resetValues(seasonalLogic);
    }

    public Queue tick(ServerLevel level, SeasonalLogic seasonalLogic, ChunkMap chunkMap, Queue queue) {
        if (seasonalLogic.shouldRecalculate(lastProcessChance, lastColdProcessChance)) {
            for (ChunkPos pos : chunkMap.getChunks()) {
                if ((!level.isPositionEntityTicking(pos.getWorldPosition()) || level.getChunkSource().chunkMap.getPlayersCloseForSpawning(pos).isEmpty()) || Configuration.data.recalculateLoadedChunks)
                    this.tryAdd(pos);
            }
            this.resetValues(seasonalLogic);
        }

        if (!this.queue.isEmpty()) {
            for (int i = 0; i < Math.min(this.queue.size(), Configuration.data.maxUnsimulatedChunksToUpdatePerTick); i++) {
                queue.tryAdd(this.pop(), false);
            }
        }

        return queue;
    }

    public void resetValues(SeasonalLogic seasonalLogic) {
        lastProcessChance = seasonalLogic.getProcessChance(false);
        lastColdProcessChance = seasonalLogic.getProcessChance(true);
    }

    /** Adds a chunk to the queue if it isn't in it already. */
    private void tryAdd(ChunkPos chunkPos) {
        if (!queue.contains(chunkPos)) {
            this.queue.add(chunkPos);
        }
    }

    /** Removes the element at the front of the queue and returns it. */
    private ChunkPos pop() {
        return this.queue.removeFirst();
    }

    /** Removes a specific chunk from the queue. */
    public void remove(ChunkPos chunkPos) {
        this.queue.remove(chunkPos);
    }

    /** Clears all items in the queue. */
    public void clear() {
        this.queue.clear();
    }
}
