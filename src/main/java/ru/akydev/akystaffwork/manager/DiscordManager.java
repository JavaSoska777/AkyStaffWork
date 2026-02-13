package ru.akydev.akystaffwork.manager;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.DiscordConfig;
import ru.akydev.akystaffwork.utils.WebhookMessage;
import ru.akydev.akystaffwork.utils.WebhookUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class DiscordManager {
    
    private final AkyStaffWork plugin;
    private final DiscordConfig discordConfig;
    
    public DiscordManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.discordConfig = plugin.getConfigManager().getDiscordConfig();
    }
    
    public CompletableFuture<Boolean> sendWorkEnableMessage(Player player) {
        if (!discordConfig.isEnabled() || discordConfig.getWebhookUrl().isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, String> placeholders = createPlaceholders(player);
                
                WebhookMessage message = buildWebhookMessage(
                    discordConfig.getOnEnableValue("title", ""),
                    discordConfig.getOnEnableValue("description", ""),
                    discordConfig.getOnEnableValue("color", "00FF00"),
                    discordConfig.getOnEnableValue("author-name", ""),
                    discordConfig.getOnEnableValue("author-icon-url", ""),
                    discordConfig.getOnEnableValue("author-url", ""),
                    discordConfig.getOnEnableValue("thumbnail-url", ""),
                    discordConfig.getOnEnableValue("image-url", ""),
                    discordConfig.getOnEnableValue("footer-text", ""),
                    discordConfig.getOnEnableValue("footer-icon-url", ""),
                    Boolean.parseBoolean(discordConfig.getOnEnableValue("timestamp", "false")),
                    placeholders
                );
                
                return WebhookUtils.sendWebhookMessage(
                    discordConfig.getWebhookUrl(),
                    message
                ).get();
                
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to send Discord work enable message", e);
                return false;
            }
        });
    }
    
    public CompletableFuture<Boolean> sendWorkDisableMessage(Player player) {
        if (!discordConfig.isEnabled() || discordConfig.getWebhookUrl().isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, String> placeholders = createPlaceholders(player);
                
                WebhookMessage message = buildWebhookMessage(
                    discordConfig.getOnDisableValue("title", ""),
                    discordConfig.getOnDisableValue("description", ""),
                    discordConfig.getOnDisableValue("color", "FF0000"),
                    discordConfig.getOnDisableValue("author-name", ""),
                    discordConfig.getOnDisableValue("author-icon-url", ""),
                    discordConfig.getOnDisableValue("author-url", ""),
                    discordConfig.getOnDisableValue("thumbnail-url", ""),
                    discordConfig.getOnDisableValue("image-url", ""),
                    discordConfig.getOnDisableValue("footer-text", ""),
                    discordConfig.getOnDisableValue("footer-icon-url", ""),
                    Boolean.parseBoolean(discordConfig.getOnDisableValue("timestamp", "false")),
                    placeholders
                );
                
                return WebhookUtils.sendWebhookMessage(
                    discordConfig.getWebhookUrl(),
                    message
                ).get();
                
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to send Discord work disable message", e);
                return false;
            }
        });
    }
    
    private Map<String, String> createPlaceholders(Player player) {
        Map<String, String> placeholders = new HashMap<>();
        
        placeholders.put("%player_name%", player.getName());
        placeholders.put("%player_uuid%", player.getUniqueId().toString());
        placeholders.put("%player_displayname%", player.getDisplayName());
        placeholders.put("%world%", player.getWorld().getName());
        placeholders.put("%server_time%", String.valueOf(System.currentTimeMillis()));
        placeholders.put("%server_name%", plugin.getServer().getName() != null ? plugin.getServer().getName() : "Minecraft Server");
        
        if (plugin.getLuckPermsHook().isAvailable()) {
            String group = plugin.getLuckPermsHook().getPlayerGroup(player);
            placeholders.put("%luckperms_group%", group != null ? group : "default");
        } else {
            placeholders.put("%luckperms_group%", "default");
        }
        
        placeholders.put("%akystaffwork_player_work%", 
            plugin.getStaffManager().isOnWork(player) ? 
            plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("on-work", "&a✅ На работе") :
            plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("off-work", "&c❌ Не на работе"));
        
        plugin.getStaffManager().getTotalWorkTime(player.getUniqueId()).thenAccept(totalTime -> {
            placeholders.put("%akystaffwork_time_in_work%", formatTime(totalTime));
        });
        
        return placeholders;
    }
    
    private WebhookMessage buildWebhookMessage(String title, String description, String color,
                                                   String authorName, String authorIconUrl, String authorUrl,
                                                   String thumbnailUrl, String imageUrl,
                                                   String footerText, String footerIconUrl,
                                                   boolean timestamp, Map<String, String> placeholders) {
        
        return new WebhookMessage(
            replacePlaceholders(title, placeholders),
            replacePlaceholders(description, placeholders),
            color,
            replacePlaceholders(authorName, placeholders),
            replacePlaceholders(authorIconUrl, placeholders),
            replacePlaceholders(authorUrl, placeholders),
            replacePlaceholders(thumbnailUrl, placeholders),
            replacePlaceholders(imageUrl, placeholders),
            replacePlaceholders(footerText, placeholders),
            replacePlaceholders(footerIconUrl, placeholders),
            timestamp
        );
    }
    
    private String replacePlaceholders(String text, Map<String, String> placeholders) {
        if (text == null) return "";
        
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            if (entry.getValue() != null) {
                result = result.replace(entry.getKey(), entry.getValue());
            }
        }
        
        return result;
    }
    
    private String formatTime(long seconds) {
        String daysFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.days", "&6{days} &7дн");
        String hoursFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.hours", "&6{hours} &7ч");
        String minutesFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.minutes", "&6{minutes} &7мин");
        String secondsFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.seconds", "&6{seconds} &7сек");
        String separator = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.separator", " ");
        
        return ru.akydev.akystaffwork.utils.TimeFormatter.formatTimeWithUnits(
            seconds, daysFormat, hoursFormat, minutesFormat, secondsFormat, separator);
    }
    
    public boolean isEnabled() {
        return discordConfig.isEnabled();
    }
    
    public boolean hasValidWebhook() {
        return discordConfig.isEnabled() && !discordConfig.getWebhookUrl().isEmpty();
    }
}
