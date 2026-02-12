package ru.akydev.akystaffwork.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.database.StaffUser;
import ru.akydev.akystaffwork.utils.TimeFormatter;

import java.util.concurrent.CompletableFuture;

public class StaffPlaceholderExpansion extends PlaceholderExpansion {
    
    private final AkyStaffWork plugin;
    
    public StaffPlaceholderExpansion(AkyStaffWork plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public String getIdentifier() {
        return "akystaffwork";
    }
    
    @Override
    public String getAuthor() {
        return "akydev";
    }
    
    @Override
    public String getVersion() {
        return "1.0.0";
    }
    
    @Override
    public boolean canRegister() {
        return true;
    }
    
    @Override
    public boolean persist() {
        return true;
    }
    
    @Override
    public String onPlaceholderRequest(Player player, String identifier) {
        if (player == null) {
            return "";
        }
        
        switch (identifier.toLowerCase()) {
            case "player_work":
                return getPlayerWorkStatus(player);
                
            case "moderators_on_work":
                return String.valueOf(plugin.getStaffManager().getActiveStaffCount());
                
            case "time_in_work":
                return getPlayerTimeInWork(player);
                
            case "bans":
                return getPlayerBans(player);
                
            case "kicks":
                return getPlayerKicks(player);
                
            case "mutes":
                return getPlayerMutes(player);
                
            default:
                return null;
        }
    }
    
    private String getPlayerWorkStatus(Player player) {
        boolean isOnWork = plugin.getStaffManager().isOnWork(player);
        
        if (isOnWork) {
            return plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("on-work", "&a✅ На работе");
        } else {
            return plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("off-work", "&c❌ Не на работе");
        }
    }
    
    private String getPlayerTimeInWork(Player player) {
        try {
            CompletableFuture<Long> totalTimeFuture = plugin.getStaffManager().getTotalWorkTime(player.getUniqueId());
            CompletableFuture<Long> sessionTimeFuture = plugin.getStaffManager().getCurrentSessionTime(player.getUniqueId());
            
            long totalTime = totalTimeFuture.get();
            long sessionTime = sessionTimeFuture.get();
            
            long totalWithCurrent = totalTime + sessionTime;
            
            if (totalWithCurrent == 0) {
                return plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("no-data", "&7Нет данных");
            }
            
            String timeFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-in-work", "{days} {hours} {minutes} {seconds}");
            String daysFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.days", "&6{days} &7дн");
            String hoursFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.hours", "&6{hours} &7ч");
            String minutesFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.minutes", "&6{minutes} &7мин");
            String secondsFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.seconds", "&6{seconds} &7сек");
            String separator = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.separator", " ");
            
            return TimeFormatter.formatTimeWithUnits(totalWithCurrent, daysFormat, hoursFormat, minutesFormat, secondsFormat, separator);
            
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get player time in work: " + e.getMessage());
            return plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("no-data", "&7Нет данных");
        }
    }
    
    private String getPlayerBans(Player player) {
        try {
            CompletableFuture<StaffUser> userFuture = plugin.getDatabaseManager().getUser(player.getUniqueId().toString());
            StaffUser user = userFuture.get();
            
            if (user == null) {
                return "0";
            }
            
            return String.valueOf(user.getBans());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get player bans: " + e.getMessage());
            return "0";
        }
    }
    
    private String getPlayerKicks(Player player) {
        try {
            CompletableFuture<StaffUser> userFuture = plugin.getDatabaseManager().getUser(player.getUniqueId().toString());
            StaffUser user = userFuture.get();
            
            if (user == null) {
                return "0";
            }
            
            return String.valueOf(user.getKicks());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get player kicks: " + e.getMessage());
            return "0";
        }
    }
    
    private String getPlayerMutes(Player player) {
        try {
            CompletableFuture<StaffUser> userFuture = plugin.getDatabaseManager().getUser(player.getUniqueId().toString());
            StaffUser user = userFuture.get();
            
            if (user == null) {
                return "0";
            }
            
            return String.valueOf(user.getMutes());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get player mutes: " + e.getMessage());
            return "0";
        }
    }
}
