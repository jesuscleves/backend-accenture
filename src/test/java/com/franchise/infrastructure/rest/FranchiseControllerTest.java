package com.franchise.infrastructure.rest;

import com.franchise.application.FranchiseUseCase;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class FranchiseControllerTest {

    // Cliente de prueba para llamar el controlador sin levantar servidor.
    private WebTestClient client;
    private FranchiseUseCase useCase;

    // Prepara el controlador con datos en memoria.
    @BeforeEach
    void setUp() {
        useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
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

    // Valida que la ruta liste franquicias.
    @Test
    void findsAllFranchisesFromHttp() {
        // Se crean datos antes de llamar el GET.
        useCase.createFranchise("Tienda Principal")
                .then(useCase.createFranchise("Tienda Secundaria"))
                .block();

        client.get()
                .uri("/api/franchises")
                .exchange()
                // La respuesta debe traer ambas franquicias.
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isNotEmpty()
                .jsonPath("$[1].id").isNotEmpty();
    }

    // Valida que la ruta consulte una franquicia por id.
    @Test
    void findsFranchiseByIdFromHttp() {
        // Se guarda una franquicia para poder consultar su id.
        Franchise franchise = useCase.createFranchise("Tienda Principal").block();

        client.get()
                .uri("/api/franchises/{franchiseId}", franchise.id())
                .exchange()
                // La respuesta debe traer la franquicia consultada.
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(franchise.id())
                .jsonPath("$.name").isEqualTo("Tienda Principal");
    }

    // Valida que la ruta liste sucursales.
    @Test
    void findsBranchesByFranchiseFromHttp() {
        // Se crea una franquicia con una sucursal.
        Franchise franchise = useCase.createFranchise("Tienda Principal")
                .flatMap(saved -> useCase.addBranch(saved.id(), "Norte"))
                .block();

        client.get()
                .uri("/api/franchises/{franchiseId}/branches", franchise.id())
                .exchange()
                // La respuesta debe traer la sucursal creada.
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Norte");
    }

    // Valida que la ruta liste productos.
    @Test
    void findsProductsByBranchFromHttp() {
        // Se crea una franquicia, una sucursal y un producto.
        Franchise franchise = useCase.createFranchise("Tienda Principal")
                .flatMap(saved -> useCase.addBranch(saved.id(), "Norte"))
                .flatMap(saved -> {
                    Branch branch = saved.branches().getFirst();
                    return useCase.addProduct(saved.id(), branch.id(), "Portatil", 7);
                })
                .block();
        Branch branch = franchise.branches().getFirst();

        client.get()
                .uri("/api/franchises/{franchiseId}/branches/{branchId}/products", franchise.id(), branch.id())
                .exchange()
                // La respuesta debe traer el producto creado.
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Portatil")
                .jsonPath("$[0].stock").isEqualTo(7);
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
