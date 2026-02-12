package ru.akydev.akystaffwork.database;

import ru.akydev.akystaffwork.AkyStaffWork;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public abstract class Database {
    
    protected final AkyStaffWork plugin;
    protected Connection connection;
    
    public Database(AkyStaffWork plugin) {
        this.plugin = plugin;
    }
    
    public abstract Connection getConnection() throws SQLException;
    
    public abstract void close();
    
    public void initialize() {
        try {
            connection = getConnection();
            createTables();
            plugin.getLogger().info("Database initialized successfully!");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to initialize database", e);
        }
    }
    
    private void createTables() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS staff_users (" +
                "uuid VARCHAR(36) PRIMARY KEY," +
                "username VARCHAR(16)," +
                "first_work BIGINT," +
                "last_work BIGINT," +
                "total_time BIGINT DEFAULT 0," +
                "bans INT DEFAULT 0," +
                "kicks INT DEFAULT 0," +
                "mutes INT DEFAULT 0" +
                ")";
        
        String createSessionsTable = "CREATE TABLE IF NOT EXISTS work_sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "uuid VARCHAR(36)," +
                "start_time BIGINT," +
                "end_time BIGINT," +
                "duration BIGINT" +
                ")";
        
        try (PreparedStatement stmt = connection.prepareStatement(createUsersTable)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to create staff_users table", e);
        }
        
        try (PreparedStatement stmt = connection.prepareStatement(createSessionsTable)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to create work_sessions table", e);
        }
    }
    
    public CompletableFuture<StaffUser> getUser(String uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM staff_users WHERE uuid = ?";
            
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, uuid);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    StaffUser user = new StaffUser();
                    user.setUuid(rs.getString("uuid"));
                    user.setUsername(rs.getString("username"));
                    user.setFirstWork(rs.getLong("first_work"));
                    user.setLastWork(rs.getLong("last_work"));
                    user.setTotalTime(rs.getLong("total_time"));
                    user.setBans(rs.getInt("bans"));
                    user.setKicks(rs.getInt("kicks"));
                    user.setMutes(rs.getInt("mutes"));
                    return user;
                }
                
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get user: " + uuid, e);
            }
            
            return null;
        });
    }
    
    public CompletableFuture<Void> saveUser(StaffUser user) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT OR REPLACE INTO staff_users (uuid, username, first_work, last_work, total_time, bans, kicks, mutes) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, user.getUuid());
                stmt.setString(2, user.getUsername());
                stmt.setLong(3, user.getFirstWork());
                stmt.setLong(4, user.getLastWork());
                stmt.setLong(5, user.getTotalTime());
                stmt.setInt(6, user.getBans());
                stmt.setInt(7, user.getKicks());
                stmt.setInt(8, user.getMutes());
                
                stmt.executeUpdate();
                
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to save user: " + user.getUuid(), e);
            }
        });
    }
    
    public CompletableFuture<Integer> saveSession(WorkSession session) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "INSERT INTO work_sessions (uuid, start_time, end_time, duration) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, session.getUuid());
                stmt.setLong(2, session.getStartTime());
                stmt.setLong(3, session.getEndTime());
                stmt.setLong(4, session.getDuration());
                
                stmt.executeUpdate();
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
                
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to save session", e);
            }
            
            return -1;
        });
    }
    
    public CompletableFuture<List<WorkSession>> getSessions(String uuid, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            List<WorkSession> sessions = new ArrayList<>();
            String sql = "SELECT * FROM work_sessions WHERE uuid = ? ORDER BY start_time DESC LIMIT ?";
            
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, uuid);
                stmt.setInt(2, limit);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    WorkSession session = new WorkSession();
                    session.setId(rs.getInt("id"));
                    session.setUuid(rs.getString("uuid"));
                    session.setStartTime(rs.getLong("start_time"));
                    session.setEndTime(rs.getLong("end_time"));
                    session.setDuration(rs.getLong("duration"));
                    sessions.add(session);
                }
                
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get sessions for user: " + uuid, e);
            }
            
            return sessions;
        });
    }
    
    public CompletableFuture<Integer> getActiveStaffCount() {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT COUNT(*) FROM staff_users WHERE last_work > ?";
            long oneHourAgo = (System.currentTimeMillis() / 1000) - 3600;
            
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setLong(1, oneHourAgo);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt(1);
                }
                
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to get active staff count", e);
            }
            
            return 0;
        });
    }
}
