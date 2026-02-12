package ru.akydev.akystaffwork.database;

import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.DatabaseConfig;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteDatabase extends Database {
    
    private final DatabaseConfig databaseConfig;
    
    public SQLiteDatabase(AkyStaffWork plugin, DatabaseConfig databaseConfig) {
        super(plugin);
        this.databaseConfig = databaseConfig;
    }
    
    @Override
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                File dataFolder = plugin.getDataFolder();
                if (!dataFolder.exists()) {
                    dataFolder.mkdirs();
                }
                
                String databasePath = new File(dataFolder, databaseConfig.getSqliteFile()).getAbsolutePath();
                String url = "jdbc:sqlite:" + databasePath;
                
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(url);
                
            } catch (ClassNotFoundException e) {
                plugin.getLogger().severe("SQLite JDBC driver not found!");
                throw new SQLException("SQLite driver not found", e);
            }
        }
        
        return connection;
    }
    
    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to close SQLite connection: " + e.getMessage());
        }
    }
}
