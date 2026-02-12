package ru.akydev.akystaffwork.command.subcommand;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import java.util.List;

public interface SubCommand {
    
    void execute(Player player, String[] args);
    
    boolean hasPermission(Player player);
    
    default AkyStaffWork getPlugin() {
        return null;
    }
    
    default List<String> onTabComplete(Player player, String[] args) {
        return null;
    }
}
