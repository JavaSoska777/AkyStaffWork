package ru.akydev.akystaffwork.utils;

public record WebhookMessage(
    String title,
    String description,
    String color,
    String authorName,
    String authorIconUrl,
    String authorUrl,
    String thumbnailUrl,
    String imageUrl,
    String footerText,
    String footerIconUrl,
    boolean timestamp
) {}
