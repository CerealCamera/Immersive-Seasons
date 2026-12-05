package net.cerealcamera.immersive_seasons.fabric;

import net.cerealcamera.immersive_seasons.Command;
import net.cerealcamera.immersive_seasons.ImmersiveSeasons;
import net.cerealcamera.immersive_seasons.ImmersiveSeasonsEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class Entrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        ImmersiveSeasons.init();

        ServerLevelEvents.LOAD.register((_, level) -> ImmersiveSeasonsEvents.onLevelLoad(level));
        ServerLevelEvents.UNLOAD.register((_, level) -> ImmersiveSeasonsEvents.onLevelUnload(level));
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, _) -> ImmersiveSeasonsEvents.onChunkLoad(level, chunk));
        ServerChunkEvents.CHUNK_UNLOAD.register(ImmersiveSeasonsEvents::onChunkUnload);
        ServerTickEvents.START_LEVEL_TICK.register(ImmersiveSeasonsEvents::onWorldTick);

        CommandRegistrationCallback.EVENT.register((dispatcher, _1, _2) -> Command.register(dispatcher));
    }
}
