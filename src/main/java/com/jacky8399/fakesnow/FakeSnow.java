package com.jacky8399.fakesnow;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketListener;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class FakeSnow extends JavaPlugin {
    CacheHandler cacheHandler;

    @Override
    public void onLoad() {
        INSTANCE = this;
        logger = getLogger();
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
            try {
                WorldGuardCacheHandler.tryAddFlag();
                cacheHandler = new WorldGuardCacheHandler();
            } catch (Throwable ex) {
                // WorldGuard not installed
                logger.log(Level.SEVERE, "Detected WorldGuard running, but failed to register WorldGuard flag!", ex);
            }
        }
    }

    private static FakeSnow INSTANCE;
    public Logger logger;

    private BukkitTask regionRefreshTask;
    private PacketListener packetListener;

    @Override
    public void onEnable() {
        String bukkitVersion = Bukkit.getServer().getBukkitVersion();
        String listenerName = VersionSupport.findListener(bukkitVersion);
        if (listenerName == null) {
            logger.severe("Unsupported server version " + bukkitVersion + ". " + VersionSupport.SUPPORTED_VERSIONS);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        try {
            // Loaded by name so that classes compiled for newer Java versions are never touched on older servers
            packetListener = (PacketListener) Class.forName(listenerName)
                    .getConstructor(Plugin.class)
                    .newInstance(this);
        } catch (Throwable ex) {
            logger.log(Level.SEVERE, "Failed to load " + listenerName + " for server version " + bukkitVersion, ex);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        logger.info("Using " + packetListener.getClass().getSimpleName());

        Bukkit.getPluginManager().registerEvents(new Events(), this);
        CommandFakesnow command = new CommandFakesnow();
        getCommand("fakesnow").setExecutor(command);
        getCommand("fakesnow").setTabCompleter(command);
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
        if (packetListener != null)
            ProtocolLibrary.getProtocolManager().removePacketListener(packetListener);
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
