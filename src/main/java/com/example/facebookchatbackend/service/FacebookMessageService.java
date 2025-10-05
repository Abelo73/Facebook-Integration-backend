package com.example.facebookchatbackend.service;

import com.example.facebookchatbackend.config.MessengerProperties;
import com.example.facebookchatbackend.dto.MessageResponse;
import com.example.facebookchatbackend.dto.MessengerPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class FacebookMessageService {

    private static final Logger log = LoggerFactory.getLogger(FacebookMessageService.class);

    private final WebClient webClient;
    private final MessengerProperties properties;

    public FacebookMessageService(WebClient messengerWebClient, MessengerProperties properties) {
        this.webClient = messengerWebClient;
        this.properties = properties;
    }

    public MessageResponse sendMessage(MessengerPayload payload) {
        try {
            MessageResponse response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/me/messages")
                            .queryParam("access_token", properties.pageAccessToken())
                            .build())
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> clientResponse
                            .bodyToMono(String.class)
                            .flatMap(body -> {
                                log.error("Error response from Facebook Graph API: {}", body);
                                return Mono.error(new WebClientResponseException(
                                        clientResponse.statusCode().value(),
                                        "Graph API error",
                                        clientResponse.headers().asHttpHeaders(),
                                        body.getBytes(),
                                        null
                                ));
                            }))
                    .bodyToMono(MessageResponse.class)
                    .block();

            if (response == null) {
                log.warn("Graph API returned null response, constructing fallback payload.");
                return MessageResponse.withFallback(payload, properties.pageId(), Instant.now().toString());
            }

            return MessageResponse.withResponse(response, payload, properties.pageId(), Instant.now().toString());
        } catch (WebClientResponseException ex) {
            log.error("Failed to send message via Graph API", ex);
            throw ex;
        }
    }
}
