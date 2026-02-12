package ru.akydev.akystaffwork.hooks;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;

public class PlaceholderAPIHook {
    
    private final AkyStaffWork plugin;
    private boolean available;
    
    public PlaceholderAPIHook() {
        this.plugin = null;
        this.available = false;
    }
    
    public PlaceholderAPIHook(AkyStaffWork plugin) {
        this.plugin = plugin;
        setupPlaceholderAPI();
    }
    
    private void setupPlaceholderAPI() {
        try {
            Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            available = true;
            if (plugin != null) {
                plugin.getLogger().info("PlaceholderAPI integration enabled!");
            }
        } catch (ClassNotFoundException e) {
            available = false;
            if (plugin != null) {
                plugin.getLogger().warning("PlaceholderAPI not found! Placeholders will not work.");
            }
        }
    }
    
    public boolean isAvailable() {
        return available;
    }
    
    public String setPlaceholders(Player player, String text) {
        if (!isAvailable() || text == null) {
            return text;
        }
        
        try {
            return PlaceholderAPI.setPlaceholders(player, text);
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to set placeholders: " + e.getMessage());
            }
            return text;
        }
    }
    
    public String setBracketPlaceholders(Player player, String text) {
        if (!isAvailable() || text == null) {
            return text;
        }
        
        try {
            return PlaceholderAPI.setBracketPlaceholders(player, text);
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to set bracket placeholders: " + e.getMessage());
            }
            return text;
        }
    }
    
    public boolean register() {
        return available;
    }
}
