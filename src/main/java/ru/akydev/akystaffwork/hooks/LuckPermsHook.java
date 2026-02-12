package ru.akydev.akystaffwork.hooks;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;

import java.util.concurrent.CompletableFuture;

public class LuckPermsHook {
    
    private final AkyStaffWork plugin;
    private LuckPerms luckPerms;
    private boolean available;
    
    public LuckPermsHook() {
        this.plugin = null;
        this.available = false;
    }
    
    public LuckPermsHook(AkyStaffWork plugin) {
        this.plugin = plugin;
        setupLuckPerms();
    }
    
    private void setupLuckPerms() {
        try {
            luckPerms = LuckPermsProvider.get();
            available = true;
            if (plugin != null) {
                plugin.getLogger().info("LuckPerms integration enabled!");
            }
        } catch (Exception e) {
            available = false;
            if (plugin != null) {
                plugin.getLogger().warning("LuckPerms not found! Some features may not work.");
            }
        }
    }
    
    public boolean isAvailable() {
        return available && luckPerms != null;
    }
    
    public String getPlayerGroup(Player player) {
        if (!isAvailable()) {
            return "default";
        }
        
        try {
            User user = luckPerms.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return "default";
            }
            
            return user.getPrimaryGroup();
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to get player group: " + e.getMessage());
            }
            return "default";
        }
    }
    
    public String getPlayerPrefix(Player player) {
        if (!isAvailable()) {
            return "";
        }
        
        try {
            User user = luckPerms.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return "";
            }
            
            QueryOptions queryOptions = luckPerms.getContextManager().getQueryOptions(player);
            return user.getCachedData().getMetaData(queryOptions).getPrefix();
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to get player prefix: " + e.getMessage());
            }
            return "";
        }
    }
    
    public String getPlayerSuffix(Player player) {
        if (!isAvailable()) {
            return "";
        }
        
        try {
            User user = luckPerms.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return "";
            }
            
            QueryOptions queryOptions = luckPerms.getContextManager().getQueryOptions(player);
            return user.getCachedData().getMetaData(queryOptions).getSuffix();
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to get player suffix: " + e.getMessage());
            }
            return "";
        }
    }
    
    public boolean hasPermission(Player player, String permission) {
        if (!isAvailable()) {
            return player.hasPermission(permission);
        }
        
        try {
            User user = luckPerms.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return player.hasPermission(permission);
            }
            
            QueryOptions queryOptions = luckPerms.getContextManager().getQueryOptions(player);
            return user.getCachedData().getPermissionData(queryOptions).checkPermission(permission).asBoolean();
        } catch (Exception e) {
            if (plugin != null) {
                plugin.getLogger().warning("Failed to check permission: " + e.getMessage());
            }
            return player.hasPermission(permission);
        }
    }
}
