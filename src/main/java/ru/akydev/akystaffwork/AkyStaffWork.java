package ru.akydev.akystaffwork;

import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import ru.akydev.akystaffwork.command.StaffCommand;
import ru.akydev.akystaffwork.config.ConfigManager;
import ru.akydev.akystaffwork.database.DatabaseManager;
import ru.akydev.akystaffwork.manager.StaffManager;
import ru.akydev.akystaffwork.manager.GroupManager;
import ru.akydev.akystaffwork.manager.ActionManager;
import ru.akydev.akystaffwork.manager.ProtectionManager;
import ru.akydev.akystaffwork.manager.DiscordManager;
import ru.akydev.akystaffwork.manager.PasswordManager;
import ru.akydev.akystaffwork.hooks.LuckPermsHook;
import ru.akydev.akystaffwork.hooks.PlaceholderAPIHook;
import ru.akydev.akystaffwork.hooks.LiteBansHook;
import ru.akydev.akystaffwork.listener.StaffListener;
import ru.akydev.akystaffwork.listener.ChatListener;
import ru.akydev.akystaffwork.listener.ConnectionListener;

public class AkyStaffWork extends JavaPlugin {
    
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private StaffManager staffManager;
    private GroupManager groupManager;
    private ActionManager actionManager;
    private ProtectionManager protectionManager;
    private DiscordManager discordManager;
    private PasswordManager passwordManager;
    private LuckPermsHook luckPermsHook;
    private PlaceholderAPIHook placeholderAPIHook;
    private LiteBansHook liteBansHook;
    
    @Override
    public void onEnable() {
        getLogger().info("AkyStaffWork starting...");
        
        if (!setupDependencies()) {
            getLogger().severe("Required dependencies not found! Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        initializeManagers();
        registerCommands();
        registerListeners();
        registerPlaceholders();
        
        getLogger().info("AkyStaffWork successfully enabled!");
    }
    
    @Override
    public void onDisable() {
        if (staffManager != null) {
            staffManager.disableAllStaff();
        }
        
        if (databaseManager != null) {
            databaseManager.close();
        }
        
        getLogger().info("AkyStaffWork disabled!");
    }
    
    private boolean setupDependencies() {
        if (Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
            getLogger().warning("LuckPerms not found! Some features may not work.");
            return false;
        }
        
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            getLogger().warning("PlaceholderAPI not found! Placeholders will not work.");
        }
        
        return true;
    }
    
    private void initializeManagers() {
        configManager = new ConfigManager(this);
        configManager.loadConfigs();
        
        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();
        
        luckPermsHook = new LuckPermsHook();
        placeholderAPIHook = new PlaceholderAPIHook();
        liteBansHook = new LiteBansHook(this);
        
        staffManager = new StaffManager(this);
        groupManager = new GroupManager(this);
        actionManager = new ActionManager(this);
        protectionManager = new ProtectionManager(this);
        discordManager = new DiscordManager(this);
        passwordManager = new PasswordManager(this);
    }
    
    private void registerCommands() {
        getCommand("sw").setExecutor(new StaffCommand(this));
    }
    
    private void registerListeners() {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new StaffListener(this), this);
        pm.registerEvents(new ChatListener(this), this);
        pm.registerEvents(new ConnectionListener(this), this);
    }
    
    private void registerPlaceholders() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ru.akydev.akystaffwork.placeholder.StaffPlaceholderExpansion(this).register();
        }
    }
    
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    
    public StaffManager getStaffManager() {
        return staffManager;
    }
    
    public GroupManager getGroupManager() {
        return groupManager;
    }
    
    public ActionManager getActionManager() {
        return actionManager;
    }
    
    public DiscordManager getDiscordManager() {
        return discordManager;
    }

    public LuckPermsHook getLuckPermsHook() {
        return luckPermsHook;
    }
    
    public PasswordManager getPasswordManager() {
        return passwordManager;
    }
    
    public LiteBansHook getLiteBansHook() {
        return liteBansHook;
    }
    
    public PlaceholderAPIHook getPlaceholderAPIHook() {
        return placeholderAPIHook;
    }
}
