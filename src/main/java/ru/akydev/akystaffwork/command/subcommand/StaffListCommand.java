package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.MessagesConfig;
import ru.akydev.akystaffwork.database.StaffUser;
import ru.akydev.akystaffwork.utils.ColorUtils;
import ru.akydev.akystaffwork.utils.TimeFormatter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class StaffListCommand implements SubCommand {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    
    public StaffListCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @Override
    public void execute(Player player, String[] args) {
        Map<java.util.UUID, ru.akydev.akystaffwork.database.WorkSession> activeSessions = 
            plugin.getStaffManager().getActiveSessions();
        
        if (activeSessions.isEmpty()) {
            player.sendMessage("");
            player.sendMessage(ColorUtils.colorize(messagesConfig.getStaffListMessage("staff-list-header")
                .replace("%count%", "0")));
            player.sendMessage(ColorUtils.colorize(messagesConfig.getStaffListMessage("staff-list-empty")));
            player.sendMessage("");
            return;
        }
        
        player.sendMessage("");
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStaffListMessage("staff-list-header")
            .replace("%count%", String.valueOf(activeSessions.size()))));
        
        for (Map.Entry<java.util.UUID, ru.akydev.akystaffwork.database.WorkSession> entry : activeSessions.entrySet()) {
            java.util.UUID uuid = entry.getKey();
            ru.akydev.akystaffwork.database.WorkSession session = entry.getValue();
            
            Player staffMember = plugin.getServer().getPlayer(uuid);
            if (staffMember != null) {
                plugin.getGroupManager().getPlayerGroup(staffMember).thenAccept(group -> {
                    long sessionTime = TimeFormatter.getCurrentTimeInSeconds() - session.getStartTime();
                    String timeFormatted = formatTime(sessionTime);
                    String groupDisplayName = plugin.getGroupManager().getGroupDisplayName(group);
                    
                    player.sendMessage(ColorUtils.colorize(messagesConfig.getStaffListMessage("staff-list-format")
                        .replace("%player_name%", staffMember.getName())
                        .replace("%group%", groupDisplayName)
                        .replace("%time%", timeFormatted)));
                });
            }
        }
        
        player.sendMessage("");
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return plugin.getGroupManager().canViewStaff(player);
    }
    
    private String formatTime(long seconds) {
        String daysFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.days", "&6{days} &7дн");
        String hoursFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.hours", "&6{hours} &7ч");
        String minutesFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.minutes", "&6{minutes} &7мин");
        String secondsFormat = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.seconds", "&6{seconds} &7сек");
        String separator = plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("time-format.separator", " ");
        
        return TimeFormatter.formatTimeWithUnits(seconds, daysFormat, hoursFormat, minutesFormat, secondsFormat, separator);
    }
}
