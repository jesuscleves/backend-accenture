package com.franchise.infrastructure.rest;

import com.franchise.application.branch.BranchUseCase;
import com.franchise.application.franchise.FranchiseUseCase;
import com.franchise.application.inventory.BranchInventoryUseCase;
import com.franchise.application.product.ProductUseCase;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.model.Product;
import com.franchise.testsupport.InMemoryBranchInventoryRepository;
import com.franchise.testsupport.InMemoryBranchRepository;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import com.franchise.testsupport.InMemoryProductRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class FranchiseControllerTest {

    private WebTestClient client;
    private FranchiseUseCase franchiseUseCase;
    private BranchUseCase branchUseCase;
    private ProductUseCase productUseCase;
    private BranchInventoryUseCase inventoryUseCase;

    // Prepara controladores separados con repositorios en memoria.
    @BeforeEach
    void setUp() {
        InMemoryFranchiseRepository franchiseRepository = new InMemoryFranchiseRepository();
        InMemoryBranchRepository branchRepository = new InMemoryBranchRepository();
        InMemoryProductRepository productRepository = new InMemoryProductRepository();
        InMemoryBranchInventoryRepository inventoryRepository = new InMemoryBranchInventoryRepository();

        franchiseUseCase = new FranchiseUseCase(franchiseRepository);
        branchUseCase = new BranchUseCase(franchiseRepository, branchRepository);
        productUseCase = new ProductUseCase(franchiseRepository, productRepository);
        inventoryUseCase = new BranchInventoryUseCase(
                franchiseRepository,
                branchRepository,
                productRepository,
                inventoryRepository
        );

        client = WebTestClient.bindToController(
                        new FranchiseController(franchiseUseCase),
                        new BranchController(branchUseCase),
                        new ProductController(productUseCase),
                        new BranchInventoryController(inventoryUseCase)
                )
                .controllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // Valida creacion de franquicia por HTTP.
    @Test
    void createsFranchiseFromHttp() {
        client.post()
                .uri("/api/franchises")
                .bodyValue(Map.of("name", "Tienda Principal"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Tienda Principal");
    }

    // Valida listado de franquicias por HTTP.
    @Test
    void findsAllFranchisesFromHttp() {
        franchiseUseCase.createFranchise("Tienda Principal")
                .then(franchiseUseCase.createFranchise("Tienda Secundaria"))
                .block();

        client.get()
                .uri("/api/franchises")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Tienda Principal")
                .jsonPath("$[1].name").isEqualTo("Tienda Secundaria");
    }

    // Valida creacion y listado de sucursales por HTTP.
    @Test
    void managesBranchesFromHttp() {
        Franchise franchise = franchiseUseCase.createFranchise("Tienda Principal").block();

        client.post()
                .uri("/api/franchises/{franchiseId}/branches", franchise.id())
                .bodyValue(Map.of("name", "Norte"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.franchiseId").isEqualTo(franchise.id())
                .jsonPath("$.name").isEqualTo("Norte");

        client.get()
                .uri("/api/franchises/{franchiseId}/branches", franchise.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Norte");
    }

    // Valida creacion y listado de productos maestros por HTTP.
    @Test
    void managesProductsFromHttp() {
        Franchise franchise = franchiseUseCase.createFranchise("Tienda Principal").block();

        client.post()
                .uri("/api/franchises/{franchiseId}/products", franchise.id())
                .bodyValue(Map.of("name", "Portatil"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.franchiseId").isEqualTo(franchise.id())
                .jsonPath("$.name").isEqualTo("Portatil");

        client.get()
                .uri("/api/franchises/{franchiseId}/products", franchise.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Portatil");
    }

    // Valida asignacion de producto a sucursal por HTTP.
    @Test
    void managesInventoryFromHttp() {
        BaseData data = createBaseData();

        client.post()
                .uri("/api/franchises/{franchiseId}/branches/{branchId}/products", data.franchise().id(), data.branch().id())
                .bodyValue(Map.of("productId", data.product().id(), "stock", 15))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.productName").isEqualTo("Portatil")
                .jsonPath("$.stock").isEqualTo(15);

        client.get()
                .uri("/api/franchises/{franchiseId}/branches/{branchId}/products", data.franchise().id(), data.branch().id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].productName").isEqualTo("Portatil");
    }

    // Valida consulta de mayor stock por sucursal por HTTP.
    @Test
    void findsTopStockProductsFromHttp() {
        BaseData data = createBaseData();
        inventoryUseCase.addProductToBranch(data.franchise().id(), data.branch().id(), data.product().id(), 15).block();

        client.get()
                .uri("/api/franchises/{franchiseId}/top-stock-products", data.franchise().id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].branchName").isEqualTo("Norte")
                .jsonPath("$[0].productName").isEqualTo("Portatil")
                .jsonPath("$[0].stock").isEqualTo(15);
    }

    // Valida respuesta 404 en franquicia inexistente.
    @Test
    void returnsNotFoundWhenFranchiseDoesNotExist() {
        client.get()
                .uri("/api/franchises/no-existe")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Franquicia no encontrada");
    }

    // Crea datos base para pruebas de inventario.
    private BaseData createBaseData() {
        Franchise franchise = franchiseUseCase.createFranchise("Tienda Principal").block();
        Branch branch = branchUseCase.createBranch(franchise.id(), "Norte").block();
        Product product = productUseCase.createProduct(franchise.id(), "Portatil").block();

        return new BaseData(franchise, branch, product);
    }

    // Agrupa datos base usados por las pruebas HTTP.
    private record BaseData(Franchise franchise, Branch branch, Product product) {
    }
}
