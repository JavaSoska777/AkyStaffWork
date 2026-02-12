package ru.akydev.akystaffwork.config;

import ru.akydev.akystaffwork.utils.ColorUtils;

public class SettingsConfig {
    
    private final ConfigManager configManager;
    private String prefix;
    private boolean updateCheck;
    private String chatFormat;
    
    public SettingsConfig(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public void load() {
        prefix = ColorUtils.colorize(configManager.getConfig().getString("settings.prefix", "#FF8600&lᴀ#FF8A00&lᴋ#FF8E00&lʏ#FF9200&ls#FF9500&lᴛ#FF9900&lᴀ#FF9D00&lғ#FFA100&lғ#FFA500&lᴡ#FFA900&lᴏ#FFAD00&lʀ#FFB100&lᴋ #FFC000&l▸&7"));
        updateCheck = configManager.getConfig().getBoolean("settings.update-check", true);
        chatFormat = ColorUtils.colorize(configManager.getConfig().getString("settings.chat-format", "&#FF8600&ls&#FF8D00&lᴛ&#FF9400&lᴀ&#FF9A00&lғ&#FFA100&lғ&#FFA800&lᴄ&#FFAF00&lʜ&#FFB500&lᴀ&#FFBC00&lᴛ #FFC000&l▸&7 %luckperms_prefix% &6%player_name% %luckperms_suffix% &8> &f{MESSAGE}"));
    }
    
    public String getPrefix() {
        return prefix;
    }
    
    public boolean isUpdateCheck() {
        return updateCheck;
    }
    
    public String getChatFormat() {
        return chatFormat;
    }
}
