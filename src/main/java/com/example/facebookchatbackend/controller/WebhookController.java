package com.example.facebookchatbackend.controller;

import com.example.facebookchatbackend.config.MessengerProperties;
import com.example.facebookchatbackend.dto.MessengerEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

@RestController
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final MessengerProperties properties;
    private final FacebookMessageController messageController;
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WebhookController(MessengerProperties properties, FacebookMessageController messageController, WebClient messengerWebClient) {
        this.properties = properties;
        this.messageController = messageController;
        this.webClient = messengerWebClient;
    }
    public ResponseEntity<String> verifyWebhook(@RequestParam("hub.mode") String mode,
                                                @RequestParam("hub.verify_token") String verifyToken,
                                                @RequestParam("hub.challenge") String challenge) {
        if ("subscribe".equals(mode) && properties.verifyToken().equals(verifyToken)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody MessengerEvent event) {
        event.entry().forEach(entry -> entry.messaging().forEach(message -> {
            String psid = message.sender().id();
            log.info("Received message from PSID {}", psid);
            messageController.updateLatestPsid(psid);
            if (message.message() != null && message.message().text() != null) {
                log.info("Message text: {}", message.message().text());
                String senderName = fetchSenderName(psid);
                // Add incoming message to list
                messageController.addIncomingMessage(
                    psid,  // senderId
                    properties.pageId(),  // recipientId (page ID)
                    message.message().text(),
                    String.valueOf(message.timestamp()),
                    senderName
                );
            }
        }));
        return ResponseEntity.ok().build();
    }

    private String fetchSenderName(String psid) {
        try {
            String response = webClient.get()
                    .uri("/{psid}?fields=name&access_token={token}", psid, properties.pageAccessToken())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            JsonNode json = objectMapper.readTree(response);
            return Optional.ofNullable(json.get("name")).map(JsonNode::asText).orElse("User");
        } catch (Exception e) {
            log.error("Error fetching sender name for PSID {}", psid, e);
            return "User";
        }
    }
}
