package com.jacky8399.fakesnow;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.WeakHashMap;

// Written without records/var so it runs on every supported server, down to Java 8 on 1.16.
public class WeatherCache {
    public static final class ChunkPos {
        private final int x, z;

        public ChunkPos(int x, int z) {
            this.x = x;
            this.z = z;
        }

        public int x() {
            return x;
        }

        public int z() {
            return z;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ChunkPos)) return false;
            ChunkPos other = (ChunkPos) o;
            return x == other.x && z == other.z;
        }

        @Override
        public int hashCode() {
            // ChunkPos#hash
            int i = 1664525 * x + 1013904223;
            int j = 1664525 * (z ^ -559038737) + 1013904223;
            return i ^ j;
        }

        @Override
        public String toString() {
            return "ChunkPos[x=" + x + ", z=" + z + "]";
        }
    }

    public static final class WorldCache {
        @Nullable
        private final WeatherType globalWeather;
        @NotNull
        private final HashMap<ChunkPos, ChunkCache> chunkMap;

        public WorldCache(@Nullable WeatherType globalWeather, @NotNull HashMap<ChunkPos, ChunkCache> chunkMap) {
            this.globalWeather = globalWeather;
            this.chunkMap = chunkMap;
        }

        @Nullable
        public WeatherType globalWeather() {
            return globalWeather;
        }

        @NotNull
        public HashMap<ChunkPos, ChunkCache> chunkMap() {
            return chunkMap;
        }

        @Nullable
        public WeatherType getBlockWeather(World world, int chunkX, int chunkZ, int chunkPosX, int posY, int chunkPosZ) {
            ChunkCache chunkCache = getChunkCache(chunkX, chunkZ);
            if (chunkCache == null)
                return null;
            int minHeight = Compat.getMinHeight(world);
            int sectionIndex = (posY - minHeight) >> 4;
            WeatherType[] sectionCache = chunkCache.getSectionCache(sectionIndex);
            if (sectionCache == null)
                return null;
            return sectionCache[ChunkCache.getBlockIndex(chunkPosX, (posY - minHeight) & 0xF, chunkPosZ)];
        }

        @Nullable
        public WeatherType getBlockWeather(World world, int x, int y, int z) {
            return getBlockWeather(world, x >> 4, z >> 4, x & 0xF, y, z & 0xF);
        }

        /** @return if a chunk section consists of only the global biome */
        public boolean isSectionUniform(@Nullable ChunkCache chunkCache, int sectionIndex) {
            if (globalWeather == null) // can't have global biome if it isn't set
                return false;
            return chunkCache == null || chunkCache.getSectionCache(sectionIndex) == null;
        }

        /** Older signature, kept for the pre-1.21.5 version modules */
        public boolean isSectionUniform(int chunkX, int chunkZ, int sectionIndex) {
            return isSectionUniform(getChunkCache(chunkX, chunkZ), sectionIndex);
        }

        public boolean hasChunk(int chunkX, int chunkZ) {
            return globalWeather != null || chunkMap.containsKey(new ChunkPos(chunkX, chunkZ));
        }

        @Nullable
        public ChunkCache getChunkCache(int chunkX, int chunkZ) {
            return chunkMap.get(new ChunkPos(chunkX, chunkZ));
        }

        public ChunkCache removeChunkCache(int chunkX, int chunkZ) {
            return chunkMap.remove(new ChunkPos(chunkX, chunkZ));
        }
    }

    public static final class ChunkCache {
        private final WeatherType[][] chunkCache;

        public ChunkCache(WeatherType[][] chunkCache) {
            this.chunkCache = chunkCache;
        }

        public WeatherType[][] chunkCache() {
            return chunkCache;
        }

        public static int getBlockIndex(int x, int y, int z) {
            // 0-15 to 0-3
            x >>= 2;
            y >>= 2;
            z >>= 2;
            // iteration order is yxz
            return (y << 4) + (x << 2) + z;
        }

        @Nullable
        public WeatherType[] getSectionCache(int sectionIndex) {
            if (sectionIndex < 0 || sectionIndex >= chunkCache.length)
                return null;
            return chunkCache[sectionIndex];
        }

        @Nullable
        public WeatherType getBlockWeather(int sectionIndex, int x, int y, int z) {
            WeatherType[] sectionCache = getSectionCache(sectionIndex);
            if (sectionCache != null)
                return sectionCache[getBlockIndex(x, y, z)];
            return null;
        }
    }

    static final WeakHashMap<World, WorldCache> worldCache = new WeakHashMap<>();

    public static void refreshCache(CacheHandler cacheHandler) {
        worldCache.clear();
        for (World world : Bukkit.getWorlds()) {
            worldCache.put(world, cacheHandler.loadWorld(world));
        }
    }

    @Nullable
    public static WeatherCache.WorldCache getWorldCache(World world) {
        return worldCache.get(world);
    }

    // Utilities

    /** Older name of {@link ChunkCache#getBlockIndex(int, int, int)}, kept for the pre-1.21.5 version modules */
    public static int getIndex(int x, int y, int z) {
        return ChunkCache.getBlockIndex(x, y, z);
    }
}
