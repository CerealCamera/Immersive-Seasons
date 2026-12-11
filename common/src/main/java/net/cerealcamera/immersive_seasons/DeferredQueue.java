package net.cerealcamera.immersive_seasons;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class DeferredQueue {

    /** Queue for chunks to be processed in the current tick. */
    private static final ArrayList<ChunkPos> queue = new ArrayList<>();

    private static double lastProcessChance;
    private static double lastColdProcessChance;

    public static void tick(ServerLevel level) {
        if (SeasonalLogic.shouldRecalculate(lastProcessChance, lastColdProcessChance)) {
            for (ChunkPos pos : ChunkMap.getChunks()) {
                if ((!level.isPositionEntityTicking(pos.getWorldPosition()) || !level.getChunkSource().chunkMap.getDistanceManager().hasPlayersNearby(pos.toLong())) || Configuration.data.recalculateLoadedChunks)
                    DeferredQueue.tryAdd(pos);
            }
            resetValues();
        }

        if (!isEmpty()) {
            for (int i = 0; i < Math.min(size(), Configuration.data.maxUnsimulatedChunksToUpdatePerTick); i++) {
                Queue.tryAdd(pop(), false);
            }
        }
    }

    public static void resetValues() {
        lastProcessChance = SeasonalLogic.getProcessChance(false);
        lastColdProcessChance = SeasonalLogic.getProcessChance(true);
    }

    /** Adds a chunk to the queue if it isn't in it already. */
    public static void tryAdd(ChunkPos chunkPos) {
        if (!queue.contains(chunkPos)) {
            add(chunkPos);
        }
    }

    /** Immediately adds an entry to the queue. */
    public static void add(ChunkPos chunkPos) {
        queue.add(chunkPos);
    }

    /** Returns the size of the queue. */
    public static int size() {
        return queue.size();
    }

    /** Returns true if the queue is empty. */
    public static boolean isEmpty() {
        return queue.isEmpty();
    }

    /** Removes the element at the front of the queue and returns it. */
    public static ChunkPos pop() {
        return queue.removeFirst();
    }

    /** Removes a specific chunk from the queue. */
    public static void remove(ChunkPos chunkPos) {
        queue.remove(chunkPos);
    }

    /** Clears all items in the queue. */
    public static void clear() {
        queue.clear();
    }
}
