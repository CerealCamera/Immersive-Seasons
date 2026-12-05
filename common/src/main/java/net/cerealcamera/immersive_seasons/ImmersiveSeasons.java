package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ImmersiveSeasons {
    public static final String MOD_ID = "immersive_seasons";
    public static final String MOD_NAME = "Immersive Seasons";
    public static Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public static void init() {
        Configuration.load();
        if (ModHooks.sereneSeasonsLoaded()) {
            SereneSeasonsHook.init();
        }
    }
}
