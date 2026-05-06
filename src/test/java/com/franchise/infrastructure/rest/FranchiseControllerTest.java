package com.franchise.infrastructure.rest;

import com.franchise.application.FranchiseUseCase;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class FranchiseControllerTest {

    private WebTestClient client;

    @BeforeEach
    void setUp() {
        FranchiseUseCase useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
        client = WebTestClient.bindToController(new FranchiseController(useCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createsFranchiseFromHttp() {
        client.post()
                .uri("/api/franchises")
                .bodyValue(Map.of("name", "Main Store"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Main Store")
                .jsonPath("$.branches").isArray();
    }

    @Test
    void returnsNotFoundWhenFranchiseDoesNotExist() {
        client.post()
                .uri("/api/franchises/not-found/branches")
                .bodyValue(Map.of("name", "North"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Franchise not found");
    }
}
