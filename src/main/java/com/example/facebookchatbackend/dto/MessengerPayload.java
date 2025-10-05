package com.example.facebookchatbackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MessengerPayload(
        @NotNull @Valid Recipient recipient,
        @NotNull @Valid Message message
) {
    public record Recipient(@NotBlank String id) {
    }

    public record Message(@NotBlank String text) {
    }
}
