package ru.akydev.akystaffwork.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.akydev.akystaffwork.AkyStaffWork;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ConfigManager {
    
    private final AkyStaffWork plugin;
    private FileConfiguration config;
    private File configFile;
    
    private SettingsConfig settingsConfig;
    private DatabaseConfig databaseConfig;
    private DiscordConfig discordConfig;
    private MessagesConfig messagesConfig;
    private ActionsConfig actionsConfig;
    
    public ConfigManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        setupConfig();
    }
    
    private void setupConfig() {
        configFile = new File(plugin.getDataFolder(), "config.yml");
        
        if (!configFile.exists()) {
            plugin.saveResource("config.yml", false);
        }
        
        config = YamlConfiguration.loadConfiguration(configFile);
        
        InputStream defaultStream = plugin.getResource("config.yml");
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultStream));
            config.setDefaults(defaultConfig);
        }
        
        settingsConfig = new SettingsConfig(this);
        databaseConfig = new DatabaseConfig(this);
        discordConfig = new DiscordConfig(this);
        messagesConfig = new MessagesConfig(this);
        actionsConfig = new ActionsConfig(this);
    }
    
    public void loadConfigs() {
        reloadConfig();
        settingsConfig.load();
        databaseConfig.load();
        discordConfig.load();
        messagesConfig.load();
        actionsConfig.load();
    }
    
    public void reloadConfig() {
        if (configFile == null) {
            configFile = new File(plugin.getDataFolder(), "config.yml");
        }
        
        config = YamlConfiguration.loadConfiguration(configFile);
        
        InputStream defaultStream = plugin.getResource("config.yml");
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultStream));
            config.setDefaults(defaultConfig);
        }
    }
    
    public void saveConfig() {
        if (config == null || configFile == null) {
            return;
        }
        
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save config to " + configFile);
        }
    }
    
    public FileConfiguration getConfig() {
        return config;
    }
    
    public SettingsConfig getSettingsConfig() {
        return settingsConfig;
    }
    
    public DatabaseConfig getDatabaseConfig() {
        return databaseConfig;
    }
    
    public DiscordConfig getDiscordConfig() {
        return discordConfig;
    }
    
    public MessagesConfig getMessagesConfig() {
        return messagesConfig;
    }
    
    public ActionsConfig getActionsConfig() {
        return actionsConfig;
    }
    
    public AkyStaffWork getPlugin() {
        return plugin;
    }
}
