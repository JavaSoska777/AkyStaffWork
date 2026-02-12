package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.MessagesConfig;

public class StaffReloadCommand implements SubCommand {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    
    public StaffReloadCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @Override
    public void execute(Player player, String[] args) {
        try {
            plugin.getConfigManager().loadConfigs();
            player.sendMessage(messagesConfig.getMessage("reload"));
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to reload configuration: " + e.getMessage());
            player.sendMessage(messagesConfig.getMessage("error-use"));
        }
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return plugin.getGroupManager().canReload(player);
    }
}
