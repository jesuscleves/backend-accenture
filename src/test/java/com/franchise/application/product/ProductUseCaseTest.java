package com.franchise.application.product;

import static org.assertj.core.api.Assertions.assertThat;

import com.franchise.application.franchise.FranchiseUseCase;
import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.model.Product;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import com.franchise.testsupport.InMemoryProductRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class ProductUseCaseTest {

    private FranchiseUseCase franchiseUseCase;
    private ProductUseCase productUseCase;

    // Se comparten repositorios en memoria entre casos de uso.
    @BeforeEach
    void setUp() {
        InMemoryFranchiseRepository franchiseRepository = new InMemoryFranchiseRepository();
        franchiseUseCase = new FranchiseUseCase(franchiseRepository);
        productUseCase = new ProductUseCase(franchiseRepository, new InMemoryProductRepository());
    }

    // Valida creacion de producto maestro.
    @Test
    void createsProduct() {
        Mono<Product> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> productUseCase.createProduct(franchise.id(), "Portatil"));

        StepVerifier.create(flow)
                .assertNext(product -> assertThat(product.name()).isEqualTo("Portatil"))
                .verifyComplete();
    }

    // Valida listado de productos maestros.
    @Test
    void findsProductsByFranchise() {
        Mono<List<Product>> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> productUseCase.createProduct(franchise.id(), "Portatil")
                        .then(productUseCase.createProduct(franchise.id(), "Raton"))
                        .thenReturn(franchise))
                .flatMapMany(franchise -> productUseCase.findProductsByFranchise(franchise.id()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(products -> assertThat(products)
                        .extracting(Product::name)
                        .containsExactlyInAnyOrder("Portatil", "Raton"))
                .verifyComplete();
    }

    // Valida cambio de nombre de producto maestro.
    @Test
    void updatesProductName() {
        Mono<Product> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> productUseCase.createProduct(franchise.id(), "Portatil")
                        .flatMap(product -> productUseCase.updateProductName(franchise.id(), product.id(), "Computador")));

        StepVerifier.create(flow)
                .assertNext(product -> assertThat(product.name()).isEqualTo("Computador"))
                .verifyComplete();
    }

    // Valida que no existan dos productos con el mismo nombre.
    @Test
    void rejectsDuplicatedProductName() {
        Mono<Product> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> productUseCase.createProduct(franchise.id(), "Portatil")
                        .then(productUseCase.createProduct(franchise.id(), "portatil")));

        StepVerifier.create(flow)
                .expectError(BadRequestException.class)
                .verify();
    }
}
