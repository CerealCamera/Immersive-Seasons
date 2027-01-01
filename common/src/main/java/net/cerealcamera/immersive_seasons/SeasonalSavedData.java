package net.cerealcamera.immersive_seasons;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import sereneseasons.api.season.Season;

public class SeasonalSavedData extends SavedData {
    private int seasonalTicks;
    private int coldSeasonalTicks;

    public static final SavedDataType<SeasonalSavedData> ID = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ImmersiveSeasons.MOD_ID, "seasonal_data"),
            SeasonalSavedData::new,
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.intRange(0, SeasonalLogic.maxSeasonalTicks).fieldOf("seasonalTicks").forGetter(sd -> sd.seasonalTicks),
                    Codec.intRange(0, SeasonalLogic.maxColdSeasonalTicks).fieldOf("coldSeasonalTicks").forGetter(sd -> sd.coldSeasonalTicks)
            ).apply(instance, SeasonalSavedData::new)),
            null
    );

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

    public int getSeasonalTicks() {
        return this.seasonalTicks;
    }

    public int getColdSeasonalTicks() {
        return this.coldSeasonalTicks;
    }

    public void setSeasonalTicks(int seasonalTicks) {
        this.seasonalTicks = Math.clamp(seasonalTicks, 0, SeasonalLogic.maxSeasonalTicks);
        setDirty();
    }

    public void setColdSeasonalTicks(int coldSeasonalTicks) {
        this.coldSeasonalTicks = Math.clamp(coldSeasonalTicks, 0, SeasonalLogic.maxColdSeasonalTicks);
        setDirty();
    }

    public void approximateSeasonalTicks(ServerLevel level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        this.setSeasonalTicks(season == Season.SubSeason.EARLY_SPRING || season == Season.SubSeason.EARLY_WINTER ? SeasonalLogic.maxSeasonalTicks / 2 : SeasonalLogic.maxSeasonalTicks);
        this.setColdSeasonalTicks(season == Season.SubSeason.MID_SPRING || season == Season.SubSeason.LATE_AUTUMN ? SeasonalLogic.maxColdSeasonalTicks / 2 : SeasonalLogic.maxColdSeasonalTicks);
    }

    public static SeasonalSavedData get(ServerLevel level) {
        SavedDataStorage storage = level.getDataStorage();

        if (storage.get(ID) == null)
            return create(level);
        return level.getDataStorage().computeIfAbsent(ID);
    }
}
