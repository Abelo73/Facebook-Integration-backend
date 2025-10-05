package com.example.facebookchatbackend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MessageResponse(
        @JsonProperty("recipient_id") String recipientId,
        @JsonProperty("message_id") String messageId,
        String text,
        String senderId,
        String recipientIdEcho,
        String timestamp
) {

    public static MessageResponse withFallback(MessengerPayload payload, String pageId, String timestamp) {
        return new MessageResponse(
                payload.recipient().id(),
                null,
                payload.message().text(),
                pageId,  // Sender is the page for sent messages
                pageId,
                timestamp
        );
    }

    public static MessageResponse withResponse(MessageResponse response,
                                               MessengerPayload payload,
                                               String pageId,
                                               String timestamp) {
        return new MessageResponse(
                response.recipientId(),
                response.messageId(),
                payload.message().text(),
                pageId,  // Sender is the page
                pageId,
                timestamp
        );
    }
}
