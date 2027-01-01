package net.cerealcamera.immersive_seasons;

import net.cerealcamera.immersive_seasons.hook.SereneSeasonsHook;
import net.cerealcamera.immersive_seasons.hook.SnowHook;
import net.cerealcamera.immersive_seasons.hook.SnowRealMagicHook;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import sereneseasons.api.season.Season;

import java.util.ArrayList;
import java.util.Set;

public class Logic {
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();
    private static final boolean SNOW_REAL_MAGIC = ModHooks.snowRealMagicLoaded();
    private static final boolean SNOW = ModHooks.snowLoaded();

    private static final ArrayList<String> strictReplacementWhitelist = new ArrayList<>(Set.of("minecraft:air", "minecraft:water", "minecraft:ice", "minecraft:snow", "minecraft:leaf_litter"));

    /**
     * Iterates over all (X, Z) combinations within a chunk and runs snow recalculation logic on them.
     *
     * @param level The level in which to perform the snow recalculation.
     * @param chunkPos The position of the chunk to recalculate.
     */
    public static void processChunk(ServerLevel level, ChunkPos chunkPos) {
        for (int x = chunkPos.getMinBlockX(); x <= chunkPos.getMaxBlockX(); x++) {
            for (int z = chunkPos.getMinBlockZ(); z <= chunkPos.getMaxBlockZ(); z++) {
                BlockPos column = new BlockPos(x, 0, z);

                BlockPos motionBlockingPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
                Logic.checkAndUpdateBlock(level, motionBlockingPos);

                if (Configuration.data.snowUnderLeaves) {
                    BlockPos noLeavesPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
                    if (motionBlockingPos != noLeavesPos) Logic.checkAndUpdateBlock(level, noLeavesPos);
                }
            }
        }
    }

    /**
     * This is the core logic of the mod. This method is called for every (x, z) combination in a chunk when running a
     * recalculation of the snow.
     *
     * @param level  The level in which to run the calculation.
     * @param topPos The block position given as a result of [ServerLevel::getHeightmapPos].
     */
    public static void checkAndUpdateBlock(ServerLevel level, BlockPos topPos) {
        if (isBiomeBlacklisted(level.getBiome(topPos).getRegisteredName())) return;

        // Heightmaps always return the block they are looking for... plus one.
        // `topPos` and `topState` are the position and state of the *non-collision block* above (air, snow, etc.)
        // `blockPos` and `blockState` are the actual motion-blocking block (grass, ice, water, leaves, etc.)

        BlockPos blockPos = topPos.below();

        BlockState topState = level.getBlockState(topPos);
        BlockState blockState = level.getBlockState(blockPos);

        Biome biome = level.getBiome(topPos).value();

        String topId = BuiltInRegistries.BLOCK.getKey(topState.getBlock()).toString();
        String blockId = BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).toString();

        boolean whitelisted = isBlockWhitelisted(topId) && isBlockStrictWhitelisted(topId) && isBlockWhitelisted(blockId) && isBlockStrictWhitelisted(blockId);
        if (!whitelisted) return;

