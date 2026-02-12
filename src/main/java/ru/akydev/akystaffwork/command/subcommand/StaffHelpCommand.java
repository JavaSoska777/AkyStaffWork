package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.MessagesConfig;
import ru.akydev.akystaffwork.utils.ColorUtils;

import java.util.List;

public class StaffHelpCommand implements SubCommand {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    
    public StaffHelpCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @Override
    public void execute(Player player, String[] args) {
        List<String> helpMessages = messagesConfig.getHelp();
        
        for (String message : helpMessages) {
            player.sendMessage(ColorUtils.colorize(message));
        }
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return plugin.getGroupManager().canUseStaffWork(player);
    }
}
