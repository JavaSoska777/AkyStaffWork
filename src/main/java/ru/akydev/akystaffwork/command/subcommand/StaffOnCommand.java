package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.ActionsConfig;
import ru.akydev.akystaffwork.config.MessagesConfig;
import ru.akydev.akystaffwork.utils.ColorUtils;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class StaffOnCommand implements SubCommand {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    private final ActionsConfig actionsConfig;
    
    public StaffOnCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
        this.actionsConfig = plugin.getConfigManager().getActionsConfig();
    }
    
    @Override
    public void execute(Player player, String[] args) {
        if (plugin.getStaffManager().isOnWork(player)) {
            player.sendMessage(messagesConfig.getMessage("already-worked"));
            playErrorSound(player);
            return;
        }
        
        if (!isInAllowedWorld(player)) {
            player.sendMessage(messagesConfig.getMessage("wrong-world"));
            playErrorSound(player);
            return;
        }
        
        UUID playerUuid = player.getUniqueId();
        String playerName = player.getName();
        
        plugin.getPasswordManager().hasPassword(playerUuid).thenAccept(hasPassword -> {
            if (!hasPassword) {
                plugin.getPasswordManager().generatePassword(playerUuid).thenAccept(password -> {
                    if (password != null) {
                        player.sendMessage(messagesConfig.getMessage("password-generated")
                            .replace("%password%", password));
                        playInfoSound(player);
                    } else {
                        player.sendMessage(messagesConfig.getMessage("error-use"));
                        playErrorSound(player);
                    }
                });
                return;
            }
            
            if (args.length == 0) {
                player.sendMessage(messagesConfig.getMessage("password-required"));
                playErrorSound(player);
                return;
            }
            
            String inputPassword = args[0];
            
            plugin.getPasswordManager().validatePassword(playerUuid, inputPassword).thenAccept(isValid -> {
                if (!isValid) {
                    player.sendMessage(messagesConfig.getMessage("password-incorrect"));
                    playErrorSound(player);
                    return;
                }
                
                proceedWithWorkMode(player, args.length > 1 ? 
                    java.util.Arrays.copyOfRange(args, 1, args.length) : new String[0]);
            });
        });
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return plugin.getGroupManager().canUseStaffWork(player);
    }
    
    private boolean isInAllowedWorld(Player player) {
        List<String> allowedWorlds = actionsConfig.getWorkSettingList("allowed-worlds");
        if (allowedWorlds == null || allowedWorlds.isEmpty()) {
            return true;
        }
        
        return allowedWorlds.contains(player.getWorld().getName());
    }
    
    private void showTitle(Player player, boolean enable) {
        String key = enable ? "on-enable-work" : "on-disable-work";
        Object titleSettings = actionsConfig.getTitleSetting(key);
        
        if (titleSettings instanceof java.util.Map) {
            java.util.Map<?, ?> settings = (java.util.Map<?, ?>) titleSettings;
            
            if (Boolean.TRUE.equals(settings.get("enabled"))) {
                String title = ColorUtils.colorize(settings.get("title") != null ? settings.get("title").toString() : "");
                String subtitle = ColorUtils.colorize(settings.get("subtitle") != null ? settings.get("subtitle").toString() : "");
                int fadeIn = settings.get("fade-in") instanceof Number ? ((Number) settings.get("fade-in")).intValue() : 10;
                int stay = settings.get("stay") instanceof Number ? ((Number) settings.get("stay")).intValue() : 40;
                int fadeOut = settings.get("fade-out") instanceof Number ? ((Number) settings.get("fade-out")).intValue() : 10;
                
                player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
            }
        }
    }
    
    private void playSuccessSound(Player player) {
        Object soundSettings = actionsConfig.getSoundSetting("success");
        if (soundSettings instanceof java.util.Map) {
            java.util.Map<?, ?> settings = (java.util.Map<?, ?>) soundSettings;
            
            if (Boolean.TRUE.equals(settings.get("enabled"))) {
                try {
                    String soundName = settings.get("sound") != null ? settings.get("sound").toString() : "";
                    float volume = settings.get("volume") instanceof Number ? ((Number) settings.get("volume")).floatValue() : 0.5f;
                    float pitch = settings.get("pitch") instanceof Number ? ((Number) settings.get("pitch")).floatValue() : 1.0f;
                    
                    Sound sound = Sound.valueOf(soundName.toUpperCase());
                    player.playSound(player.getLocation(), sound, volume, pitch);
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to play success sound: " + e.getMessage());
                }
            }
        }
    }
    
    private void proceedWithWorkMode(Player player, String[] remainingArgs) {
        plugin.getGroupManager().getPlayerGroup(player).thenAccept(group -> {
            if (!plugin.getGroupManager().hasGroupActions(group, true)) {
                player.sendMessage(messagesConfig.getMessage("no-group")
                    .replace("%group%", group));
                playErrorSound(player);
                return;
            }
            
            plugin.getStaffManager().enableWorkMode(player).thenAccept(success -> {
                if (success) {
                    List<String> actions = actionsConfig.getOnWorkActions(group);
                    if (actions != null && !actions.isEmpty()) {
                        plugin.getActionManager().executeActions(player, actions, true);
                    }
                    
                    showTitle(player, true);
                    playSuccessSound(player);
                    
                    plugin.getDiscordManager().sendWorkEnableMessage(player)
                        .exceptionally(e -> {
                            plugin.getLogger().log(Level.WARNING, "Failed to send Discord message", e);
                            return null;
                        });
                    
                } else {
                    player.sendMessage(messagesConfig.getMessage("error-use"));
                    playErrorSound(player);
                }
            });
        });
    }
    
    private void playInfoSound(Player player) {
        Object soundSettings = actionsConfig.getSoundSetting("info");
        if (soundSettings instanceof java.util.Map) {
            java.util.Map<?, ?> settings = (java.util.Map<?, ?>) soundSettings;
            
            if (Boolean.TRUE.equals(settings.get("enabled"))) {
                try {
                    String soundName = settings.get("sound") != null ? settings.get("sound").toString() : "NOTE_PLING";
                    float volume = settings.get("volume") instanceof Number ? ((Number) settings.get("volume")).floatValue() : 0.5f;
                    float pitch = settings.get("pitch") instanceof Number ? ((Number) settings.get("pitch")).floatValue() : 1.0f;
                    
                    Sound sound = Sound.valueOf(soundName.toUpperCase());
                    player.playSound(player.getLocation(), sound, volume, pitch);
                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "Failed to play info sound", e);
                }
            }
        }
    }
    
    private void playErrorSound(Player player) {
        Object soundSettings = actionsConfig.getSoundSetting("error");
        if (soundSettings instanceof java.util.Map) {
            java.util.Map<?, ?> settings = (java.util.Map<?, ?>) soundSettings;
            
            if (Boolean.TRUE.equals(settings.get("enabled"))) {
                try {
                    String soundName = settings.get("sound") != null ? settings.get("sound").toString() : "NOTE_BASS";
                    float volume = settings.get("volume") instanceof Number ? ((Number) settings.get("volume")).floatValue() : 0.5f;
                    float pitch = settings.get("pitch") instanceof Number ? ((Number) settings.get("pitch")).floatValue() : 1.0f;
                    
                    Sound sound = Sound.valueOf(soundName.toUpperCase());
                    player.playSound(player.getLocation(), sound, volume, pitch);
                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "Failed to play error sound", e);
                }
            }
        }
    }
}
