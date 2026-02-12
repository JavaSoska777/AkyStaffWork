package ru.akydev.akystaffwork.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import javax.net.ssl.HttpsURLConnection;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WebhookUtils {
    
    private static final Gson gson = new Gson();
    private static final Logger logger = Logger.getLogger("AkyStaffWork");
    
    public static CompletableFuture<Boolean> sendWebhook(String webhookUrl, String username, String avatarUrl, String content, String title, String description, String color, String authorName, String authorIconUrl, String authorUrl, String thumbnailUrl, String imageUrl, String footerText, String footerIconUrl, boolean timestamp) {
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(webhookUrl);
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("User-Agent", "AkyStaffWork-Webhook");
                connection.setDoOutput(true);
                
                JsonObject payload = new JsonObject();
                
                if (username != null && !username.isEmpty()) {
                    payload.addProperty("username", username);
                }
                
                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    payload.addProperty("avatar_url", avatarUrl);
                }
                
                if (content != null && !content.isEmpty()) {
                    payload.addProperty("content", content);
                }
                
                JsonArray embeds = new JsonArray();
                JsonObject embed = new JsonObject();
                
                if (title != null && !title.isEmpty()) {
                    embed.addProperty("title", title);
                }
                
                if (description != null && !description.isEmpty()) {
                    embed.addProperty("description", description);
                }
                
                if (color != null && !color.isEmpty()) {
                    try {
                        int colorInt = Integer.parseInt(color, 16);
                        embed.addProperty("color", colorInt);
                    } catch (NumberFormatException e) {
                        logger.log(Level.WARNING, "Invalid color format: " + color);
                    }
                }
                
                if (authorName != null || authorIconUrl != null || authorUrl != null) {
                    JsonObject author = new JsonObject();
                    if (authorName != null && !authorName.isEmpty()) {
                        author.addProperty("name", authorName);
                    }
                    if (authorIconUrl != null && !authorIconUrl.isEmpty()) {
                        author.addProperty("icon_url", authorIconUrl);
                    }
                    if (authorUrl != null && !authorUrl.isEmpty()) {
                        author.addProperty("url", authorUrl);
                    }
                    embed.add("author", author);
                }
                
                if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
                    JsonObject thumbnail = new JsonObject();
                    thumbnail.addProperty("url", thumbnailUrl);
                    embed.add("thumbnail", thumbnail);
                }
                
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    JsonObject image = new JsonObject();
                    image.addProperty("url", imageUrl);
                    embed.add("image", image);
                }
                
                if (footerText != null || footerIconUrl != null || timestamp) {
                    JsonObject footer = new JsonObject();
                    if (footerText != null && !footerText.isEmpty()) {
                        footer.addProperty("text", footerText);
                    }
                    if (footerIconUrl != null && !footerIconUrl.isEmpty()) {
                        footer.addProperty("icon_url", footerIconUrl);
                    }
                    if (timestamp) {
                        footer.addProperty("timestamp", java.time.Instant.now().toString());
                    }
                    embed.add("footer", footer);
                }
                
                embeds.add(embed);
                payload.add("embeds", embeds);
                
                String jsonPayload = gson.toJson(payload);
                
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                
                int responseCode = connection.getResponseCode();
                connection.disconnect();
                
                return responseCode >= 200 && responseCode < 300;
                
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to send webhook message", e);
                return false;
            }
        });
    }
    
    public static CompletableFuture<Boolean> sendSimpleWebhook(String webhookUrl, String content) {
        return sendWebhook(webhookUrl, null, null, content, null, null, null, null, null, null, null, null, null, null, false);
    }
    
    public static String replacePlaceholders(String text, Map<String, String> placeholders) {
        if (text == null) return "";
        
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            if (entry.getValue() != null) {
                result = result.replace(entry.getKey(), entry.getValue());
            }
        }
        
        return result;
    }
}
