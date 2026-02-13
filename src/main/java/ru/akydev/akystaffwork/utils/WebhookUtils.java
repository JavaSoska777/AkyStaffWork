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
    
    public static CompletableFuture<Boolean> sendWebhookMessage(String webhookUrl, WebhookMessage message) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(webhookUrl);
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("User-Agent", "AkyStaffWork-Webhook");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                
                JsonObject payload = buildJsonPayload(message);
                
                String jsonPayload = gson.toJson(payload);
                
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                
                int responseCode = connection.getResponseCode();
                
                if (responseCode >= 400) {
                    logger.log(Level.WARNING, "Webhook returned error code: " + responseCode);
                }
                
                return responseCode >= 200 && responseCode < 300;
                
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to send webhook message", e);
                return false;
            }
        });
    }
    
    private static JsonObject buildJsonPayload(WebhookMessage message) {
        JsonObject payload = new JsonObject();
        
        JsonArray embeds = new JsonArray();
        JsonObject embed = new JsonObject();
        
        if (message.title() != null && !message.title().isEmpty()) {
            embed.addProperty("title", message.title());
        }
        
        if (message.description() != null && !message.description().isEmpty()) {
            embed.addProperty("description", message.description());
        }
        
        if (message.color() != null && !message.color().isEmpty()) {
            try {
                int colorInt = Integer.parseInt(message.color(), 16);
                embed.addProperty("color", colorInt);
            } catch (NumberFormatException e) {
                logger.log(Level.WARNING, "Invalid color format: " + message.color());
            }
        }
        
        if (hasAuthorInfo(message)) {
            JsonObject author = new JsonObject();
            if (message.authorName() != null && !message.authorName().isEmpty()) {
                author.addProperty("name", message.authorName());
            }
            if (message.authorIconUrl() != null && !message.authorIconUrl().isEmpty()) {
                author.addProperty("icon_url", message.authorIconUrl());
            }
            if (message.authorUrl() != null && !message.authorUrl().isEmpty()) {
                author.addProperty("url", message.authorUrl());
            }
            embed.add("author", author);
        }
        
        if (message.thumbnailUrl() != null && !message.thumbnailUrl().isEmpty()) {
            JsonObject thumbnail = new JsonObject();
            thumbnail.addProperty("url", message.thumbnailUrl());
            embed.add("thumbnail", thumbnail);
        }
        
        if (message.imageUrl() != null && !message.imageUrl().isEmpty()) {
            JsonObject image = new JsonObject();
            image.addProperty("url", message.imageUrl());
            embed.add("image", image);
        }
        
        if (hasFooterInfo(message)) {
            JsonObject footer = new JsonObject();
            if (message.footerText() != null && !message.footerText().isEmpty()) {
                footer.addProperty("text", message.footerText());
            }
            if (message.footerIconUrl() != null && !message.footerIconUrl().isEmpty()) {
                footer.addProperty("icon_url", message.footerIconUrl());
            }
            if (message.timestamp()) {
                footer.addProperty("timestamp", java.time.Instant.now().toString());
            }
            embed.add("footer", footer);
        }
        
        embeds.add(embed);
        payload.add("embeds", embeds);
        
        return payload;
    }
    
    private static boolean hasAuthorInfo(WebhookMessage message) {
        return (message.authorName() != null && !message.authorName().isEmpty()) ||
               (message.authorIconUrl() != null && !message.authorIconUrl().isEmpty()) ||
               (message.authorUrl() != null && !message.authorUrl().isEmpty());
    }
    
    private static boolean hasFooterInfo(WebhookMessage message) {
        return (message.footerText() != null && !message.footerText().isEmpty()) ||
               (message.footerIconUrl() != null && !message.footerIconUrl().isEmpty()) ||
               message.timestamp();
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
