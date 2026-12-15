package com.jacky8399.fakesnow.legacy;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.jacky8399.fakesnow.PacketListener;
import com.jacky8399.fakesnow.WeatherCache;
import com.jacky8399.fakesnow.WeatherType;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.EnumMap;

/**
 * Packet listener for 1.16.2 - 1.17.1.
 * <p>
 * Before 1.18 the chunk packet carries biomes as a plain {@code int[]} (one entry per 4x4x4 cell,
 * ordered y, z, x), so the biomes can be swapped through ProtocolLib without touching server internals.
 */
public class PacketListener_Legacy extends PacketListener {
    /** Vanilla biome registry IDs, identical from 1.16.2 to 1.17.1 */
    private static final EnumMap<WeatherType, Integer> BIOME_IDS = new EnumMap<>(WeatherType.class);
    static {
        BIOME_IDS.put(WeatherType.RAIN, 4); // forest
        BIOME_IDS.put(WeatherType.SNOW, 30); // snowy_taiga
        BIOME_IDS.put(WeatherType.NONE, 127); // the_void
        BIOME_IDS.put(WeatherType.DUST, 173); // basalt_deltas
    }

    public PacketListener_Legacy(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        Player player = event.getPlayer();
        World world = player.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL)
            return;

        PacketContainer packet = event.getPacket();
        int chunkX = packet.getIntegers().read(0);
        int chunkZ = packet.getIntegers().read(1);

        WeatherCache.WorldCache worldCache = WeatherCache.getWorldCache(world);
        if (worldCache == null || !worldCache.hasChunk(chunkX, chunkZ))
            return;

        StructureModifier<int[]> intArrays = packet.getIntegerArrays();
        if (intArrays.size() == 0)
            return;
        int[] original = intArrays.read(0);
        if (original == null) // 1.16 partial chunk update, no biomes sent
            return;

        int[] biomes = original.clone(); // don't modify data that might be shared between players
        WeatherCache.ChunkCache chunkCache = worldCache.getChunkCache(chunkX, chunkZ);
        WeatherType globalWeather = worldCache.globalWeather();
        int sections = biomes.length / 64;
        boolean changed = false;
        for (int section = 0; section < sections; section++) {
            WeatherType[] sectionCache = chunkCache != null ? chunkCache.getSectionCache(section) : null;
            if (sectionCache == null && globalWeather == null)
                continue;
            for (int qy = 0; qy < 4; qy++) {
                for (int qx = 0; qx < 4; qx++) {
                    for (int qz = 0; qz < 4; qz++) {
                        WeatherType weather = sectionCache != null
                                ? sectionCache[WeatherCache.ChunkCache.getBlockIndex(qx << 2, qy << 2, qz << 2)]
                                : null;
                        if (weather == null)
                            weather = globalWeather;
                        if (weather == null)
                            continue;
                        biomes[((section * 4 + qy) << 4) | (qz << 2) | qx] = BIOME_IDS.get(weather);
                        changed = true;
                    }
                }
            }
        }
        if (changed)
            intArrays.write(0, biomes);
    }
}
