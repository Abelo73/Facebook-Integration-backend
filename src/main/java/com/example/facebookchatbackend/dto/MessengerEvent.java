package com.example.facebookchatbackend.dto;

import java.util.List;

public record MessengerEvent(List<Entry> entry) {

    public record Entry(List<Messaging> messaging) {
    }

    public record Messaging(Participant sender, Participant recipient, MessagingMessage message, long timestamp) {
    }

    public record Participant(String id) {
    }

    public record MessagingMessage(String mid, String text) {
    }
}
