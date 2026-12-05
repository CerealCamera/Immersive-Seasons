package net.cerealcamera.immersive_seasons.fabric;

import net.fabricmc.loader.api.FabricLoader;

public class ModHooksImpl {
    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
