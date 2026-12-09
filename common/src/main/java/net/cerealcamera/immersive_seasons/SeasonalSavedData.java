package net.cerealcamera.immersive_seasons;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class SeasonalSavedData extends SavedData {
    private static final String DATA_NAME = "seasonal_data";
    private int seasonalTicks;
    private int coldSeasonalTicks;

    public SeasonalSavedData(int seasonalTicks, int coldSeasonalTicks) {
        this.seasonalTicks = seasonalTicks;
        this.coldSeasonalTicks = coldSeasonalTicks;
    }

    public SeasonalSavedData() {}

    public static SeasonalSavedData create() {
        return new SeasonalSavedData();
    }

    public static SeasonalSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        int seasonalTicks = tag.getInt("seasonalTicks");
        int coldSeasonalTicks = tag.getInt("coldSeasonalTicks");
        return new SeasonalSavedData(seasonalTicks, coldSeasonalTicks);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("seasonalTicks", seasonalTicks);
        tag.putInt("coldSeasonalTicks", coldSeasonalTicks);
        return tag;
    }

    public int getSeasonalTicks() {
        return this.seasonalTicks;
    }

    public int getColdSeasonalTicks() {
        return this.coldSeasonalTicks;
    }

    public void setSeasonalTicks(int seasonalTicks) {
        int finalSeasonalTicks = Mth.clamp(seasonalTicks, 0, SeasonalLogic.maxSeasonalTicks);
        if (finalSeasonalTicks != this.coldSeasonalTicks) {
            this.seasonalTicks = finalSeasonalTicks;
            setDirty();
        }
    }

    public void setColdSeasonalTicks(int coldSeasonalTicks) {
        int finalColdSeasonalTicks = Mth.clamp(coldSeasonalTicks, 0, SeasonalLogic.maxColdSeasonalTicks);
        if (finalColdSeasonalTicks != this.coldSeasonalTicks) {
            this.coldSeasonalTicks = finalColdSeasonalTicks;
            setDirty();
        }
    }

    public static SeasonalSavedData get(MinecraftServer server, boolean safe) {
        DimensionDataStorage storage = server.overworld().getDataStorage();
        SavedData.Factory<SeasonalSavedData> factory = new SavedData.Factory<>(
                SeasonalSavedData::create,
                SeasonalSavedData::load,
                null
        );

        if (safe)
            return storage.computeIfAbsent(factory, DATA_NAME);
        return storage.get(factory, DATA_NAME);
    }
}
