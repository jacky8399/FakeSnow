# FakeSnow (Paper 26.x fork)
Customize weather behavior in regions: make it snow, rain, stay dry or show dust in any
WorldGuard region. It's client-side only; the real biomes in your world are not changed.

This is an unofficial fork of [jacky8399/FakeSnow](https://github.com/jacky8399/FakeSnow)
that ports the plugin to **Paper 26.2, 26.3 and 26.4**. The original plugin supports
up to Minecraft 1.21.11.

## Supported versions
| Server version | Status |
|---|---|
| Paper 26.4 | Supported, less tested (Paper 26.4 itself is still alpha) |
| Paper 26.3 | Supported, running in production |
| Paper 26.2 | Supported, running in production |
| 26.1.x, 1.21.x and older | Not supported; use the [original plugin](https://hangar.papermc.io/jacky8399/FakeSnow) |

One jar covers every supported version. On startup it picks the right code for the
server version and logs it, for example `Using PacketListener_v26_3`.

## Requirements
- Paper 26.2, 26.3 or 26.4 on Java 25
- [ProtocolLib](https://github.com/dmulloy2/ProtocolLib) 5.5.0 dev build or newer (required)
- [WorldGuard](https://enginehub.org/worldguard) 7.0.19 or newer (optional, for per-region weather)

## Download
Get the latest jar from the [Releases](https://github.com/ziyaxservers/FakeSnow/releases)
page and put it in your `plugins` folder.

## Usage
With WorldGuard installed, set the weather of a region with the `custom-weather-type` flag.
The values are `snow`, `rain`, `none` and `dust`:
```
/rg flag <region> custom-weather-type snow
```
Without WorldGuard, all normal worlds are snowy.

Commands (permission `fakesnow.admin`, default: op):
- `/fakesnow reload` reloads `config.yml`
- `/fakesnow refreshregions` re-reads the WorldGuard regions
- `/fakesnow realbiome` shows the real biome

## Building
You need JDK 25. Then run:
```
./gradlew build
```
On Windows, run `gradlew.bat build` instead. The jar ends up in `build/libs/`.

## Changes from the original
- New `v26_2`, `v26_3` and `v26_4` modules with the chunk packet code for each version.
- From 26.3 on, the chunk packet is a Java record (`x()`, `z()`, `chunkData()`), and
  Paper's anti-xray `getChunkPacketInfo` only takes the chunk. The 26.3+ modules use this.
- The 1.21.x module is no longer built.
- Builds with Java 25 and Gradle 9.9.3.

## Credits and license
FakeSnow was created by [jacky8399](https://github.com/jacky8399). This fork was
modified by [ziyaxservers](https://github.com/ziyaxservers) in December 2026 to support
Paper 26.x.

Licensed under the [GNU General Public License v3.0](LICENSE), like the original.
You may use, change and share this plugin, as long as changed versions stay
GPL-3.0 and their source code is published.
