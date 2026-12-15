package com.jacky8399.fakesnow;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.EnumFlag;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.logging.Logger;

public class WorldGuardCacheHandler implements CacheHandler {
    private static final Logger LOGGER = FakeSnow.get().logger;

    public static EnumFlag<WeatherType> CUSTOM_WEATHER_TYPE;

    @SuppressWarnings("unchecked")
    public static void tryAddFlag() {
        StackTraceElement offending = null;
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            String className = element.getClassName();
            if (className.regionMatches(true, 0, "plugman", 0, 7) || className.endsWith("ReloadCommand")) {
                offending = element;
                break;
            }
        }
        if (offending != null) {
            LOGGER.warning("\n================\n" +
                    "Plugin reload detected. Reloading the plugin in any way is unsupported,\n" +
                    "as the plugin will not be able to register WorldGuard flags correctly!\n" +
                    "Consider restarting the server instead.\n\n" +
                    "If you think this detection was incorrect, please file a bug report.\n" +
                    "Offending stack frame: " + offending + "\n" +
                    "================");
        }

        try {
            CUSTOM_WEATHER_TYPE = new EnumFlag<>("custom-weather-type", WeatherType.class);
            WorldGuard.getInstance().getFlagRegistry().register(WorldGuardCacheHandler.CUSTOM_WEATHER_TYPE);
        } catch (Throwable e) {
            Flag<?> flag = WorldGuard.getInstance().getFlagRegistry().get("custom-weather-type");
            if (flag == null)
                throw new IllegalStateException("Failed to register custom-weather-type", e);
            FakeSnow.get().logger.warning("Detected existing WorldGuard flag 'custom-weather-type'.");
            CUSTOM_WEATHER_TYPE = (EnumFlag<WeatherType>) flag;
        }
        FakeSnow.get().logger.info("Registered WorldGuard flag 'custom-weather-type'");
    }

    @Override
    public @Nullable WeatherCache.WorldCache loadWorld(World world) {
        RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
        if (regionManager == null)
            return null;
        // global weather
        ProtectedRegion globalRegion = regionManager.getRegion("__global__");
        WeatherType globalWeather = null;
        if (globalRegion != null) {
            globalWeather = globalRegion.getFlag(WorldGuardCacheHandler.CUSTOM_WEATHER_TYPE);
        }

        Chunk[] loadedChunks = world.getLoadedChunks();
        WeatherCache.WorldCache weatherCache = new WeatherCache.WorldCache(globalWeather, new HashMap<>());

        for (Chunk chunk : loadedChunks) {
            WeatherCache.ChunkCache chunkCache = addChunkToCache(weatherCache, world, regionManager, chunk);
            if (chunkCache != null) {
                weatherCache.chunkMap().put(new WeatherCache.ChunkPos(chunk.getX(), chunk.getZ()), chunkCache);
            }
        }
        return weatherCache;
    }
    private static final int QUERY_OFFSET = 2;
    public WeatherCache.ChunkCache addChunkToCache(WeatherCache.WorldCache cache, World world, RegionManager regionManager, Chunk chunk) {

        // TODO WorldGuard might support async queries
        int xOffset = chunk.getX() * 16;
        int zOffset = chunk.getZ() * 16;

        int minHeight = Compat.getMinHeight(world);
        int maxHeight = world.getMaxHeight();

        WeatherType globalWeather = cache.globalWeather();

        long startTime = System.nanoTime();

        ProtectedCuboidRegion fakeRegion = new ProtectedCuboidRegion("dummy", true,
                BlockVector3.at(xOffset, minHeight, zOffset),
                BlockVector3.at(xOffset + 15, maxHeight, zOffset + 15));
        // set is sorted by priority
        ApplicableRegionSet chunkRegionSet = regionManager.getApplicableRegions(fakeRegion); // includes parent regions (the QueryOption overload needs WorldGuard 7.0.5+)

        if (chunkRegionSet.isVirtual() || chunkRegionSet.size() == 0)
            return null; // chunk does not contain regions

        long chunkTime = System.nanoTime();

        // number of sections (subchunks)
        WeatherType[][] chunkCache = new WeatherType[(maxHeight - minHeight) / 16][];
        boolean changed = false;
        for (ProtectedRegion region : chunkRegionSet) {
            if (!region.isPhysicalArea())
                continue;
            WeatherType weatherType = region.getFlag(CUSTOM_WEATHER_TYPE);
            // no need to store null/global weather
            if (weatherType == null || weatherType == globalWeather)
                continue;
            BlockVector3 minPoint = region.getMinimumPoint();
            BlockVector3 maxPoint = region.getMaximumPoint();

            // for loop endpoints
            // clamp to the world height, regions can extend above or below the world
            int minY = Math.max(minHeight, minPoint.getBlockY()) & ~3;
            int maxY = (Math.min(maxHeight - 1, maxPoint.getBlockY()) + 1) & ~3;
            // world coords to chunk coords (0-16), rounded to the closest multiple of 4
            int minX = Math.max(xOffset, minPoint.getBlockX()) & 15 & ~3;
            int maxX = (Math.min(xOffset + 15, maxPoint.getBlockX()) & 15) + 4 & ~3;
            int minZ = Math.max(zOffset, minPoint.getBlockZ()) & 15 & ~3;
            int maxZ = (Math.min(zOffset + 15, maxPoint.getBlockZ()) & 15) + 4 & ~3;
            if (Config.debug)
                LOGGER.info(String.format("Region: %s, x: %d-%d, y: %d-%d, z: %d-%d",region.getId(), minX, maxX, minY, maxY, minZ, maxZ));

            for (int y = minY; y < maxY; y += 4) {
                int sectionIndex = (y - minHeight) >> 4;
                WeatherType[] sectionCache = chunkCache[sectionIndex];
                if (sectionCache == null) {
                    sectionCache = chunkCache[sectionIndex] = new WeatherType[4 * 4 * 4];
                }
                for (int x = minX; x < maxX; x += 4) {
                    for (int z = minZ; z < maxZ; z += 4) {
                        if (!region.contains(xOffset + x + QUERY_OFFSET, y + QUERY_OFFSET, zOffset + z + QUERY_OFFSET)) {
                            continue;
                        }

                        sectionCache[((y & 0xF) << 2) | x | (z >> 2)] = weatherType;
                        changed = true;
                    }
                }
            }
        }

        long queryTime = System.nanoTime();

        if (changed) {
            if (Config.debug) {
                LOGGER.info(String.format("Caching chunk (%d, %d) (number of regions: %d): chunk query: %dns, updating cache: %dns",
                        chunk.getX(), chunk.getZ(), chunkRegionSet.size(),
                                chunkTime - startTime, queryTime - chunkTime));
            }
            // chunk contains custom weather type
            return new WeatherCache.ChunkCache(chunkCache);
        }
        return null;
    }


    @Override
    public void unloadWorld(World world, WeatherCache.@Nullable WorldCache cache) {

    }

    @Override
    public @Nullable WeatherCache.ChunkCache loadChunk(Chunk chunk, WeatherCache.WorldCache worldCache) {
        World world = chunk.getWorld();
        RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
        if (regionManager == null)
            return null;
        return addChunkToCache(worldCache, world, regionManager, chunk);
    }

    @Override
    public void unloadChunk(Chunk chunk, WeatherCache.WorldCache worldCache, WeatherCache.@Nullable ChunkCache chunkCache) {

    }

}
