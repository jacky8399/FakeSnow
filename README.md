# FakeSnow (all-versions fork)
Customize weather behavior in regions: make it snow, rain, stay dry or show dust in any
WorldGuard region. It's client-side only; the real biomes in your world are not changed.

This is an unofficial fork of [jacky8399/FakeSnow](https://github.com/jacky8399/FakeSnow).
The original plugin only supports one Minecraft version per release. This fork puts
**every version from 1.16.2 up to 26.4 in one jar**: on startup it picks the right code
for the server version and logs it, for example `Using PacketListener_v26_3`.

## Supported versions
Paper only (Spigot is not supported). Every version below was tested on a real Paper
server with a client that joined and checked the biomes it received
([how it was tested](#testing)).

| Paper version | Code used | Java | ProtocolLib tested | Chunk handler | Result |
|---|---|---|---|---|---|
| 1.16.4, 1.16.5, 1.17, 1.17.1 | `PacketListener_Legacy` | 8 (1.16), 17 (1.17) | 4.6.0, 4.7.0 | biome array (ProtocolLib) | Pass |
| 1.18, 1.18.1 | `PacketListener_v1_18_R1` | 17 | 4.8.0 | regular | Pass |
| 1.18.2 | `PacketListener_v1_18_R2` | 17 | 4.8.0 | regular | Pass |
| 1.19, 1.19.1, 1.19.2 | `PacketListener_v1_19_R1` | 17 | 5.0.0 | regular | Pass |
| 1.19.3 | `PacketListener_v1_19_R2` | 17 | 5.0.0 | regular | Pass |
| 1.19.4 | `PacketListener_v1_19_R3` | 17 | 5.0.0 | regular | Pass |
| 1.20, 1.20.1 | `PacketListener_v1_20_R1` | 17 | 5.1.0 | regular | Pass |
| 1.20.2 | `PacketListener_v1_20_2_R1` | 17 | 5.2.0 | fast | Pass |
| 1.20.4 | `PacketListener_v1_20_3_R1` | 17 | 5.2.0 | fast | Pass |
| 1.20.5, 1.20.6 | `PacketListener_v1_20_5_R1` | 21 | 5.3.0 | fast | Pass |
| 1.21, 1.21.1 | `PacketListener_v1_21_1_R1` | 21 | 5.3.0 | fast | Pass |
| 1.21.3 | `PacketListener_v1_21_3_R1` | 21 | 5.4.0 | fast | Pass |
| 1.21.4 | `PacketListener_v1_21_4_R1` | 21 | 5.4.0 | fast | Pass |
| 1.21.5 | `PacketListener_v1_21_5_R1` | 21 | 5.4.0 | regular | Pass |
| 1.21.6, 1.21.7, 1.21.8 | `PacketListener_v1_21_8_R1` | 21 | 5.4.0 | fast | Pass |
| 1.21.9, 1.21.10 | `PacketListener_v1_21_10_R1` | 21 | 5.5.0 dev | fast | Pass |
| 1.21.11 | `PacketListener_v1_21_11_R1` | 21 | 5.5.0 dev | fast | Pass |
| 26.1.1, 26.1.2 | `PacketListener_v26_1` | 25 | 5.5.0 dev | fast | Pass |
| 26.2 | `PacketListener_v26_2` | 25 | 5.5.0 dev | fast | Pass |
| 26.3 | `PacketListener_v26_3` | 25 | 5.5.0 dev | fast | Pass |
| 26.4 | `PacketListener_v26_4` | 25 | 5.5.0 dev | fast | Pass |

"Chunk handler" is how the biomes are swapped. The fast handler copies the server's chunk packet and
only rewrites the biomes. On 1.18 - 1.20.1 and 1.21.5 the server reports section sizes that don't
match the packet, so FakeSnow rebuilds the chunk the regular way instead (same result, a bit more CPU).
Versions not in the table (1.16.2/1.16.3, 1.20.3) use the same code as their neighbours but weren't run.

## Requirements
- [Paper](https://papermc.io) 1.16.2 - 26.4, on the Java version that Paper version needs
  (1.16: Java 8+, 1.17 - 1.20.4: Java 17+, 1.20.5 - 1.21.11: Java 21+, 26.x: Java 25+)
- [ProtocolLib](https://github.com/dmulloy2/ProtocolLib) for your server version (required).
  For 1.21.9 and newer that is a 5.5.0 dev build.
- [WorldGuard](https://enginehub.org/worldguard) 7.0.4 or newer (optional, for per-region weather)

## Download
Get the latest jar from the [Releases](https://github.com/ziyaxservers/FakeSnow/releases)
page and put it in your `plugins` folder.

## Usage
With WorldGuard installed, set the weather of a region with the `custom-weather-type` flag.
The values are `snow`, `rain`, `none` and `dust`:
```
/rg flag <region> custom-weather-type snow
```
Set it on `__global__` to change a whole world. Without WorldGuard, all normal worlds are snowy.

Commands (permission `fakesnow.admin`, default: op):
- `/fakesnow reload` reloads `config.yml`
- `/fakesnow refreshregions` re-reads the WorldGuard regions
- `/fakesnow realbiome` shows the real biome

## Building
You need JDK 17, 21 and 25 installed (Gradle finds them, or point
`org.gradle.java.installations.paths` at them), and Gradle itself running on JDK 25. Then run:
```
./gradlew build
```
On Windows, run `gradlew.bat build` instead. The jar ends up in `build/libs/`.

How the build is laid out:
- `common`, `legacy` and the plugin core are compiled for Java 8, so the jar loads on 1.16.
- `legacy` handles 1.16.2 - 1.17.1 through ProtocolLib only (before 1.18 biomes were a plain
  `int[]` in the chunk packet).
- `spigot-mapped/` holds the 1.18 - 1.20.4 modules. Those servers use Spigot mappings and their
  dev bundles only work with paperweight 1.x on Java 17, so they are a separate Gradle build
  that the main build runs automatically.
- `v1_20_5_R1` up to `v26_4` use paperweight 2.x with Mojang mappings.

## Changes from the original
- One jar for 1.16.2 - 26.4 instead of one jar per version. Version modules are loaded
  by name, so classes for newer Java versions are never touched on older servers.
- Brought back the 1.19 - 1.21.8 modules from the upstream history and added new ones for
  1.16 - 1.17, 1.18, 1.18.2, 1.19.4, 1.20.5/1.20.6, 1.21.11 and 26.1 - 26.4.
- Fixed: on 1.21.4 and newer the anti-xray check looked for the old Paper package name,
  so anti-xray info was never passed on.
- Fixed: a WorldGuard region reaching above or below the world height (for example
  y -64 on a 1.16 world) crashed the region cache and disabled the plugin.
- Fixed: the fast chunk handler only copies from the packet when its section sizes add up exactly;
  before, on 1.18 - 1.20.1 and 1.21.5 it could copy block data from the wrong offsets.
- Core and `common` no longer use Java 16+ features or newer Bukkit/WorldGuard API.

## Testing
Each version was started as a local Paper server with FakeSnow and a matching ProtocolLib.
A [mineflayer](https://github.com/PrismarineJS/mineflayer) bot joined and read the biome of
the chunks it received around spawn. Without WorldGuard every normal world should look
`snowy_taiga` to the client, whatever the real biome is. 26.2 and newer were joined through
ViaVersion/ViaBackwards because the bot only speaks up to 26.1.

The WorldGuard path was tested on 1.16.5 (WorldGuard 7.0.5, Java 8) and 26.3 (WorldGuard 7.0.21):
a snow region on one side of spawn and a rain region on the other, and the bot checked 18 points
on each side. In debug mode the fast handler's output was also compared byte for byte with the
regular handler: block and biome data matched on every version (only the block-count header can
differ on 1.20.2 - 1.20.6, where the fast handler keeps the server's own value). As a control, the
bot saw the normal, varied biomes when FakeSnow wasn't installed.

## Credits and license
FakeSnow was created by [jacky8399](https://github.com/jacky8399). This fork was
modified by [ziyaxservers](https://github.com/ziyaxservers) in December 2026 to support
every version from 1.16.2 to 26.4 in one jar.

Licensed under the [GNU General Public License v3.0](LICENSE), like the original.
You may use, change and share this plugin, as long as changed versions stay
GPL-3.0 and their source code is published.
