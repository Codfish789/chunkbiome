# ChunkBiome

Fabric mod for **Minecraft 26.2** (Fabric Loader 0.19.3, Fabric API 0.156.0+26.2).

Set or reset the biome of the chunk(s) under a player's feet via commands, with
permission node support (Fabric's native permission API, compatible with
LuckPerms and other permission providers).

## Commands

| Command | Description |
| --- | --- |
| `/chunkbiome set <biome> [chunkRadius]` | Set the biome of the chunk around the player. `chunkRadius` (0-8) extends the area to a radius of chunks (default 0 = only the chunk the player is standing in). |
| `/chunkbiome reset [chunkRadius]` | Restore the natural (noise-generated) biomes in the chunk(s) around the player. |
| `/chunkbiome query` | Show the biome at the player's feet. |
| `/chunkbiome` | Show help. |

The biome change is applied to the full height of the chunk(s) (all sections,
4x4x4 biome cells) and is saved to the world. Clients nearby are updated
immediately using the vanilla chunk-biome resend mechanism.

## Permission nodes

| Node | Default fallback | Effect |
| --- | --- | --- |
| `chunkbiome:set` | op level 2 (GAMEMASTERS) | Use `/chunkbiome set` |
| `chunkbiome:reset` | op level 2 (GAMEMASTERS) | Use `/chunkbiome reset` |
| `chunkbiome:query` | all players | Use `/chunkbiome query` |

Without a permission plugin installed, the fallback op levels apply. With a
permission provider such as LuckPerms:

```
/lp group builder permission set chunkbiome:query true
/lp user Steve permission set chunkbiome:set true
```

## Building

Requirements: JDK 25+.

```
./gradlew build
```

The built jar is at `build/libs/chunkbiome-<version>.jar`. Requires Fabric API
0.156.0+26.2 in the mods folder.

## Notes

- Server-side mod, works on dedicated servers and single player (LAN).
- Minecraft 26.2 ships unobfuscated; this project uses the modern
  `net.fabricmc.fabric-loom` (no-remap) plugin without a mappings dependency.

## License

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

ChunkBiome is licensed under the [MIT + NO CLAUDE License (MITNC-1.0)](https://github.com/the-shop/mitnc).
See [LICENSE](LICENSE) for the full text.
