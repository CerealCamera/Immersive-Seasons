package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import sereneseasons.api.season.Season;

public class SeasonalSavedData extends SavedData {
    private static final String DATA_NAME = "seasonal_data";
    private int seasonalTicks;
    private int coldSeasonalTicks;

    public SeasonalSavedData(int seasonalTicks, int coldSeasonalTicks) {
        this.seasonalTicks = seasonalTicks;
        this.coldSeasonalTicks = coldSeasonalTicks;
    }

    public SeasonalSavedData() {}

    public static SeasonalSavedData create(ServerLevel level) {
        SeasonalSavedData savedData = new SeasonalSavedData();
        savedData.approximateSeasonalTicks(level);
        return savedData;
    }

    public static SeasonalSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        int seasonalTicks = tag.getInt("seasonalTicks");
        int coldSeasonalTicks = tag.getInt("coldSeasonalTicks");
        return new SeasonalSavedData(seasonalTicks, coldSeasonalTicks);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("seasonalTicks", this.seasonalTicks);
        tag.putInt("coldSeasonalTicks", this.coldSeasonalTicks);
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
        if (finalSeasonalTicks != this.seasonalTicks) {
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

    public void approximateSeasonalTicks(ServerLevel level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        this.setSeasonalTicks(season == Season.SubSeason.EARLY_SPRING || season == Season.SubSeason.EARLY_WINTER ? SeasonalLogic.maxSeasonalTicks / 2 : SeasonalLogic.maxSeasonalTicks);
        this.setColdSeasonalTicks(season == Season.SubSeason.MID_SPRING || season == Season.SubSeason.LATE_AUTUMN ? SeasonalLogic.maxColdSeasonalTicks / 2 : SeasonalLogic.maxColdSeasonalTicks);
    }

    public static SeasonalSavedData get(MinecraftServer server) {
        ServerLevel level = server.overworld();
        DimensionDataStorage storage = level.getDataStorage();
        SavedData.Factory<SeasonalSavedData> factory = new SavedData.Factory<>(
                () -> create(level),
                SeasonalSavedData::load,
                null
        );

        return storage.computeIfAbsent(factory, DATA_NAME);
    }
}
