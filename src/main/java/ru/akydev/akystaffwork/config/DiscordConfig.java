package ru.akydev.akystaffwork.config;

import java.util.HashMap;
import java.util.Map;

public class DiscordConfig {
    
    private final ConfigManager configManager;
    private boolean enabled;
    private String webhookUrl;
    private Map<String, Object> onEnable;
    private Map<String, Object> onDisable;
    
    public DiscordConfig(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public void load() {
        enabled = configManager.getConfig().getBoolean("settings.discord.enabled", false);
        webhookUrl = configManager.getConfig().getString("settings.discord.webhook-url", "");
        
        onEnable = new HashMap<>();
        if (configManager.getConfig().contains("settings.discord.on-enable")) {
            onEnable.putAll(configManager.getConfig().getConfigurationSection("settings.discord.on-enable").getValues(false));
        }
        
        onDisable = new HashMap<>();
        if (configManager.getConfig().contains("settings.discord.on-disable")) {
            onDisable.putAll(configManager.getConfig().getConfigurationSection("settings.discord.on-disable").getValues(false));
        }
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public String getWebhookUrl() {
        return webhookUrl;
    }
    
    public Map<String, Object> getOnEnable() {
        return onEnable;
    }
    
    public Map<String, Object> getOnDisable() {
        return onDisable;
    }
    
    public String getOnEnableValue(String key, String defaultValue) {
        return onEnable.containsKey(key) ? String.valueOf(onEnable.get(key)) : defaultValue;
    }
    
    public String getOnDisableValue(String key, String defaultValue) {
        return onDisable.containsKey(key) ? String.valueOf(onDisable.get(key)) : defaultValue;
    }
}
