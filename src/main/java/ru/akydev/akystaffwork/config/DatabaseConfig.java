package ru.akydev.akystaffwork.config;

public class DatabaseConfig {
    
    private final ConfigManager configManager;
    private String type;
    private String mysqlHost;
    private String mysqlDatabase;
    private String mysqlUsername;
    private String mysqlPassword;
    private String mysqlOptions;
    private String sqliteFile;
    
    public DatabaseConfig(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public void load() {
        type = configManager.getConfig().getString("settings.database.type", "sqlite");
        mysqlHost = configManager.getConfig().getString("settings.database.mysql.host", "localhost:3306");
        mysqlDatabase = configManager.getConfig().getString("settings.database.mysql.database", "akystaffwork");
        mysqlUsername = configManager.getConfig().getString("settings.database.mysql.username", "akyuser");
        mysqlPassword = configManager.getConfig().getString("settings.database.mysql.password", "SecurePass123");
        mysqlOptions = configManager.getConfig().getString("settings.database.mysql.options", "?useSSL=false&characterEncoding=utf8");
        sqliteFile = configManager.getConfig().getString("settings.database.sqlite.file", "database.db");
    }
    
    public String getType() {
        return type;
    }
    
    public String getMysqlHost() {
        return mysqlHost;
    }
    
    public String getMysqlDatabase() {
        return mysqlDatabase;
    }
    
    public String getMysqlUsername() {
        return mysqlUsername;
    }
    
    public String getMysqlPassword() {
        return mysqlPassword;
    }
    
    public String getMysqlOptions() {
        return mysqlOptions;
    }
    
    public String getSqliteFile() {
        return sqliteFile;
    }
    
    public boolean isMySQL() {
        return "mysql".equalsIgnoreCase(type);
    }
    
    public boolean isSQLite() {
        return "sqlite".equalsIgnoreCase(type);
    }
}
