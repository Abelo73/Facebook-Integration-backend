package com.example.facebookchatbackend.dto;

public record ChatMessage(
        long id,
        String senderId,
        String recipientId,
        String text,
        String timestamp,
        String senderName
) {
}
