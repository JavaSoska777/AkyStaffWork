package ru.akydev.akystaffwork.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.ActionsConfig;
import ru.akydev.akystaffwork.utils.ColorUtils;

public class ChatListener implements Listener {
    
    private final AkyStaffWork plugin;
    private final ActionsConfig actionsConfig;
    
    public ChatListener(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.actionsConfig = plugin.getConfigManager().getActionsConfig();
    }
    
    @EventHandler
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        if (!plugin.getStaffManager().isOnWork(player)) {
            return;
        }
        
        String chatFormat = plugin.getConfigManager().getSettingsConfig().getChatFormat();
        if (chatFormat != null && !chatFormat.isEmpty()) {
            String format = replacePlaceholders(player, chatFormat)
                .replace("{MESSAGE}", event.getMessage());
            
            event.setFormat(ColorUtils.colorize(format));
        }
    }
    
    private String replacePlaceholders(Player player, String text) {
        if (text == null) return "";
        
        String result = text;
        result = result.replace("%player_name%", player.getName());
        result = result.replace("%player_displayname%", player.getDisplayName());
        result = result.replace("%world%", player.getWorld().getName());
        
        if (plugin.getLuckPermsHook().isAvailable()) {
            String prefix = plugin.getLuckPermsHook().getPlayerPrefix(player);
            String suffix = plugin.getLuckPermsHook().getPlayerSuffix(player);
            
            result = result.replace("%luckperms_prefix%", prefix != null ? prefix : "");
            result = result.replace("%luckperms_suffix%", suffix != null ? suffix : "");
        } else {
            result = result.replace("%luckperms_prefix%", "");
            result = result.replace("%luckperms_suffix%", "");
        }
        
        return result;
    }
}
