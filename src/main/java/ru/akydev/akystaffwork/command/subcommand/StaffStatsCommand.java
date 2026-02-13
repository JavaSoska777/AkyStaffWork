package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.MessagesConfig;
import ru.akydev.akystaffwork.database.StaffUser;
import ru.akydev.akystaffwork.utils.ColorUtils;
import ru.akydev.akystaffwork.utils.TimeFormatter;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class StaffStatsCommand implements SubCommand {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    
    public StaffStatsCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @Override
    public void execute(Player player, String[] args) {
        Player target = player;
        
        if (args.length > 0) {
            if (!plugin.getGroupManager().canViewStaff(player)) {
                player.sendMessage(messagesConfig.getMessage("no-permission"));
                return;
            }
            
            target = plugin.getServer().getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(messagesConfig.getMessage("error-use"));
                return;
            }
        }
        
        String targetName = target.getName();
        final Player finalTarget = target;
        
        CompletableFuture.allOf(
            plugin.getStaffManager().getTotalWorkTime(finalTarget.getUniqueId()),
            plugin.getStaffManager().getBanCount(finalTarget.getUniqueId()),
            plugin.getStaffManager().getMuteCount(finalTarget.getUniqueId()),
            plugin.getStaffManager().getKickCount(finalTarget.getUniqueId()),
            plugin.getStaffManager().getWarningCount(finalTarget.getUniqueId())
        ).thenCompose(v -> {
            return plugin.getStaffManager().getTotalWorkTime(finalTarget.getUniqueId())
                .thenCompose(totalTime -> {
                    return plugin.getStaffManager().getBanCount(finalTarget.getUniqueId())
                        .thenCompose(banCount -> {
                            return plugin.getStaffManager().getMuteCount(finalTarget.getUniqueId())
                                .thenCompose(muteCount -> {
                                    return plugin.getStaffManager().getKickCount(finalTarget.getUniqueId())
                                        .thenCompose(kickCount -> {
                                            return plugin.getStaffManager().getWarningCount(finalTarget.getUniqueId())
                                                .thenApply(warningCount -> {
                                                    sendStatsMessage(player, targetName, totalTime, banCount, muteCount, kickCount, warningCount);
                                                    return null;
                                                });
                                        });
                                });
                        });
                });
        }).exceptionally(e -> {
            plugin.getLogger().log(Level.SEVERE, "Failed to get stats for " + targetName, e);
            player.sendMessage(messagesConfig.getMessage("error-use"));
            return null;
        });
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return plugin.getGroupManager().canUseStaffWork(player);
    }
    
    @Override
    public List<String> onTabComplete(Player player, String[] args) {
        if (args.length == 1 && plugin.getGroupManager().canViewStaff(player)) {
            return plugin.getServer().getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                .sorted()
                .toList();
        }
        return null;
    }
    
    private void sendStatsMessage(Player player, String targetName, long totalTime, 
                                 int banCount, int muteCount, int kickCount, int warningCount) {
        String onWorkText = plugin.getStaffManager().isOnWork(player) ?
            plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("on-work", "&a✅ На работе") :
            plugin.getConfigManager().getActionsConfig().getPlaceholderSetting("off-work", "&c❌ Не на работе");
        
        String timeFormatted = formatTime(totalTime);
        
        player.sendMessage("");
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-title")
            .replace("%player_name%", targetName)));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-time")
            .replace("%akystaffwork_time_in_work%", timeFormatted)));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-bans")
            .replace("%akystaffwork_bans%", String.valueOf(banCount))));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-kicks")
            .replace("%akystaffwork_kicks%", String.valueOf(kickCount))));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-mutes")
            .replace("%akystaffwork_mutes%", String.valueOf(muteCount))));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-warnings")
            .replace("%akystaffwork_warnings%", String.valueOf(warningCount))));
        player.sendMessage(ColorUtils.colorize(messagesConfig.getStatsMessage("stats-current")
            .replace("%akystaffwork_player_work%", onWorkText)));
        player.sendMessage("");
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
