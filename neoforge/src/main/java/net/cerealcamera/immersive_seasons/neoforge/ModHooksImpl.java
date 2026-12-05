package net.cerealcamera.immersive_seasons.neoforge;

import net.neoforged.fml.ModList;

public class ModHooksImpl {
    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