        if (SERENE_SEASONS) {
            if (!SereneSeasonsHook.isSeasonal(level, topPos)) {
                melt(level, biome, blockPos, topPos, blockState, topState);
                return;
            }

            Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

            if (Mth.randomBetween(level.getRandom(), 0, 1) < getProcessChanceForBiome(level, biome, topPos)) {
                if (removeLeafLitter(level, biome, topPos, topId))
                    if (snowAndFreeze(level, biome, blockPos, topPos, blockState, topState))
                        melt(level, biome, blockPos, topPos, blockState, topState);
            } else if (!biome.coldEnoughToSnow(topPos, level.getSeaLevel())) {
                // TODO: faster freezing in some cases?
                if (season.getSeason() == Season.WINTER
                        || (SereneSeasonsHook.isColdBiome(level, biome, topPos)
                        && (season == Season.SubSeason.LATE_AUTUMN || season == Season.SubSeason.EARLY_SPRING)))
                    forceMelt(level, blockPos, blockState, topPos, topState, topId);
                else if (coldEnoughToSnowInWinter(level, biome, topPos))
                    forceSnowAndFreeze(level, blockPos, blockState, topPos, topState, topId);
                else
                    melt(level, biome, blockPos, topPos, blockState, topState);
            }
        } else {
            if (removeLeafLitter(level, biome, topPos, topId))
                if (snowAndFreeze(level, biome, blockPos, topPos, blockState, topState))
                    melt(level, biome, blockPos, topPos, blockState, topState);
        }
    }

    /** Returns true if no blocks were processed. */
    private static boolean removeLeafLitter(ServerLevel level, Biome biome, BlockPos blockPos, String blockId) {
        if (blockId.equals("minecraft:leaf_litter") && coldEnoughToSnow(level, biome, blockPos)) {
            Utils.setBlock(level, blockPos, Blocks.SNOW.defaultBlockState());
            return false;
        }
        return true;
    }

    /** Returns true if no snowing nor freezing should happen. */
    private static boolean snowAndFreeze(ServerLevel level, Biome biome, BlockPos blockPos, BlockPos topPos, BlockState blockState, BlockState topState) {
        if (!(SNOW_REAL_MAGIC && blockState.is(BlockTags.SLABS)) && biome.shouldSnow(level, topPos) && !topState.is(Blocks.SNOW) && Blocks.SNOW.defaultBlockState().canSurvive(level, topPos)) {
            Utils.setBlock(level, topPos, Blocks.SNOW.defaultBlockState());
        } else if (biome.shouldFreeze(level, blockPos, false) && !blockState.is(Blocks.ICE)) {
            Utils.setBlock(level, blockPos, Blocks.ICE.defaultBlockState());
        } else if (coldEnoughToSnow(level, biome, topPos)) {
            tryCustomSnow(level, blockPos, blockState, topPos, topState);
        } else return true;
        return false;
    }

    private static void forceSnowAndFreeze(ServerLevel level, BlockPos blockPos, BlockState blockState, BlockPos topPos, BlockState topState, String topId) {
        if ((topState.isAir() || topId.equals("minecraft:leaf_litter")) && Blocks.SNOW.defaultBlockState().canSurvive(level, topPos))
            Utils.setBlock(level, topPos, Blocks.SNOW.defaultBlockState());
        else if (blockState.is(Blocks.WATER) && blockState.getFluidState().isSource())
            Utils.setBlock(level, blockPos, Blocks.ICE.defaultBlockState());
        else if (SNOW_REAL_MAGIC)
            tryCustomSnow(level, blockPos, blockState, topPos, topState);
    }

    private static void tryCustomSnow(ServerLevel level, BlockPos blockPos, BlockState blockState, BlockPos topPos, BlockState topState) {
        if (SNOW_REAL_MAGIC) {
            if (SnowRealMagicHook.replaceBlock(level, topPos, topState)) {
                return;
            } else if (SnowRealMagicHook.replaceBlock(level, blockPos, blockState) || SnowRealMagicHook.canMelt(blockState)) {
                if (blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS))
                    processUnderFence(level, blockPos, false);
                return;
            }
        }

        if (SNOW) {
            if (SnowHook.canReplaceBlock(topState))
                SnowHook.replaceBlock(level, topPos);
            else if (SnowHook.canReplaceBlock(blockState))
                SnowHook.replaceBlock(level, blockPos);
        }
    }

    private static void processUnderFence(ServerLevel level, BlockPos blockPos, boolean melt) {
        while (!Blocks.SNOW.defaultBlockState().canSurvive(level, blockPos)) {
            blockPos = blockPos.below();
            BlockState blockState = level.getBlockState(blockPos);

            if (blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS)) {
                if (melt) {
                    if (SnowRealMagicHook.canMelt(blockState))
                        SnowRealMagicHook.melt(level, blockPos, blockState);
                } else {
                    SnowRealMagicHook.replaceBlock(level, blockPos, blockState);
                }
            }
        }
    }

    private static void melt(ServerLevel level, Biome biome, BlockPos blockPos, BlockPos topPos, BlockState blockState, BlockState topState) {
        if (blockState.is(Blocks.ICE) && shouldMelt(level, biome, topPos)) {
            Utils.setBlock(level, blockPos, Blocks.WATER.defaultBlockState());
            level.neighborChanged(blockPos, Blocks.WATER, null);
        } else if (topState.is(Blocks.SNOW) && shouldMelt(level, biome, topPos)) {
            Utils.setBlock(level, topPos, Blocks.AIR.defaultBlockState());
        } else if (shouldMelt(level, biome, topPos)) {
            tryCustomMelt(level, blockPos, blockState, topPos, topState);
        }
    }

    private static void forceMelt(ServerLevel level, BlockPos blockPos, BlockState blockState, BlockPos topPos, BlockState topState, String topId) {
        if (blockState.is(Blocks.ICE)) {
            Utils.setBlock(level, blockPos, Blocks.WATER.defaultBlockState());
            level.neighborChanged(blockPos, Blocks.WATER, null);
        } else if (!topState.isAir() && (topState.is(Blocks.SNOW) || topId.equals("minecraft:leaf_litter"))) {
            Utils.setBlock(level, topPos, Blocks.AIR.defaultBlockState());
        } else if (SNOW_REAL_MAGIC) {
            tryCustomMelt(level, blockPos, blockState, topPos, topState);
        }
    }

    private static void tryCustomMelt(ServerLevel level, BlockPos blockPos, BlockState blockState, BlockPos topPos, BlockState topState) {
        if (SNOW_REAL_MAGIC) {
            if (SnowRealMagicHook.canMelt(topState)) {
                SnowRealMagicHook.melt(level, topPos, topState);
            } else if (SnowRealMagicHook.canMelt(blockState)) {
                SnowRealMagicHook.melt(level, blockPos, blockState);
                if (blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS))
                    processUnderFence(level, blockPos, true);
            }
        }
    }

    private static boolean isBiomeBlacklisted(String biomeId) {
        if (Configuration.data.isBiomeBlacklist) return Configuration.data.biomeBlacklist.contains(biomeId);
        return !Configuration.data.biomeBlacklist.contains(biomeId);
    }

    private static boolean isBlockWhitelisted(String blockId) {
        if (Configuration.data.isBlockBlacklist) return !Configuration.data.blockBlacklist.contains(blockId);
        return Configuration.data.blockBlacklist.contains(blockId);
    }

    private static boolean isBlockStrictWhitelisted(String blockId) {
        return !Configuration.data.strictReplacement || strictReplacementWhitelist.contains(blockId);
    }

    private static boolean shouldMelt(Level level, Biome biome, BlockPos pos) {
        // TODO: seems like light level 11 is one block too much for SRM, but works fine for vanilla?
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11) return true;
        if (SERENE_SEASONS) {
            if (SNOW_REAL_MAGIC) return SnowRealMagicHook.shouldMelt(level, pos);
            return SereneSeasonsHook.shouldMelt(level, biome, pos);
        }
        return biome.warmEnoughToRain(pos, level.getSeaLevel());
    }

    private static boolean coldEnoughToSnow(Level level, Biome biome, BlockPos pos) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11) return false;
        if (SERENE_SEASONS) {
            if (SNOW_REAL_MAGIC) return SnowRealMagicHook.coldEnoughToSnow(level, pos);
            return SereneSeasonsHook.coldEnoughToSnow(level, biome, pos);
        }
        return biome.coldEnoughToSnow(pos, level.getSeaLevel());
    }

    private static boolean coldEnoughToSnowInWinter(Level level, Biome biome, BlockPos pos) {
        return SereneSeasonsHook.coldEnoughToSnowInSeason(level, biome, pos, Season.SubSeason.MID_WINTER);
    }

    public static double getProcessChanceForBiome(ServerLevel level, Biome biome, BlockPos blockPos) {
        return DimensionManager.getOrCreate(level).getSeasonalLogic().getProcessChance(SereneSeasonsHook.isColdBiome(level, biome, blockPos));
    }

    public static boolean isDimensionBlacklisted(Level level) {
        if (SERENE_SEASONS)
            return !SereneSeasonsHook.isDimensionWhitelisted(level);
        return !level.dimension().identifier().toString().equals("minecraft:overworld");
    }
}
