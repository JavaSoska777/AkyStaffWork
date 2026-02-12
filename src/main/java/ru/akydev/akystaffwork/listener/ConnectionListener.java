package ru.akydev.akystaffwork.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.MessagesConfig;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class ConnectionListener implements Listener {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    
    public ConnectionListener(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        if (!plugin.getGroupManager().canUseStaffWork(player)) {
            return;
        }
        
        plugin.getDatabaseManager().getOrCreateUser(player.getUniqueId().toString(), player.getName())
            .thenAccept(user -> {
                plugin.getStaffManager().loadUser(player.getUniqueId())
                    .exceptionally(e -> {
                        plugin.getLogger().log(Level.WARNING, "Failed to load user data for " + player.getName(), e);
                        return null;
                    });
            })
            .exceptionally(e -> {
                plugin.getLogger().log(Level.SEVERE, "Failed to get/create user for " + player.getName(), e);
                return null;
            });
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player)) {
            plugin.getStaffManager().disableWorkMode(player)
                .thenAccept(success -> {
                    if (success) {
                        plugin.getLogger().info("Player " + player.getName() + " was automatically removed from work mode");
                    } else {
                        plugin.getLogger().warning("Failed to remove " + player.getName() + " from work mode");
                    }
                })
                .exceptionally(e -> {
                    plugin.getLogger().log(Level.SEVERE, "Error removing " + player.getName() + " from work mode", e);
                    return null;
                });
        }
    }
}
