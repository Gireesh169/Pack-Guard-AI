package com.packaguardAI.ai;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.packaguardAI.dto.AIRequest;
import com.packaguardAI.dto.AIResponse;
import com.packaguardAI.exceptions.AIServiceException;

@Component
public class AIClient {

    private final RestClient restClient;

    public AIClient(
            @Value("${app.ai.base-url}") String baseUrl,
            @Value("${app.ai.api-key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-AI-API-Key", apiKey)
                .build();
    }

    public AIResponse verifyUnit(AIRequest request) {

        try {

            AIResponse response = restClient.post()

                    .uri("/internal/ai/verify-unit")

                    .contentType(MediaType.APPLICATION_JSON)

                    .body(request)

                    .retrieve()

                    .body(AIResponse.class);

            if (response == null) {

                throw new AIServiceException(
                        "AI service returned an empty response"
                );
            }

            return response;

        } catch (RestClientResponseException exception) {

            throw new AIServiceException(
                    "AI service returned HTTP error: "
                            + exception.getStatusCode().value(),
                    exception
            );

        } catch (ResourceAccessException exception) {

            throw new AIServiceException(
                    "AI service is unavailable. Check whether FastAPI is running.",
                    exception
            );

        } catch (RestClientException exception) {

            throw new AIServiceException(
                    "Unable to communicate with AI service",
                    exception
            );
        }
    }
}