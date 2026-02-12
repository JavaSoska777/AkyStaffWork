package ru.akydev.akystaffwork.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {
    
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern LEGACY_PATTERN = Pattern.compile("&([0-9a-fA-Fk-orK-OR])");
    
    public static String colorize(String message) {
        if (message == null) return "";
        
        message = translateHexColors(message);
        message = translateLegacyColors(message);
        
        return message;
    }
    
    private static String translateHexColors(String message) {
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer();
        
        while (matcher.find()) {
            String hex = matcher.group(1);
            String replacement = "§x§" + hex.charAt(0) + "§" + hex.charAt(1) + 
                               "§" + hex.charAt(2) + "§" + hex.charAt(3) + 
                               "§" + hex.charAt(4) + "§" + hex.charAt(5);
            matcher.appendReplacement(buffer, replacement);
        }
        
        matcher.appendTail(buffer);
        return buffer.toString();
    }
    
    private static String translateLegacyColors(String message) {
        char[] chars = message.toCharArray();
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == '&' && i + 1 < chars.length) {
                char colorCode = chars[i + 1];
                if (isColorCode(colorCode)) {
                    result.append('§').append(Character.toLowerCase(colorCode));
                    i++;
                } else {
                    result.append(chars[i]);
                }
            } else {
                result.append(chars[i]);
            }
        }
        
        return result.toString();
    }
    
    private static boolean isColorCode(char c) {
        return (c >= '0' && c <= '9') || 
               (c >= 'a' && c <= 'f') || 
               (c >= 'A' && c <= 'F') || 
               c == 'k' || c == 'K' || 
               c == 'l' || c == 'L' || 
               c == 'm' || c == 'M' || 
               c == 'n' || c == 'N' || 
               c == 'o' || c == 'O' || 
               c == 'r' || c == 'R';
    }
    
    public static String stripColors(String message) {
        if (message == null) return "";
        
        String result = message.replaceAll("&#([A-Fa-f0-9]{6})", "");
        result = result.replaceAll("&([0-9a-fA-Fk-orK-OR])", "");
        result = result.replaceAll("§x§[A-Fa-f0-9]§[A-Fa-f0-9]§[A-Fa-f0-9]§[A-Fa-f0-9]§[A-Fa-f0-9]§[A-Fa-f0-9]", "");
        result = result.replaceAll("§[0-9a-fA-Fk-orK-OR]", "");
        
        return result;
    }
}
