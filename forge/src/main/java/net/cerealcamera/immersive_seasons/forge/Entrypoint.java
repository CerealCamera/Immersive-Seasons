package net.cerealcamera.immersive_seasons.forge;

import net.cerealcamera.immersive_seasons.ImmersiveSeasons;
import net.minecraftforge.fml.common.Mod;

@Mod(ImmersiveSeasons.MOD_ID)
public class Entrypoint {
    public Entrypoint() {
        ImmersiveSeasons.init();
    }
}
