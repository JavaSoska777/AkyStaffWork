package ru.akydev.akystaffwork.manager;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.utils.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PasswordManager {
    
    private final AkyStaffWork plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final Map<String, String> passwordCache;
    
    public PasswordManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        this.passwordCache = new ConcurrentHashMap<>();
        loadDataFile();
    }
    
    private void loadDataFile() {
        if (!dataFile.exists()) {
            plugin.saveResource("data.yml", false);
        }
        
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadPasswordsToCache();
    }
    
    private void loadPasswordsToCache() {
        passwordCache.clear();
        
        if (dataConfig.contains("passwords")) {
            for (String playerName : dataConfig.getConfigurationSection("passwords").getKeys(false)) {
                String password = dataConfig.getString("passwords." + playerName);
                if (password != null) {
                    passwordCache.put(playerName.toLowerCase(), password);
                }
            }
        }
        
        plugin.getLogger().info("Loaded " + passwordCache.size() + " passwords to cache.");
    }
    
    public CompletableFuture<String> generatePassword(UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(playerUuid);
            if (player == null) {
                return null;
            }
            
            String playerName = player.getName();
            String password = generateRandomPassword();
            
            passwordCache.put(playerName.toLowerCase(), password);
            dataConfig.set("passwords." + playerName, password);
            
            try {
                dataConfig.save(dataFile);
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to save password for " + playerName, e);
                return null;
            }
            
            return password;
        });
    }
    
    public CompletableFuture<Boolean> validatePassword(UUID playerUuid, String inputPassword) {
        return CompletableFuture.supplyAsync(() -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(playerUuid);
            if (player == null) {
                return false;
            }
            
            String playerName = player.getName().toLowerCase();
            String storedPassword = passwordCache.get(playerName);
            
            if (storedPassword == null) {
                storedPassword = dataConfig.getString("passwords." + player.getName());
                if (storedPassword != null) {
                    passwordCache.put(playerName, storedPassword);
                }
            }
            
            return storedPassword != null && storedPassword.equals(inputPassword);
        });
    }
    
    public CompletableFuture<Boolean> hasPassword(UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(playerUuid);
            if (player == null) {
                return false;
            }
            
            String playerName = player.getName().toLowerCase();
            
            if (passwordCache.containsKey(playerName)) {
                return true;
            }
            
            return dataConfig.contains("passwords." + player.getName());
        });
    }
    
    public CompletableFuture<Boolean> removePassword(UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(playerUuid);
            if (player == null) {
                return false;
            }
            
            String playerName = player.getName();
            passwordCache.remove(playerName.toLowerCase());
            dataConfig.set("passwords." + playerName, null);
            
            try {
                dataConfig.save(dataFile);
                return true;
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to remove password for " + playerName, e);
                return false;
            }
        });
    }
    
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < 8; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        
        return password.toString();
    }
    
    public void reloadPasswords() {
        loadDataFile();
    }
    
    public Map<String, String> getPasswordCache() {
        return new ConcurrentHashMap<>(passwordCache);
    }
}
