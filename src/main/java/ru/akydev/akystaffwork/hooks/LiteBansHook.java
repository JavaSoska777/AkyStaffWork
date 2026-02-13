package ru.akydev.akystaffwork.hooks;

import org.bukkit.Bukkit;
import ru.akydev.akystaffwork.AkyStaffWork;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class LiteBansHook {
    
    private final AkyStaffWork plugin;
    private boolean enabled = false;
    private Object liteBansAPI;
    
    public LiteBansHook(AkyStaffWork plugin) {
        this.plugin = plugin;
        checkLiteBans();
    }
    
    private void checkLiteBans() {
        if (Bukkit.getPluginManager().getPlugin("LiteBans") != null) {
            try {
                Class<?> liteBansClass = Class.forName("litebans.api.Database");
                liteBansAPI = liteBansClass.getMethod("get").invoke(null);
                enabled = true;
                plugin.getLogger().info("LiteBans found! Statistics integration enabled.");
            } catch (Exception e) {
                plugin.getLogger().warning("LiteBans found but API initialization failed: " + e.getMessage());
                enabled = false;
            }
        } else {
            plugin.getLogger().info("LiteBans not found. Statistics integration disabled.");
        }
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public CompletableFuture<Integer> getBanCount(UUID uuid) {
        if (!enabled) {
            return CompletableFuture.completedFuture(0);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String query = "SELECT COUNT(*) FROM {bans} WHERE uuid = ? AND active = 1";
                
                Connection connection = getConnection();
                if (connection == null) {
                    return 0;
                }
                
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, uuid.toString());
                    
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            return resultSet.getInt(1);
                        }
                    }
                } finally {
                    connection.close();
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get ban count for " + uuid, e);
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getMuteCount(UUID uuid) {
        if (!enabled) {
            return CompletableFuture.completedFuture(0);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String query = "SELECT COUNT(*) FROM {mutes} WHERE uuid = ? AND active = 1";
                
                Connection connection = getConnection();
                if (connection == null) {
                    return 0;
                }
                
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, uuid.toString());
                    
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            return resultSet.getInt(1);
                        }
                    }
                } finally {
                    connection.close();
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get mute count for " + uuid, e);
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getKickCount(UUID uuid) {
        if (!enabled) {
            return CompletableFuture.completedFuture(0);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String query = "SELECT COUNT(*) FROM {history} WHERE uuid = ? AND reason = 'kick'";
                
                Connection connection = getConnection();
                if (connection == null) {
                    return 0;
                }
                
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, uuid.toString());
                    
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            return resultSet.getInt(1);
                        }
                    }
                } finally {
                    connection.close();
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get kick count for " + uuid, e);
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getWarningCount(UUID uuid) {
        if (!enabled) {
            return CompletableFuture.completedFuture(0);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String query = "SELECT COUNT(*) FROM {warnings} WHERE uuid = ? AND active = 1";
                
                Connection connection = getConnection();
                if (connection == null) {
                    return 0;
                }
                
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, uuid.toString());
                    
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            return resultSet.getInt(1);
                        }
                    }
                } finally {
                    connection.close();
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get warning count for " + uuid, e);
            }
            return 0;
        });
    }
    
    public CompletableFuture<Long> getTotalPunishmentTime(UUID uuid) {
        if (!enabled) {
            return CompletableFuture.completedFuture(0L);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            long totalTime = 0L;
            
            try {
                Connection connection = getConnection();
                if (connection == null) {
                    return 0L;
                }
                
                try {
                    String banQuery = "SELECT SUM(duration) FROM {bans} WHERE uuid = ? AND active = 1 AND duration > 0";
                    String muteQuery = "SELECT SUM(duration) FROM {mutes} WHERE uuid = ? AND active = 1 AND duration > 0";
                    
                    try (PreparedStatement banStatement = connection.prepareStatement(banQuery)) {
                        banStatement.setString(1, uuid.toString());
                        
                        try (ResultSet banResult = banStatement.executeQuery()) {
                            if (banResult.next()) {
                                totalTime += banResult.getLong(1);
                            }
                        }
                    }
                    
                    try (PreparedStatement muteStatement = connection.prepareStatement(muteQuery)) {
                        muteStatement.setString(1, uuid.toString());
                        
                        try (ResultSet muteResult = muteStatement.executeQuery()) {
                            if (muteResult.next()) {
                                totalTime += muteResult.getLong(1);
                            }
                        }
                    }
                } finally {
                    connection.close();
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get total punishment time for " + uuid, e);
            }
            
            return totalTime;
        });
    }
    
    private Connection getConnection() {
        if (!enabled || liteBansAPI == null) {
            return null;
        }
        
        try {
            return (Connection) liteBansAPI.getClass().getMethod("getConnection").invoke(liteBansAPI);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to get LiteBans database connection", e);
            return null;
        }
    }
}
