package ru.akydev.akystaffwork.manager;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.hooks.LuckPermsHook;

import java.util.concurrent.CompletableFuture;

public class GroupManager {
    
    private final AkyStaffWork plugin;
    private final LuckPermsHook luckPermsHook;
    
    public GroupManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.luckPermsHook = plugin.getLuckPermsHook();
    }
    
    public CompletableFuture<String> getPlayerGroup(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            if (luckPermsHook.isAvailable()) {
                return luckPermsHook.getPlayerGroup(player);
            } else {
                return player.hasPermission("akystaffwork.admin") ? "admin" :
                       player.hasPermission("akystaffwork.moderator") ? "moderator" :
                       player.hasPermission("akystaffwork.helper") ? "helper" :
                       player.hasPermission("akystaffwork.builder") ? "builder" :
                       player.hasPermission("akystaffwork.owner") ? "owner" : "default";
            }
        });
    }
    
    public boolean hasGroupActions(String group, boolean isOnWork) {
        if (isOnWork) {
            return plugin.getConfigManager().getActionsConfig().hasOnWorkActions(group);
        } else {
            return plugin.getConfigManager().getActionsConfig().hasOffWorkActions(group);
        }
    }
    
    public boolean isStaffGroup(String group) {
        return plugin.getConfigManager().getActionsConfig().hasOnWorkActions(group) ||
               plugin.getConfigManager().getActionsConfig().hasOffWorkActions(group);
    }
    
    public String getGroupDisplayName(String group) {
        switch (group.toLowerCase()) {
            case "owner":
                return "Владелец";
            case "admin":
                return "Администратор";
            case "moderator":
                return "Модератор";
            case "helper":
                return "Хелпер";
            case "builder":
                return "Строитель";
            default:
                return group;
        }
    }
    
    public boolean canUseStaffWork(Player player) {
        return player.hasPermission("akystaffwork.use") || player.hasPermission("akystaffwork.*");
    }
    
    public boolean canViewStaff(Player player) {
        return player.hasPermission("akystaffwork.view") || player.hasPermission("akystaffwork.*");
    }
    
    public boolean canReload(Player player) {
        return player.hasPermission("akystaffwork.reload") || player.hasPermission("akystaffwork.*");
    }
    
    public boolean canUpdate(Player player) {
        return player.hasPermission("akystaffwork.update") || player.hasPermission("akystaffwork.*");
    }
    
    public boolean canBypass(Player player) {
        return player.hasPermission("akystaffwork.bypass") || player.hasPermission("akystaffwork.*");
    }
}
