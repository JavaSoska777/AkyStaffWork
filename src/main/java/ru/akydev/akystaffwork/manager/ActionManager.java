package ru.akydev.akystaffwork.manager;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.utils.ColorUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ActionManager {
    
    private final AkyStaffWork plugin;
    private final Pattern actionPattern = Pattern.compile("\\[([a-zA-Z_]+)\\](.*)");
    private final Pattern soundPattern = Pattern.compile("([^:]+):(\\d+\\.?\\d*):(\\d+\\.?\\d*)");
    private final Pattern titlePattern = Pattern.compile("([^:]+):(.*)");
    
    public ActionManager(AkyStaffWork plugin) {
        this.plugin = plugin;
    }
    
    public CompletableFuture<Void> executeActions(Player player, List<String> actions, boolean isOnWork) {
        return CompletableFuture.runAsync(() -> {
            if (actions == null || actions.isEmpty()) {
                return;
            }
            
            for (int i = 0; i < actions.size(); i++) {
                String action = actions.get(i);
                executeAction(player, action, isOnWork);
                
                if (i + 1 < actions.size()) {
                    String nextAction = actions.get(i + 1);
                    if (nextAction.startsWith("[delay]")) {
                        try {
                            int delay = Integer.parseInt(nextAction.substring(8).trim());
                            try {
                                Thread.sleep(delay * 50);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                            i++;
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid delay format: " + nextAction);
                        }
                    }
                }
            }
        });
    }
    
    private void executeAction(Player player, String action, boolean isOnWork) {
        Matcher matcher = actionPattern.matcher(action);
        if (!matcher.matches()) {
            return;
        }
        
        String type = matcher.group(1).toLowerCase();
        String value = replacePlaceholders(player, matcher.group(2).trim());
        
        switch (type) {
            case "console":
                executeConsoleCommand(value);
                break;
            case "player":
                executePlayerCommand(player, value);
                break;
            case "broadcast":
                executeBroadcast(value);
                break;
            case "message_to_moderators":
                executeMessageToModerators(value);
                break;
            case "sound":
                executeSound(player, value);
                break;
            case "title":
                executeTitle(player, value);
                break;
            case "actionbar":
                executeActionBar(player, value);
                break;
            case "delay":
                break;
            default:
                plugin.getLogger().warning("Unknown action type: " + type);
        }
    }
    
    private void executeConsoleCommand(String command) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Failed to execute console command: " + command, e);
            }
        });
    }
    
    private void executePlayerCommand(Player player, String command) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                player.performCommand(command);
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Failed to execute player command: " + command, e);
            }
        });
    }
    
    private void executeBroadcast(String message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            String coloredMessage = ColorUtils.colorize(message);
            Bukkit.broadcastMessage(coloredMessage);
        });
    }
    
    private void executeMessageToModerators(String message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            String coloredMessage = ColorUtils.colorize(message);
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (plugin.getGroupManager().canViewStaff(onlinePlayer)) {
                    onlinePlayer.sendMessage(coloredMessage);
                }
            }
        });
    }
    
    private void executeSound(Player player, String soundData) {
        Matcher matcher = soundPattern.matcher(soundData);
        if (!matcher.matches()) {
            return;
        }
        
        try {
            String soundName = matcher.group(1);
            float volume = Float.parseFloat(matcher.group(2));
            float pitch = Float.parseFloat(matcher.group(3));
            
            Bukkit.getScheduler().runTask(plugin, () -> {
                try {
                    Sound sound = Sound.valueOf(soundName.toUpperCase());
                    player.playSound(player.getLocation(), sound, volume, pitch);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid sound: " + soundName);
                }
            });
        } catch (NumberFormatException e) {
            plugin.getLogger().warning("Invalid sound format: " + soundData);
        }
    }
    
    private void executeTitle(Player player, String titleData) {
        Matcher matcher = titlePattern.matcher(titleData);
        if (!matcher.matches()) {
            return;
        }
        
        String title = matcher.group(1);
        String subtitle = matcher.group(2);
        
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.sendTitle(ColorUtils.colorize(title), ColorUtils.colorize(subtitle), 10, 40, 10);
        });
    }
    
    private void executeActionBar(Player player, String message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, 
                new net.md_5.bungee.api.chat.TextComponent(ColorUtils.colorize(message)));
        });
    }
    
    private String replacePlaceholders(Player player, String text) {
        if (text == null) return "";
        
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("%player_name%", player.getName());
        placeholders.put("%player_uuid%", player.getUniqueId().toString());
        placeholders.put("%player_displayname%", player.getDisplayName());
        placeholders.put("%world%", player.getWorld().getName());
        placeholders.put("%server_time%", String.valueOf(System.currentTimeMillis()));
        placeholders.put("%server_name%", Bukkit.getServer().getName() != null ? Bukkit.getServer().getName() : "Minecraft Server");
        
        if (plugin.getLuckPermsHook().isAvailable()) {
            String group = plugin.getLuckPermsHook().getPlayerGroup(player);
            String prefix = plugin.getLuckPermsHook().getPlayerPrefix(player);
            String suffix = plugin.getLuckPermsHook().getPlayerSuffix(player);
            
            placeholders.put("%luckperms_group%", group != null ? group : "default");
            placeholders.put("%luckperms_prefix%", prefix != null ? prefix : "");
            placeholders.put("%luckperms_suffix%", suffix != null ? suffix : "");
        } else {
            placeholders.put("%luckperms_group%", "default");
            placeholders.put("%luckperms_prefix%", "");
            placeholders.put("%luckperms_suffix%", "");
        }
        
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            if (entry.getValue() != null) {
                result = result.replace(entry.getKey(), entry.getValue());
            }
        }
        
        return result;
    }
}
