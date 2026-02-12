package ru.akydev.akystaffwork.database;

import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.DatabaseConfig;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {
    
    private final AkyStaffWork plugin;
    private final DatabaseConfig databaseConfig;
    private Database database;
    
    public DatabaseManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.databaseConfig = plugin.getConfigManager().getDatabaseConfig();
    }
    
    public void initialize() {
        if (databaseConfig.isMySQL()) {
            database = new MySQLDatabase(plugin, databaseConfig);
        } else {
            database = new SQLiteDatabase(plugin, databaseConfig);
        }
        
        database.initialize();
    }
    
    public CompletableFuture<StaffUser> getUser(String uuid) {
        return database.getUser(uuid);
    }
    
    public CompletableFuture<Void> saveUser(StaffUser user) {
        return database.saveUser(user);
    }
    
    public CompletableFuture<Integer> saveSession(WorkSession session) {
        return database.saveSession(session);
    }
    
    public CompletableFuture<List<WorkSession>> getSessions(String uuid, int limit) {
        return database.getSessions(uuid, limit);
    }
    
    public CompletableFuture<Integer> getActiveStaffCount() {
        return database.getActiveStaffCount();
    }
    
    public CompletableFuture<StaffUser> getOrCreateUser(String uuid, String username) {
        return getUser(uuid).thenCompose(user -> {
            if (user == null) {
                StaffUser newUser = new StaffUser(uuid, username);
                return saveUser(newUser).thenApply(v -> newUser);
            } else {
                if (!user.getUsername().equals(username)) {
                    user.setUsername(username);
                    return saveUser(user).thenApply(v -> user);
                }
                return CompletableFuture.completedFuture(user);
            }
        });
    }
    
    public void close() {
        if (database != null) {
            database.close();
        }
    }
}
