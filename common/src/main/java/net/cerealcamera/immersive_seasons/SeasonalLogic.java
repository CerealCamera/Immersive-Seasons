package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.SavedDataStorage;
import sereneseasons.api.season.Season;

public class SeasonalLogic {
    public static final int maxSeasonalTicks = 320000;
    public static final int maxColdSeasonalTicks = 480000;

    private static SeasonalSavedData savedData;
    private static Season.SubSeason prevSeason;

    public static void init(ServerLevel level) {
        SavedDataStorage storage = level.getServer().getDataStorage();

        boolean savedDataExists  = storage.get(SeasonalSavedData.ID) != null;
        savedData = storage.computeIfAbsent(SeasonalSavedData.ID);

        if (!savedDataExists)
            setApproximateSeasonalTicks(level);
    }

    public static double getProcessChance(boolean cold) {
        if (cold) return (double) savedData.getColdSeasonalTicks() / maxColdSeasonalTicks;
        return (double) savedData.getSeasonalTicks() / maxSeasonalTicks;
    }

    public static void tick(ServerLevel level) {
        Season.SubSeason currentSeason = SereneSeasonsHook.getCurrentSubSeason(level);

        savedData.setSeasonalTicks(savedData.getSeasonalTicks() + getSeasonalTicksIncrement(level, currentSeason));
        savedData.setColdSeasonalTicks(savedData.getColdSeasonalTicks() + getColdSeasonalTicksIncrement(level, currentSeason));

        if (prevSeason == null) {
            prevSeason = currentSeason;
        } else if (currentSeason != prevSeason) {
            ImmersiveSeasonsEvents.onSeasonChange(level, prevSeason, currentSeason);
            prevSeason = currentSeason;
        }
    }

    private static int getSeasonalTicksIncrement(ServerLevel level, Season.SubSeason season) {
        int seasonalTicks = 0;

        //there must be a better way of doing this, but at least this works
        if (season.getSeason() != Season.WINTER) {
            if (savedData.getSeasonalTicks() > maxSeasonalTicks / 2) {
                if (savedData.getSeasonalTicks() > maxSeasonalTicks / 4 * 3) {
                    if (savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 7) {
                        if (savedData.getSeasonalTicks() > maxSeasonalTicks / 16 * 13) {
                            seasonalTicks = 1;
                        } else {
                            seasonalTicks = 4;
                        }
                    } else {
                        seasonalTicks = 8;
                    }
                } else {
                    seasonalTicks = 16;
                }
            } else {
                seasonalTicks = 48;
            }
        } else if (level.getWeatherData().isRaining()) {
            if (savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 3) {
                if (savedData.getSeasonalTicks() > maxSeasonalTicks / 4 * 3) {
                    if (savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 7) {
                        seasonalTicks = 8;
                    } else {
                        seasonalTicks = 21;
                    }
                } else {
                    seasonalTicks = 41;
                }
            } else {
                seasonalTicks = 64;
            }
        }

        return seasonalTicks;
    }

    private static int getColdSeasonalTicksIncrement(ServerLevel level, Season.SubSeason season) {
        int coldSeasonalTicks = 0;

        if (!(season.getSeason() == Season.WINTER || season == Season.SubSeason.LATE_AUTUMN || season == Season.SubSeason.EARLY_SPRING)) {
            if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 2) {
                if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                    if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
                        if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 16 * 13) {
                            if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 32 * 30) {
                                if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 48 * 46) {
                                    coldSeasonalTicks = 1;
                                } else {
                                    coldSeasonalTicks = 2;
                                }
                            } else {
                                coldSeasonalTicks = 3;
                            }
                        } else {
                            coldSeasonalTicks = 6;
                        }
                    } else {
                        coldSeasonalTicks = 15;
                    }
                } else {
                    coldSeasonalTicks = 21;
                }
            } else {
                coldSeasonalTicks = 60;
            }
        } else if (level.getWeatherData().isRaining()) {
            if (season.getSeason() != Season.WINTER) {
                if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 3) {
                    if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                        if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
                            coldSeasonalTicks = 1;
                        } else {
                            coldSeasonalTicks = 3;
                        }
                    } else {
                        coldSeasonalTicks = 6;
                    }
                } else {
                    coldSeasonalTicks = 9;
                }
            } else {
                if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 3) {
                    if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                        if (savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
                            coldSeasonalTicks = 12;
                        } else {
                            coldSeasonalTicks = 32;
                        }
                    } else {
                        coldSeasonalTicks = 64;
                    }
                } else {
                    coldSeasonalTicks = 96;
                }
            }
        }

        return coldSeasonalTicks;
    }

    public static void setSeasonalTicks(int seasonalTicks) {
        savedData.setSeasonalTicks(seasonalTicks);
    }

    public static void setColdSeasonalTicks(int coldSeasonalTicks) {
        savedData.setColdSeasonalTicks(coldSeasonalTicks);
    }

    public static double getMaxDifference(double lastProcessChance, double lastColdProcessChance) {
        return Mth.absMax(getProcessChance(false) - lastProcessChance, getProcessChance(true) - lastColdProcessChance);
    }

    public static boolean shouldRecalculate(double lastProcessChance, double lastColdProcessChance) {
        return getMaxDifference(lastProcessChance, lastColdProcessChance) >= Configuration.data.unsimulatedChunkUpdateThreshold
                || (getProcessChance(false) == 1.0 || getProcessChance(false) == 0.0) && lastProcessChance != getProcessChance(false)
                || (getProcessChance(true) == 1.0 || getProcessChance(true) == 0.0) && lastColdProcessChance != getProcessChance(true);
    }

    public static void setApproximateSeasonalTicks(ServerLevel level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        setSeasonalTicks(season == Season.SubSeason.EARLY_SPRING || season == Season.SubSeason.EARLY_WINTER ? maxSeasonalTicks / 2 : maxSeasonalTicks);
        setColdSeasonalTicks(season == Season.SubSeason.MID_SPRING || season == Season.SubSeason.LATE_AUTUMN ? maxColdSeasonalTicks / 2 : maxColdSeasonalTicks);
    }

    public static void flipSeasonalTicks(boolean cold) {
        if (cold)
            savedData.setColdSeasonalTicks(maxColdSeasonalTicks - savedData.getColdSeasonalTicks());
        else
            savedData.setSeasonalTicks(maxSeasonalTicks - savedData.getSeasonalTicks());
    }
}
