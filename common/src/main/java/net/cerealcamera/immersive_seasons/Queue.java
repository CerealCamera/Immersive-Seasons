package net.cerealcamera.immersive_seasons;

import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class Queue {

    /** Queue for chunks to be processed in the current tick. */
    private final ArrayList<ChunkPos> currentTickChunks = new ArrayList<>();

    /** Queue for chunks to be processed in the next tick. */
    private final ArrayList<ChunkPos> nextTickChunks = new ArrayList<>();

    public Queue(ChunkMap chunkMap) {
        this.addAll(chunkMap);
    }

    /** Adds a chunk to the queue if it isn't in it already. */
    public void tryAdd(ChunkPos chunkPos, boolean currentTick) {
        if (!this.currentTickChunks.contains(chunkPos) && !this.nextTickChunks.contains(chunkPos)) {
            this.add(chunkPos, currentTick);
        }
    }

    /** Immediately adds an entry to the queue. */
    public void add(ChunkPos chunkPos, boolean currentTick) {
        if (currentTick) this.currentTickChunks.add(chunkPos);
        else this.nextTickChunks.add(chunkPos);
    }

    /** Returns the size of the current-tick queue. */
    public int size() {
        return this.currentTickChunks.size();
    }

    /** Returns true if the current-tick queue is empty. */
    public boolean isEmpty() {
        return this.currentTickChunks.isEmpty();
    }

    /** Removes the element at the front of the current-tick queue and returns it. */
    public ChunkPos pop() {
        return this.currentTickChunks.removeFirst();
    }

    /** Removes a specific chunk from the queue. */
    public void remove(ChunkPos chunkPos) {
        this.currentTickChunks.remove(chunkPos);
        this.nextTickChunks.remove(chunkPos);
    }

    /** Shuffles items from the next-tick queue to the end of the current-tick queue. */
    public void shuffle() {
        this.currentTickChunks.addAll(nextTickChunks);
        this.nextTickChunks.clear();
    }

    /** Clears all items in both the current-tick and next-tick queues. */
    public void clear() {
        this.currentTickChunks.clear();
        this.nextTickChunks.clear();
    }

    /** Adds all visible chunks to the queue. */
    public void addAll(ChunkMap chunkMap) {
        for (ChunkPos pos : chunkMap.getChunks()) {
            this.tryAdd(pos, false);
        }
    }
}
