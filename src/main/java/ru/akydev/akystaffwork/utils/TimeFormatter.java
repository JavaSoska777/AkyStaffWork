package ru.akydev.akystaffwork.utils;

import java.util.concurrent.TimeUnit;

public class TimeFormatter {
    
    public static String formatTime(long seconds, String format) {
        long days = TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - TimeUnit.DAYS.toHours(days);
        long minutes = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(seconds));
        long secs = seconds % 60;
        
        return format
                .replace("{days}", String.valueOf(days))
                .replace("{hours}", String.valueOf(hours))
                .replace("{minutes}", String.valueOf(minutes))
                .replace("{seconds}", String.valueOf(secs));
    }
    
    public static String formatTimeWithUnits(long seconds, String daysFormat, String hoursFormat, 
                                            String minutesFormat, String secondsFormat, String separator) {
        long days = TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - TimeUnit.DAYS.toHours(days);
        long minutes = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(seconds));
        long secs = seconds % 60;
        
        StringBuilder result = new StringBuilder();
        
        if (days > 0) {
            result.append(daysFormat.replace("{days}", String.valueOf(days)));
        }
        
        if (hours > 0 || days > 0) {
            if (result.length() > 0) result.append(separator);
            result.append(hoursFormat.replace("{hours}", String.valueOf(hours)));
        }
        
        if (minutes > 0 || hours > 0 || days > 0) {
            if (result.length() > 0) result.append(separator);
            result.append(minutesFormat.replace("{minutes}", String.valueOf(minutes)));
        }
        
        if (result.length() > 0) result.append(separator);
        result.append(secondsFormat.replace("{seconds}", String.valueOf(secs)));
        
        return result.toString();
    }
    
    public static long getCurrentTimeInSeconds() {
        return System.currentTimeMillis() / 1000;
    }
    
    public static String formatDuration(long startTime, long endTime) {
        long duration = endTime - startTime;
        return formatTime(duration, "{days}д {hours}ч {minutes}мин {seconds}сек");
    }
    
    public static long parseTimeString(String timeString) {
        if (timeString == null || timeString.isEmpty()) return 0;
        
        long totalSeconds = 0;
        String[] parts = timeString.toLowerCase().split(" ");
        
        for (String part : parts) {
            if (part.endsWith("d")) {
                totalSeconds += Long.parseLong(part.substring(0, part.length() - 1)) * 86400;
            } else if (part.endsWith("h")) {
                totalSeconds += Long.parseLong(part.substring(0, part.length() - 1)) * 3600;
            } else if (part.endsWith("m")) {
                totalSeconds += Long.parseLong(part.substring(0, part.length() - 1)) * 60;
            } else if (part.endsWith("s")) {
                totalSeconds += Long.parseLong(part.substring(0, part.length() - 1));
            } else {
                totalSeconds += Long.parseLong(part);
            }
        }
        
        return totalSeconds;
    }
}
