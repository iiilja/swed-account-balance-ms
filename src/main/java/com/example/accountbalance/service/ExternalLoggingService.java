package com.example.accountbalance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ExternalLoggingService {

    private static final Logger log = LoggerFactory.getLogger(ExternalLoggingService.class);

    private final WebClient webClient;

    public ExternalLoggingService(WebClient.Builder webClientBuilder,
                                  @Value("${logging.service.url}") String loggingServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(loggingServiceUrl).build();
    }

    public void logDebitOperation() {
        try {
            webClient.get()
                    .uri("/200")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("External logging call succeeded");
        } catch (Exception e) {
            log.error("External logging call failed", e);
            throw new RuntimeException("External logging service unavailable", e);
        }
    }
}
