This mod is available on [Modrinth](https://modrinth.com/project/kuvkkZCQ) and [Curseforge](https://www.curseforge.com/minecraft/mc-mods/immersive-seasons)

<div align="center">
<img width="512" height="512" alt="Immersive Seasons Icon" src="fabric/src/main/resources/icon.png" />
<h1>Immersive Seasons</h1>
</div>

Immersive Seasons (formerly Immersive Snow Reloaded) is a lightweight mod that adds global snow coverage. Unlike other similar mods, Immersive Seasons uses a **completely dynamic** snow coverage system, resulting in a **gradual transition**. It is a fork of [Immersive Snow][4]. Intended for use with a season mod.

Features:

- **Snow recalculation** upon chunk loading. No more winter chunks in the summer!
- **Global, dynamic snow coverage** simulation. Just like vanilla, but global!
- **Leaf litter removal** in the winter. No more out-of-place leaf litter in the winter!
- **Biome and block blacklists**. Configure it to your liking!
- **Live updates** for chunks that are not simulated. Seamless connectivity!

### Compatibility

The mod is not intended for use on its own. Whilst it will run by itself, it won't do much. The following mods are supported for integrations:

- **Season Mods:** Snow coverage adapts based on the current season.
  - [Serene Seasons (Fabric/Forge/NeoForge)][1]
- Snow recalculation is also compatible with [Snow! Real Magic! (Fabric/Forge/NeoForge)][2], in that blocks like grass, flowers, fences, walls, etc. will be replaced with their snowy variant.
- Leaf litter removal is compatible with [Vanilla Backport (Fabric/Forge/NeoForge)][5], [Perfect Parity: Spring To Life Edition (Fabric)][6] and any other mod that adds leaf litter in the Minecraft namespace.
- [Create: Steam 'n' Rails][7]: Check out [Immersive Seasons: Create Compat][8]!

<details>
<summary>Commands</summary>

Immersive Seasons includes the following commands:

- `/is recalculate`: Adds the chunk you're standing in to the queue.
- `/is recalculate all`: Adds all loaded chunks from the current dimension into the queue.
- `/is forget`: Clears the queue.
- `/is heightmaps`: Gives you information about the heightmap of the column you're standing in.
- `/is reload`: Reloads the config.

</details>

<details>
<summary>Configuration</summary>

The config file in Immersive Seasons 3+ should have the following options:

- `minChunksToProcessPerTick`: The minimum amount of chunks to process per tick.
- `maxChunksToProcessPerTck`: The maximum amount of chunks to process per tick.
- `maxUnsimulatedChunksToUpdatePerTick`: The maximum amount of unsimulated chunks to update per tick.
- `unsimulatedChunkUpdateThreshold`: The minimum change in snow coverage ranging from `0.0` to `1.0` needed to update unsimulated chunks. Lower values result in smoother transitions.
- `recalculateLoadedChunks`: Whether to recalculate simulated chunks in the same way as unsimulated chunks.
- `snowUnderLeaves`: Whether to place snow under leaves.
- `strictReplacement`: Whether to only process air, snow, ice, water and SRM/Snow compatible blocks. (does not work as intended in 3.0.3+ currently)
- `biomeBlacklist`: A blacklist/whitelist of biomes.
- `blockBlacklist`: A blacklist/whitelist of blocks.

</details>

### What's next?

Now that Immersive Seasons 3 is here, the mod won't receive any big updates for a couple of months. I do still have big plans for the future of Immersive Seasons.

### Acknowledgements

This mod is a fork of [Immersive Snow][4], which is a remake of Straywave's private mod BetterSereneSeasons, which was originally a 1.19.2 Forge remake
of [Serene Tweaks][3].

[1]: https://github.com/Glitchfiend/SereneSeasons
[2]: https://github.com/Snownee/SnowRealMagic
[3]: https://github.com/FIREdog5/SereneTweaks
[4]: https://github.com/Straywave/ImmersiveSnow
[5]: https://github.com/ItsBlackGear/VanillaBackport
[6]: https://github.com/timelord1102/PerfectParity
[7]: https://github.com/Porters-of-Railways/Railway-1.21.1
[8]: https://github.com/CerealCamera/Immersive-Seasons-Create
