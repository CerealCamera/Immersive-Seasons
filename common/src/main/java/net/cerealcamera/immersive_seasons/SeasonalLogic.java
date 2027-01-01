package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import sereneseasons.api.season.Season;

public class SeasonalLogic {
    public static final int maxSeasonalTicks = 320000;
    public static final int maxColdSeasonalTicks = 480000;

    private final SeasonalSavedData savedData;
    private Season.SubSeason prevSeason;

    public SeasonalLogic(ServerLevel level) {
        this.savedData = SeasonalSavedData.get(level);
    }

    public double getProcessChance(boolean cold) {
        if (cold) return (double) this.savedData.getColdSeasonalTicks() / maxColdSeasonalTicks;
        return (double) this.savedData.getSeasonalTicks() / maxSeasonalTicks;
    }

    public void tick(ServerLevel level) {
        Season.SubSeason currentSeason = SereneSeasonsHook.getCurrentSubSeason(level);

        this.savedData.setSeasonalTicks(this.savedData.getSeasonalTicks() + getSeasonalTicksIncrement(level, currentSeason));
        this.savedData.setColdSeasonalTicks(this.savedData.getColdSeasonalTicks() + getColdSeasonalTicksIncrement(level, currentSeason));

        if (this.prevSeason == null) {
            this.prevSeason = currentSeason;
        } else if (currentSeason != this.prevSeason) {
            DimensionManager.getOrCreate(level).onSeasonChange(level, this.prevSeason, currentSeason);
            this.prevSeason = currentSeason;
        }
    }

    private int getSeasonalTicksIncrement(ServerLevel level, Season.SubSeason season) {
        int seasonalTicks = 0;

        //there must be a better way of doing this, but at least this works
        if (season.getSeason() != Season.WINTER) {
            if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 2) {
                if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 4 * 3) {
                    if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 7) {
                        if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 16 * 13) {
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
        } else if (level.isRaining()) {
            if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 3) {
                if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 4 * 3) {
                    if (this.savedData.getSeasonalTicks() > maxSeasonalTicks / 8 * 7) {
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

    private int getColdSeasonalTicksIncrement(ServerLevel level, Season.SubSeason season) {
        int coldSeasonalTicks = 0;

        if (!(season.getSeason() == Season.WINTER || season == Season.SubSeason.LATE_AUTUMN || season == Season.SubSeason.EARLY_SPRING)) {
            if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 2) {
                if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                    if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
                        if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 16 * 13) {
                            if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 32 * 30) {
                                if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 48 * 46) {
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
        } else if (level.isRaining()) {
            if (season.getSeason() != Season.WINTER) {
                if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 3) {
                    if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                        if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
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
                if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 3) {
                    if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 4 * 3) {
                        if (this.savedData.getColdSeasonalTicks() > maxColdSeasonalTicks / 8 * 7) {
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

    public double getMaxDifference(double lastProcessChance, double lastColdProcessChance) {
        return Mth.absMax(this.getProcessChance(false) - lastProcessChance, this.getProcessChance(true) - lastColdProcessChance);
    }

    public boolean shouldRecalculate(double lastProcessChance, double lastColdProcessChance) {
        return this.getMaxDifference(lastProcessChance, lastColdProcessChance) >= Configuration.data.unsimulatedChunkUpdateThreshold
                || (this.getProcessChance(false) == 1.0 || this.getProcessChance(false) == 0.0) && lastProcessChance != this.getProcessChance(false)
                || (this.getProcessChance(true) == 1.0 || this.getProcessChance(true) == 0.0) && lastColdProcessChance != this.getProcessChance(true);
    }

    public void setApproximateSeasonalTicks(ServerLevel level) {
        this.savedData.approximateSeasonalTicks(level);
    }

    public void flipSeasonalTicks(boolean cold) {
        if (cold)
            this.savedData.setColdSeasonalTicks(maxColdSeasonalTicks - savedData.getColdSeasonalTicks());
        else
            this.savedData.setSeasonalTicks(maxSeasonalTicks - savedData.getSeasonalTicks());
    }
}
