package com.example.facebookchatbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "messenger")
public record MessengerProperties(
        String pageAccessToken,
        String verifyToken,
        String graphBaseUrl,
        String graphApiVersion,
        String pageId,
        String appSecret
) {

    public MessengerProperties {
        pageAccessToken = defaultIfNull(pageAccessToken);
        verifyToken = defaultIfNull(verifyToken);
        graphApiVersion = defaultIfNull(graphApiVersion);
        graphApiVersion = graphApiVersion.isBlank() ? "v17.0" : graphApiVersion;
        graphBaseUrl = normalizeBaseUrl(graphBaseUrl, graphApiVersion);
        pageId = defaultIfNull(pageId);
        appSecret = defaultIfNull(appSecret);
    }

    private static String defaultIfNull(String value) {
        return value == null ? "" : value;
    }

    private static String normalizeBaseUrl(String baseUrl, String version) {
        if (baseUrl != null && !baseUrl.isBlank()) {
            return baseUrl;
        }
        if (version.startsWith("http")) {
            return version;
        }
        return "https://graph.facebook.com/" + version;
    }
}
