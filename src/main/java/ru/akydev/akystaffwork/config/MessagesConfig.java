package ru.akydev.akystaffwork.config;

import ru.akydev.akystaffwork.utils.ColorUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessagesConfig {
    
    private final ConfigManager configManager;
    private Map<String, String> messages;
    private List<String> help;
    private Map<String, String> stats;
    private Map<String, String> staffList;
    
    public MessagesConfig(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public void load() {
        messages = new HashMap<>();
        if (configManager.getConfig().contains("messages")) {
            for (String key : configManager.getConfig().getConfigurationSection("messages").getKeys(false)) {
                if (!key.equals("help") && !key.equals("stats-title") && !key.equals("stats-time") && 
                    !key.equals("stats-bans") && !key.equals("stats-kicks") && !key.equals("stats-mutes") && 
                    !key.equals("stats-current") && !key.equals("staff-list-header") && 
                    !key.equals("staff-list-format") && !key.equals("staff-list-empty")) {
                    messages.put(key, ColorUtils.colorize(configManager.getConfig().getString("messages." + key)));
                }
            }
        }
        
        help = configManager.getConfig().getStringList("messages.help");
        stats = new HashMap<>();
        staffList = new HashMap<>();
        
        if (configManager.getConfig().contains("messages")) {
            for (String key : configManager.getConfig().getConfigurationSection("messages").getKeys(false)) {
                String value = configManager.getConfig().getString("messages." + key);
                if (value != null) {
                    if (key.startsWith("stats-")) {
                        stats.put(key, ColorUtils.colorize(value));
                    } else if (key.startsWith("staff-list-")) {
                        staffList.put(key, ColorUtils.colorize(value));
                    }
                }
            }
        }
    }
    
    public String getMessage(String key) {
        String message = messages.getOrDefault(key, "Message not found: " + key);
        return message.replace("{PREFIX}", getPrefix());
    }
    
    public String getMessage(String key, Map<String, String> placeholders) {
        String message = getMessage(key);
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace(entry.getKey(), entry.getValue());
            }
        }
        return message;
    }
    
    public List<String> getHelp() {
        return help;
    }
    
    public String getStatsMessage(String key) {
        return stats.getOrDefault(key, "Stats message not found: " + key);
    }
    
    public String getStaffListMessage(String key) {
        return staffList.getOrDefault(key, "Staff list message not found: " + key);
    }
    
    public String getPrefix() {
        return configManager.getSettingsConfig().getPrefix();
    }
}
