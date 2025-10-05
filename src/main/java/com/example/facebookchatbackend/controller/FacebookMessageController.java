package com.example.facebookchatbackend.controller;

import com.example.facebookchatbackend.dto.ChatMessage;
import com.example.facebookchatbackend.dto.MessageResponse;
import com.example.facebookchatbackend.dto.MessengerPayload;
import com.example.facebookchatbackend.service.FacebookMessageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;
import java.time.Instant;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class FacebookMessageController {

    private final FacebookMessageService messageService;
    private final AtomicReference<String> latestPsidCache = new AtomicReference<>();
    private final List<ChatMessage> recentMessages = new CopyOnWriteArrayList<>();
    private static final int MAX_CACHED_MESSAGES = 50;

    public FacebookMessageController(FacebookMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody MessengerPayload payload) {
        MessageResponse response = messageService.sendMessage(payload);
        var message = new ChatMessage(
                System.currentTimeMillis(),
                response.senderId(),
                response.recipientIdEcho(),
                response.text(),
                Optional.ofNullable(response.timestamp()).orElse(Instant.now().toString()),
                "Hinna-Chat Test"  // Page name for sent messages
        );
        cacheMessage(message);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest-psid")
    public ResponseEntity<String> getLatestPsid() {
        String psid = Optional.ofNullable(latestPsidCache.get()).orElse("");
        return ResponseEntity.ok(psid);  // Return plain string, no extra formatting
    }

    @GetMapping
    public ResponseEntity<List<ChatMessage>> listMessages() {
        return ResponseEntity.ok(recentMessages);
    }

    public void updateLatestPsid(String psid) {
        latestPsidCache.set(psid);
    }

    public void addIncomingMessage(String senderId, String recipientId, String text, String timestamp, String senderName) {
        var message = new ChatMessage(
                System.currentTimeMillis(),
                senderId,
                recipientId,
                text,
                timestamp,
                senderName
        );
        cacheMessage(message);
    }

    private void cacheMessage(ChatMessage message) {
        recentMessages.add(message);
        if (recentMessages.size() > MAX_CACHED_MESSAGES && !recentMessages.isEmpty()) {
            recentMessages.remove(0);
        }
    }
}
