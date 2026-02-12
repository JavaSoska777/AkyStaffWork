package ru.akydev.akystaffwork.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionsConfig {
    
    private final ConfigManager configManager;
    private Map<String, List<String>> onWorkActions;
    private Map<String, List<String>> offWorkActions;
    private Map<String, Object> placeholderSettings;
    private Map<String, Object> workSettings;
    private Map<String, Object> titleSettings;
    private Map<String, Object> soundSettings;
    
    public ActionsConfig(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public void load() {
        onWorkActions = new HashMap<>();
        offWorkActions = new HashMap<>();
        placeholderSettings = new HashMap<>();
        workSettings = new HashMap<>();
        titleSettings = new HashMap<>();
        soundSettings = new HashMap<>();
        
        if (configManager.getConfig().contains("settings.actions.on-work")) {
            for (String group : configManager.getConfig().getConfigurationSection("settings.actions.on-work").getKeys(false)) {
                onWorkActions.put(group, configManager.getConfig().getStringList("settings.actions.on-work." + group));
            }
        }
        
        if (configManager.getConfig().contains("settings.actions.off-work")) {
            for (String group : configManager.getConfig().getConfigurationSection("settings.actions.off-work").getKeys(false)) {
                offWorkActions.put(group, configManager.getConfig().getStringList("settings.actions.off-work." + group));
            }
        }
        
        if (configManager.getConfig().contains("settings.placeholderapi")) {
            placeholderSettings.putAll(configManager.getConfig().getConfigurationSection("settings.placeholderapi").getValues(false));
        }
        
        if (configManager.getConfig().contains("settings.work")) {
            workSettings.putAll(configManager.getConfig().getConfigurationSection("settings.work").getValues(false));
        }
        
        if (configManager.getConfig().contains("settings.titles")) {
            titleSettings.putAll(configManager.getConfig().getConfigurationSection("settings.titles").getValues(false));
        }
        
        if (configManager.getConfig().contains("settings.sounds")) {
            soundSettings.putAll(configManager.getConfig().getConfigurationSection("settings.sounds").getValues(false));
        }
    }
    
    public List<String> getOnWorkActions(String group) {
        return onWorkActions.getOrDefault(group, null);
    }
    
    public List<String> getOffWorkActions(String group) {
        return offWorkActions.getOrDefault(group, null);
    }
    
    public boolean hasOnWorkActions(String group) {
        return onWorkActions.containsKey(group);
    }
    
    public boolean hasOffWorkActions(String group) {
        return offWorkActions.containsKey(group);
    }
    
    public String getPlaceholderSetting(String key, String defaultValue) {
        Object value = placeholderSettings.get(key);
        return value != null ? String.valueOf(value) : defaultValue;
    }
    
    public boolean getWorkSetting(String key, boolean defaultValue) {
        Object value = workSettings.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return defaultValue;
    }
    
    public List<String> getWorkSettingList(String key) {
        Object value = workSettings.get(key);
        if (value instanceof List) {
            return (List<String>) value;
        }
        return null;
    }
    
    public Map<String, Object> getTitleSettings() {
        return titleSettings;
    }
    
    public Map<String, Object> getSoundSettings() {
        return soundSettings;
    }
    
    public Object getTitleSetting(String key) {
        return titleSettings.get(key);
    }
    
    public Object getSoundSetting(String key) {
        return soundSettings.get(key);
    }
}
