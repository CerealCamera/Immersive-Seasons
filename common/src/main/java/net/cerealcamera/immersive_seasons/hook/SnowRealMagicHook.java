package net.cerealcamera.immersive_seasons.hook;

import net.cerealcamera.immersive_seasons.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import snownee.snow.CoreModule;
import snownee.snow.Hooks;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.*;
import snownee.snow.compat.sereneseasons.SereneSeasonsCompat;

public class SnowRealMagicHook {
    public static boolean replaceBlock(ServerLevel level, BlockPos pos, BlockState state) {
        if (SnowCommonConfig.retainOriginalBlocks || state.hasBlockEntity() || !state.getFluidState().isEmpty() || state.is(CoreModule.NOT_CONTAINABLES)) {
            return false;
        }
        if (!Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
            return false;
        }

        return Hooks.convert(level, pos, state, 1, 2, true);
    }

    public static boolean canMelt(BlockState state) {
        Block block = state.getBlock();
        return state.is(CoreModule.TILE_BLOCK.get()) || block instanceof SnowSlabBlock || block instanceof SnowStairsBlock || block instanceof SnowWallBlock || block instanceof SnowFenceBlock || block instanceof SnowFenceGateBlock;
    }

    public static void melt(ServerLevel level, BlockPos pos, BlockState state) {
        SnowVariant snow = (SnowVariant) state.getBlock();
        Utils.setBlock(level, pos, snow.getRaw(state, level, pos));
    }

    public static boolean shouldMelt(Level level, BlockPos pos) {
        return !coldEnoughToSnow(level, pos);
    }

    public static boolean coldEnoughToSnow(Level level, BlockPos pos) {
        return SereneSeasonsCompat.coldEnoughToSnow(level, pos, level.getBiome(pos));
    }
}
