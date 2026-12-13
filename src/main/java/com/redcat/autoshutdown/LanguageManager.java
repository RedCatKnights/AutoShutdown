package com.redcat.autoshutdown;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Handles loading and retrieving externalized messages from languages.yml.
 */
public class LanguageManager {

    private final AutoShutdownPlugin plugin;
    private File languagesFile;
    private FileConfiguration languagesConfig;

    public LanguageManager(AutoShutdownPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Creates languages.yml in the plugin data folder if missing and loads its contents.
     */
    public void load() {
        languagesFile = new File(plugin.getDataFolder(), "languages.yml");
        if (!languagesFile.exists()) {
            plugin.saveResource("languages.yml", false);
        }
        languagesConfig = YamlConfiguration.loadConfiguration(languagesFile);

        // Bind embedded languages.yml as fallback defaults in case keys are missing
        InputStream defaultStream = plugin.getResource("languages.yml");
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defaultStream, StandardCharsets.UTF_8));
            languagesConfig.setDefaults(defaultConfig);
        }
    }

    /**
     * Retrieves a single message string by key.
     *
     * @param key Configuration path in languages.yml
     * @return Message string, or a missing-key notice if undefined
     */
    public String getMessage(String key) {
        if (languagesConfig == null) {
            return "Missing message: " + key;
        }
        String msg = languagesConfig.getString(key);
        return (msg != null) ? msg : "Missing message: " + key;
    }

    /**
     * Retrieves a list of message strings by key (e.g., multi-line help text).
     *
     * @param key Configuration path in languages.yml
     * @return List of message strings
     */
    public List<String> getMessageList(String key) {
        if (languagesConfig == null) {
            return Collections.singletonList("Missing message list: " + key);
        }
        List<String> list = languagesConfig.getStringList(key);
        return (!list.isEmpty()) ? list : Collections.singletonList("Missing message list: " + key);
    }
}