package com.jacky8399.fakesnow;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketListener;
import com.comphenix.protocol.utility.MinecraftVersion;
import com.jacky8399.fakesnow.v26_2.PacketListener_v26_2;
import com.jacky8399.fakesnow.v26_3.PacketListener_v26_3;
import com.jacky8399.fakesnow.v26_4.PacketListener_v26_4;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.stream.Stream;

public final class FakeSnow extends JavaPlugin {
    CacheHandler cacheHandler;

    @Override
    public void onLoad() {
        INSTANCE = this;
        logger = getComponentLogger();
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
            try {
                WorldGuardCacheHandler.tryAddFlag();
                cacheHandler = new WorldGuardCacheHandler();
            } catch (Throwable ex) {
                // WorldGuard not installed
                logger.error("Detected WorldGuard running, but failed to register WorldGuard flag!", ex);
            }
        }
    }

    private static FakeSnow INSTANCE;
    public ComponentLogger logger;

    private BukkitTask regionRefreshTask;
    private PacketListener packetListener;

    @Override
    public void onEnable() {
        String bukkitVersion = Bukkit.getServer().getBukkitVersion();
        if (Stream.of("26.4").anyMatch(bukkitVersion::startsWith)) {
            packetListener = new PacketListener_v26_4(this);
        } else if (Stream.of("26.3").anyMatch(bukkitVersion::startsWith)) {
            packetListener = new PacketListener_v26_3(this);
        } else if (Stream.of("26.2").anyMatch(bukkitVersion::startsWith)) {
            packetListener = new PacketListener_v26_2(this);
        } else {
            throw new IllegalStateException("Unsupported version " + bukkitVersion);
        }
        logger.info("Using " + packetListener.getClass().getSimpleName());

        Bukkit.getPluginManager().registerEvents(new Events(), this);
        getCommand("fakesnow").setExecutor(new CommandFakesnow());
        ProtocolLibrary.getProtocolManager().addPacketListener(packetListener);

        saveDefaultConfig();
        reloadConfig();

        if (cacheHandler == null) {
            cacheHandler = CacheHandler.ALWAYS_SNOWY;
            logger.info("WorldGuard not installed. All normal worlds will be snowy.");
        }
        WeatherCache.refreshCache(cacheHandler);

        new Metrics(this, 16697);
    }

    @Override
    public void onDisable() {
        WeatherCache.worldCache.clear();
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        Config.reloadConfig(getConfig());
        if (regionRefreshTask != null) {
            regionRefreshTask.cancel();
        }
        if (Config.regionRefreshInterval != 0) {
            regionRefreshTask = Bukkit.getScheduler().runTaskTimer(this, () -> WeatherCache.refreshCache(cacheHandler),
                    Config.regionRefreshInterval * 20L, Config.regionRefreshInterval * 20L);
        }
    }

    public static FakeSnow get() {
        return INSTANCE;
    }
}

