package ru.akydev.akystaffwork.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.command.subcommand.*;
import ru.akydev.akystaffwork.config.MessagesConfig;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StaffCommand implements CommandExecutor, TabCompleter {
    
    private final AkyStaffWork plugin;
    private final MessagesConfig messagesConfig;
    private final Map<String, SubCommand> subcommands;
    
    public StaffCommand(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
        this.subcommands = new HashMap<>();
        
        registerSubcommands();
    }
    
    private void registerSubcommands() {
        subcommands.put("on", new StaffOnCommand(plugin));
        subcommands.put("off", new StaffOffCommand(plugin));
        subcommands.put("stats", new StaffStatsCommand(plugin));
        subcommands.put("list", new StaffListCommand(plugin));
        subcommands.put("reload", new StaffReloadCommand(plugin));
        subcommands.put("help", new StaffHelpCommand(plugin));
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            subcommands.get("help").execute(player, args);
            return true;
        }
        
        String subcommandName = args.length > 0 ? args[0].toLowerCase() : "";
        
        if (subcommandName == null || subcommandName.isEmpty()) {
            player.sendMessage(messagesConfig.getMessage("error-use"));
            return true;
        }
        
        if (!subcommands.containsKey(subcommandName)) {
            player.sendMessage(messagesConfig.getMessage("error-use"));
            return true;
        }
        
        SubCommand subcommand = subcommands.get(subcommandName);
        if (subcommand != null) {
            subcommand.execute(player, Arrays.copyOfRange(args, 1, args.length));
        }
        
        return true;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return null;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            return subcommands.keySet().stream().toList();
        }
        
        String subcommandName = args.length > 0 ? args[0].toLowerCase() : "";
        
        if (subcommandName == null || subcommandName.isEmpty()) {
            return null;
        }
        
        if (subcommands.containsKey(subcommandName)) {
            return subcommands.get(subcommandName).onTabComplete(player, args);
        }
        
        return null;
    }
}
