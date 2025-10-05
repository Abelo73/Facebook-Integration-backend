package com.example.facebookchatbackend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(MessengerProperties.class)
public class MessengerConfig {

    @Bean
    public WebClient messengerWebClient(MessengerProperties properties) {
        var strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(4 * 1024 * 1024))
                .build();

        return WebClient.builder()
                .baseUrl(properties.graphBaseUrl())
                .exchangeStrategies(strategies)
                .build();
    }
}
