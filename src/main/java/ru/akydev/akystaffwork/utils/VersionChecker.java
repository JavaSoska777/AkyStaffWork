package ru.akydev.akystaffwork.utils;

import org.bukkit.Bukkit;

public class VersionChecker {
    
    public static boolean isVersionSupported(String version) {
        if (version == null) return false;
        
        try {
            String[] parts = version.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            
            return major > 1 || (major == 1 && minor >= 16);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static String getServerVersion() {
        return Bukkit.getBukkitVersion();
    }
    
    public static boolean isPaper() {
        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    public static boolean isSpigot() {
        try {
            Class.forName("org.spigotmc.SpigotConfig");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    public static boolean supportsHexColors() {
        String version = getServerVersion();
        if (version == null) return false;
        
        try {
            String[] parts = version.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            
            return major > 1 || (major == 1 && minor >= 16);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
