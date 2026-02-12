package ru.akydev.akystaffwork.database;

import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLDatabase extends Database {
    
    private final DatabaseConfig databaseConfig;
    
    public MySQLDatabase(AkyStaffWork plugin, DatabaseConfig databaseConfig) {
        super(plugin);
        this.databaseConfig = databaseConfig;
    }
    
    @Override
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                String url = "jdbc:mysql://" + databaseConfig.getMysqlHost() + "/" + 
                           databaseConfig.getMysqlDatabase() + databaseConfig.getMysqlOptions();
                
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(url, 
                    databaseConfig.getMysqlUsername(), 
                    databaseConfig.getMysqlPassword());
                
            } catch (ClassNotFoundException e) {
                plugin.getLogger().severe("MySQL JDBC driver not found!");
                throw new SQLException("MySQL driver not found", e);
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
            plugin.getLogger().warning("Failed to close MySQL connection: " + e.getMessage());
        }
    }
}
