package ru.akydev.akystaffwork.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ConfigValues(
    String usage,
    String noPermission,
    String cooldown,
    String alreadyWorked,
    String wrongWorld,
    String noGroup,
    String passwordGenerated,
    String passwordRequired,
    String passwordIncorrect,
    String errorUse,
    List<String> allowedWorlds,
    boolean enablePasswordSystem
) {
    
    public static ConfigValues fromConfig(FileConfiguration config) {
        ConfigurationSection messagesSection = config.getConfigurationSection("messages");
        ConfigurationSection settingsSection = config.getConfigurationSection("settings");
        
        String usage = getString(messagesSection, "usage", "&cИспользование: /sw <on|off|stats|list|reload>");
        String noPermission = getString(messagesSection, "no-permission", "&cУ вас нет прав на это действие!");
        String cooldown = getString(messagesSection, "cooldown", "&cПодождите {time} секунд перед следующим использованием!");
        String alreadyWorked = getString(messagesSection, "already-worked", "&cВы уже находитесь в рабочем режиме!");
        String wrongWorld = getString(messagesSection, "wrong-world", "&cВы не можете использовать эту команду в данном мире!");
        String noGroup = getString(messagesSection, "no-group", "&cВаша группа {group} не имеет доступа к рабочему режиму!");
        String passwordGenerated = getString(messagesSection, "password-generated", "&aВаш пароль для входа в рабочий режим: &e{password}");
        String passwordRequired = getString(messagesSection, "password-required", "&cПожалуйста, введите пароль: /sw on <пароль>");
        String passwordIncorrect = getString(messagesSection, "password-incorrect", "&cНеверный пароль!");
        String errorUse = getString(messagesSection, "error-use", "&cПроизошла ошибка при выполнении команды!");
        
        List<String> allowedWorlds = settingsSection != null ? 
            settingsSection.getStringList("allowed-worlds") : List.of();
        boolean enablePasswordSystem = getBoolean(settingsSection, "enable-password-system", true);
        
        return new ConfigValues(
            usage, noPermission, cooldown, alreadyWorked, wrongWorld, noGroup,
            passwordGenerated, passwordRequired, passwordIncorrect, errorUse,
            allowedWorlds, enablePasswordSystem
        );
    }
    
    private static String getString(ConfigurationSection section, String path, String defaultValue) {
        if (section == null) {
            return defaultValue;
        }
        return section.getString(path, defaultValue);
    }
    
    private static boolean getBoolean(ConfigurationSection section, String path, boolean defaultValue) {
        if (section == null) {
            return defaultValue;
        }
        return section.getBoolean(path, defaultValue);
    }
    
    public Map<String, String> toMessageMap() {
        Map<String, String> messages = new HashMap<>();
        messages.put("usage", usage);
        messages.put("no-permission", noPermission);
        messages.put("cooldown", cooldown);
        messages.put("already-worked", alreadyWorked);
        messages.put("wrong-world", wrongWorld);
        messages.put("no-group", noGroup);
        messages.put("password-generated", passwordGenerated);
        messages.put("password-required", passwordRequired);
        messages.put("password-incorrect", passwordIncorrect);
        messages.put("error-use", errorUse);
        return messages;
    }
}
