package com.redcat.autoshutdown;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * Main plugin class for AutoShutdown.
 * Manages plugin lifecycle, player count monitoring task, and server shutdown execution.
 */
public class AutoShutdownPlugin extends JavaPlugin {

    private int idleCounter = 0;
    private boolean autoShutdownEnabled = true;
    private BukkitTask monitorTask;

    private LanguageManager languageManager;
    private VelocityPinger velocityPinger;

    @Override
    public void onEnable() {
        // Save default config.yml if it does not exist
        saveDefaultConfig();

        // Initialize helper managers
        this.languageManager = new LanguageManager(this);
        this.languageManager.load();

        this.velocityPinger = new VelocityPinger(this);

        // Register command and tab completer
        ShutdownCommand commandExecutor = new ShutdownCommand(this);
        if (getCommand("autoshutdown") != null) {
            getCommand("autoshutdown").setExecutor(commandExecutor);
            getCommand("autoshutdown").setTabCompleter(commandExecutor);
        }

        // Start the periodic player check task
        startMonitorTask();
    }

    @Override
    public void onDisable() {
        // Cancel the running task cleanly on plugin disable
        if (monitorTask != null && !monitorTask.isCancelled()) {
            monitorTask.cancel();
        }
    }

    /**
     * Starts or restarts the asynchronous monitoring task.
     * Runs every 1 minute (1200 ticks) after an initial 1-minute delay.
     */
    public void startMonitorTask() {
        if (monitorTask != null && !monitorTask.isCancelled()) {
            monitorTask.cancel();
        }

        monitorTask = new BukkitRunnable() {
            @Override
            public void run() {
                // Skip counting if automatic shutdown is disabled via command
                if (!autoShutdownEnabled) {
                    return;
                }

                int count = velocityPinger.getCurrentPlayerCount();

                // Proceed only if connection succeeded (count >= 0)
                if (count >= 0) {
                    if (count == 0) {
                        idleCounter++;
                        int threshold = getConfig().getInt("shutdown-delay-minutes", 10);

                        if (idleCounter >= threshold) {
                            String shutdownMsg = languageManager.getMessage("log.shutting-down")
                                    .replace("{threshold}", String.valueOf(threshold));
                            getLogger().info(shutdownMsg);

                            // Switch back to the main server thread to save worlds and shut down safely
                            Bukkit.getScheduler().runTask(AutoShutdownPlugin.this, () -> {
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "save-all");
                                Bukkit.shutdown();
                            });
                        }
                    } else {
                        // Reset counter when at least one player is online on the proxy
                        idleCounter = 0;
                    }
                }
            }
        }.runTaskTimerAsynchronously(this, 1200L, 1200L);
    }

    /**
     * Reloads both config.yml and languages.yml, resets the counter, and restarts the task.
     */
    public void reloadPlugin() {
        reloadConfig();
        languageManager.load();
        idleCounter = 0;
        startMonitorTask();
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    public VelocityPinger getVelocityPinger() {
        return velocityPinger;
    }

    public int getIdleCounter() {
        return idleCounter;
    }

    public boolean isAutoShutdownEnabled() {
        return autoShutdownEnabled;
    }

    /**
     * Updates the automatic shutdown state and resets the idle counter.
     *
     * @param enabled true to enable automatic shutdown, false to disable it
     */
    public void setAutoShutdownEnabled(boolean enabled) {
        this.autoShutdownEnabled = enabled;
        this.idleCounter = 0;
    }
}