package com.franchise.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.model.Product;
import com.franchise.domain.model.TopStockProduct;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class FranchiseUseCaseTest {

    private FranchiseUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
    }

    @Test
    void createsFranchiseWithoutBranches() {
        StepVerifier.create(useCase.createFranchise(" Tienda Principal "))
                .assertNext(franchise -> {
                    assertThat(franchise.id()).isNotBlank();
                    assertThat(franchise.name()).isEqualTo("Tienda Principal");
                    assertThat(franchise.branches()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    void addsBranchAndProductThenUpdatesStock() {
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Portatil", 4);
                })
                .flatMap(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");
                    String productId = productIdByName(branch, "Portatil");
                    return useCase.updateProductStock(franchise.id(), branch.id(), productId, 12);
                });

        StepVerifier.create(flow)
                .assertNext(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");
                    Product product = productByName(branch, "Portatil");

                    assertThat(product.stock()).isEqualTo(12);
                })
                .verifyComplete();
    }

    @Test
    void deletesProductFromBranch() {
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Portatil", 4);
                })
                .flatMap(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Raton", 20);
                })
                .flatMap(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");
                    String productId = productIdByName(branch, "Portatil");
                    return useCase.deleteProduct(franchise.id(), branch.id(), productId);
                });

        StepVerifier.create(flow)
                .assertNext(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");

                    assertThat(branch.products())
                            .extracting(Product::name)
                            .containsExactly("Raton");
                })
                .verifyComplete();
    }

    @Test
    void returnsTopStockProductForEachBranch() {
        Mono<List<TopStockProduct>> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    String northId = branchIdByName(franchise, "Norte");
                    return useCase.addBranch(franchise.id(), "Sur")
                            .map(updated -> new TestContext(updated.id(), northId, branchIdByName(updated, "Sur")));
                })
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.northId(), "Caja pequena", 2)
                        .thenReturn(context))
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.northId(), "Caja grande", 10)
                        .thenReturn(context))
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.southId(), "Escritorio", 5)
                        .thenReturn(context))
                .flatMapMany(context -> useCase.findTopStockProductsByBranch(context.franchiseId()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(products -> {
                    assertThat(products)
                            .extracting(TopStockProduct::productName)
                            .containsExactlyInAnyOrder("Caja grande", "Escritorio");
                    assertThat(products)
                            .extracting(TopStockProduct::branchName)
                            .containsExactlyInAnyOrder("Norte", "Sur");
                })
                .verifyComplete();
    }

    @Test
    void rejectsNegativeStock() {
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> useCase.addProduct(
                        franchise.id(),
                        branchIdByName(franchise, "Norte"),
                        "Portatil",
                        -1
                ));

        StepVerifier.create(flow)
                .expectError(BadRequestException.class)
                .verify();
    }

    private String branchIdByName(Franchise franchise, String name) {
        return branchByName(franchise, name).id();
    }

    private Branch branchByName(Franchise franchise, String name) {
        return franchise.branches().stream()
                .filter(branch -> branch.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private String productIdByName(Branch branch, String name) {
        return productByName(branch, name).id();
    }

    private Product productByName(Branch branch, String name) {
        return branch.products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private record TestContext(String franchiseId, String northId, String southId) {
    }
}
