package ru.akydev.akystaffwork.manager;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.ActionsConfig;
import ru.akydev.akystaffwork.config.MessagesConfig;

import java.util.List;

public class ProtectionManager implements Listener {
    
    private final AkyStaffWork plugin;
    private final ActionsConfig actionsConfig;
    private final MessagesConfig messagesConfig;
    
    public ProtectionManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.actionsConfig = plugin.getConfigManager().getActionsConfig();
        this.messagesConfig = plugin.getConfigManager().getMessagesConfig();
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-break-block", true)) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("block-break-on-work"));
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-place-block", true)) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("block-place-on-work"));
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();
            
            if (plugin.getStaffManager().isOnWork(damager) && 
                !plugin.getGroupManager().canBypass(damager) &&
                actionsConfig.getWorkSetting("disable-entity-damage", true)) {
                
                event.setCancelled(true);
                damager.sendMessage(messagesConfig.getMessage("entity-damage-on-work"));
            }
        }
        
        if (event.getEntity() instanceof Player) {
            Player victim = (Player) event.getEntity();
            
            if (plugin.getStaffManager().isOnWork(victim) && 
                actionsConfig.getWorkSetting("disable-taking-damage", true)) {
                
                event.setCancelled(true);
                if (event.getDamager() instanceof Player) {
                    event.getDamager().sendMessage(messagesConfig.getMessage("damager-damage-on-work"));
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            
            if (plugin.getStaffManager().isOnWork(player) && 
                actionsConfig.getWorkSetting("disable-taking-damage", true) &&
                !(event instanceof EntityDamageByEntityEvent)) {
                
                event.setCancelled(true);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            
            if (plugin.getStaffManager().isOnWork(player) && 
                !plugin.getGroupManager().canBypass(player) &&
                actionsConfig.getWorkSetting("disable-pickup-item", false)) {
                
                event.setCancelled(true);
                player.sendMessage(messagesConfig.getMessage("pickup-item-on-work"));
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryInteract(InventoryInteractEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            
            if (plugin.getStaffManager().isOnWork(player) && 
                !plugin.getGroupManager().canBypass(player) &&
                actionsConfig.getWorkSetting("disable-inventory-interact", false)) {
                
                event.setCancelled(true);
                player.sendMessage(messagesConfig.getMessage("inventory-interact-on-work"));
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            
            if (plugin.getStaffManager().isOnWork(player) && 
                !plugin.getGroupManager().canBypass(player) &&
                actionsConfig.getWorkSetting("disable-inventory-interact", false)) {
                
                event.setCancelled(true);
                player.sendMessage(messagesConfig.getMessage("inventory-interact-on-work"));
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-item-use", false) &&
            event.getItem() != null) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("item-use-on-work"));
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-item-use", false)) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("item-use-on-work"));
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-chat", false)) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("chat-on-work"));
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String command = event.getMessage().substring(1).toLowerCase().split(" ")[0];
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player)) {
            
            List<String> blockedCommands = actionsConfig.getWorkSettingList("blocked-commands");
            if (blockedCommands != null && blockedCommands.contains(command)) {
                event.setCancelled(true);
                player.sendMessage(messagesConfig.getMessage("command-blocked")
                    .replace("%command%", command));
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getStaffManager().isOnWork(player) && 
            !plugin.getGroupManager().canBypass(player) &&
            actionsConfig.getWorkSetting("disable-pickup-item", false)) {
            
            event.setCancelled(true);
            player.sendMessage(messagesConfig.getMessage("pickup-item-on-work"));
        }
    }
}
