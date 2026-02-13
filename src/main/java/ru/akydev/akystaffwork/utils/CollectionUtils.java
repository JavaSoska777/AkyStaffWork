package ru.akydev.akystaffwork.utils;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CollectionUtils {
    
    private CollectionUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    public static Set<String> createStringSet(java.util.List<String> stringList) {
        if (stringList == null || stringList.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(stringList);
    }
    
    public static Set<org.bukkit.Material> createMaterialSet(java.util.List<String> stringList) {
        Set<org.bukkit.Material> materialSet = EnumSet.noneOf(org.bukkit.Material.class);
        if (stringList == null || stringList.isEmpty()) {
            return materialSet;
        }
        
        for (String s : stringList) {
            try {
                org.bukkit.Material mat = org.bukkit.Material.matchMaterial(s);
                if (mat != null) {
                    materialSet.add(mat);
                }
            } catch (Exception e) {

            }
        }
        return materialSet;
    }
    
    public static Set<UUID> createConcurrentUuidSet() {
        return ConcurrentHashMap.newKeySet();
    }
    
    public static boolean containsIgnoreCase(Set<String> set, String value) {
        if (set == null || value == null) {
            return false;
        }
        
        for (String item : set) {
            if (item.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }
    
    public static <T> Set<T> newConcurrentSet() {
        return ConcurrentHashMap.newKeySet();
    }
    
    public static <T> Set<T> copyOf(Set<T> original) {
        if (original == null) {
            return new HashSet<>();
        }
        return new HashSet<>(original);
    }
}
