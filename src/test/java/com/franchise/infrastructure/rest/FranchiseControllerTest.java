package com.franchise.infrastructure.rest;

import com.franchise.application.FranchiseUseCase;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class FranchiseControllerTest {

    // Cliente de prueba para llamar el controlador sin levantar servidor.
    private WebTestClient client;

    // Prepara el controlador con datos en memoria.
    @BeforeEach
    void setUp() {
        FranchiseUseCase useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
        // WebTestClient permite probar las rutas HTTP.
        client = WebTestClient.bindToController(new FranchiseController(useCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // Valida que la ruta cree una franquicia.
    @Test
    void createsFranchiseFromHttp() {
        // Se envia un JSON con el nombre.
        client.post()
                .uri("/api/franchises")
                .bodyValue(Map.of("name", "Tienda Principal"))
                .exchange()
                // La respuesta debe ser 201 y traer la franquicia creada.
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Tienda Principal")
                .jsonPath("$.branches").isArray();
    }

    // Valida la respuesta cuando no existe una franquicia.
    @Test
    void returnsNotFoundWhenFranchiseDoesNotExist() {
        // Se intenta crear una sucursal usando un id que no existe.
        client.post()
                .uri("/api/franchises/no-existe/branches")
                .bodyValue(Map.of("name", "Norte"))
                .exchange()
                // La API debe responder 404 con mensaje en espanol.
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Franquicia no encontrada");
    }
}
