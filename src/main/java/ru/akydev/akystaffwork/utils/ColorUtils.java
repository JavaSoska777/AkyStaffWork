package ru.akydev.akystaffwork.utils;

import java.util.regex.Pattern;

public final class ColorUtils {
    
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([a-fA-F\\d]{6})");
    public static final char COLOR_CHAR = '§';
    
    private ColorUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    public static String colorize(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        return processHexColors(message);
    }
    
    private static String processHexColors(String message) {
        final java.util.regex.Matcher matcher = HEX_PATTERN.matcher(message);
        final StringBuilder builder = new StringBuilder(message.length() + 32);
        
        while (matcher.find()) {
            String group = matcher.group(1);
            matcher.appendReplacement(builder,
                    COLOR_CHAR + "x" +
                            COLOR_CHAR + group.charAt(0) +
                            COLOR_CHAR + group.charAt(1) +
                            COLOR_CHAR + group.charAt(2) +
                            COLOR_CHAR + group.charAt(3) +
                            COLOR_CHAR + group.charAt(4) +
                            COLOR_CHAR + group.charAt(5));
        }
        
        message = matcher.appendTail(builder).toString();
        return translateAlternateColorCodes('&', message);
    }
    
    public static String translateAlternateColorCodes(char altColorChar, String textToTranslate) {
        if (textToTranslate == null || textToTranslate.isEmpty()) {
            return textToTranslate;
        }
        
        final char[] b = textToTranslate.toCharArray();

        for (int i = 0, length = b.length - 1; i < length; ++i) {
            if (b[i] == altColorChar && isValidColorCharacter(b[i + 1])) {
                b[i++] = COLOR_CHAR;
                b[i] |= 0x20;
            }
        }

        return new String(b);
    }
    
    private static boolean isValidColorCharacter(char c) {
        return switch (c) {
            case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'r', 'R', 'k', 'K', 'l', 'L', 'm', 'M', 'n', 'N', 'o', 'O', 'x', 'X' -> true;
            default -> false;
        };
    }
    
    public static String stripColor(String input) {
        if (input == null) {
            return null;
        }
        
        return org.bukkit.ChatColor.stripColor(input);
    }
}
