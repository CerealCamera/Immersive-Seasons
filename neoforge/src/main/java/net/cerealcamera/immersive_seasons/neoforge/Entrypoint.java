package net.cerealcamera.immersive_seasons.neoforge;

import net.cerealcamera.immersive_seasons.ImmersiveSeasons;
import net.neoforged.fml.common.Mod;

@Mod(ImmersiveSeasons.MOD_ID)
public class Entrypoint {
    public Entrypoint() {
        ImmersiveSeasons.init();
    }
}
