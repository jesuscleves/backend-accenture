package com.franchise.application.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.franchise.application.branch.BranchUseCase;
import com.franchise.application.franchise.FranchiseUseCase;
import com.franchise.application.product.ProductUseCase;
import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.BranchProductStock;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.model.Product;
import com.franchise.domain.model.TopStockProduct;
import com.franchise.testsupport.InMemoryBranchInventoryRepository;
import com.franchise.testsupport.InMemoryBranchRepository;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import com.franchise.testsupport.InMemoryProductRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class BranchInventoryUseCaseTest {

    private FranchiseUseCase franchiseUseCase;
    private BranchUseCase branchUseCase;
    private ProductUseCase productUseCase;
    private BranchInventoryUseCase inventoryUseCase;

    // Prepara todos los casos de uso con repositorios compartidos.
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
    }

    // Valida asignacion de producto maestro a sucursal.
    @Test
    void addsProductToBranch() {
        Mono<BranchProductStock> flow = createBaseData()
                .flatMap(data -> inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        15
                ));

        StepVerifier.create(flow)
                .assertNext(product -> {
                    assertThat(product.productName()).isEqualTo("Portatil");
                    assertThat(product.stock()).isEqualTo(15);
                })
                .verifyComplete();
    }

    // Valida listado de productos disponibles en una sucursal.
    @Test
    void findsProductsByBranch() {
        Mono<List<BranchProductStock>> flow = createBaseData()
                .flatMap(data -> inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        15
                ).thenReturn(data))
                .flatMapMany(data -> inventoryUseCase.findProductsByBranch(data.franchise().id(), data.branch().id()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(products -> assertThat(products)
                        .extracting(BranchProductStock::productName)
                        .containsExactly("Portatil"))
                .verifyComplete();
    }

    // Valida cambio de stock local.
    @Test
    void updatesProductStock() {
        Mono<BranchProductStock> flow = createBaseData()
                .flatMap(data -> inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        15
                ).then(inventoryUseCase.updateProductStock(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        30
                )));

        StepVerifier.create(flow)
                .assertNext(product -> assertThat(product.stock()).isEqualTo(30))
                .verifyComplete();
    }

    // Valida eliminacion del producto de una sucursal.
    @Test
    void deletesProductFromBranch() {
        Mono<List<BranchProductStock>> flow = createBaseData()
                .flatMap(data -> inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        15
                ).then(inventoryUseCase.deleteProductFromBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id()
                )).thenReturn(data))
                .flatMapMany(data -> inventoryUseCase.findProductsByBranch(data.franchise().id(), data.branch().id()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(products -> assertThat(products).isEmpty())
                .verifyComplete();
    }

    // Valida producto con mayor stock por sucursal.
    @Test
    void findsTopStockProductByBranch() {
        Mono<List<TopStockProduct>> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> Mono.zip(
                        Mono.just(franchise),
                        branchUseCase.createBranch(franchise.id(), "Norte"),
                        branchUseCase.createBranch(franchise.id(), "Sur"),
                        productUseCase.createProduct(franchise.id(), "Portatil"),
                        productUseCase.createProduct(franchise.id(), "Raton")
                ))
                .flatMap(tuple -> inventoryUseCase.addProductToBranch(tuple.getT1().id(), tuple.getT2().id(), tuple.getT4().id(), 5)
                        .then(inventoryUseCase.addProductToBranch(tuple.getT1().id(), tuple.getT2().id(), tuple.getT5().id(), 20))
                        .then(inventoryUseCase.addProductToBranch(tuple.getT1().id(), tuple.getT3().id(), tuple.getT4().id(), 8))
                        .thenReturn(tuple.getT1()))
                .flatMapMany(franchise -> inventoryUseCase.findTopStockProductsByBranch(franchise.id()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(products -> assertThat(products)
                        .extracting(TopStockProduct::productName)
                        .containsExactlyInAnyOrder("Raton", "Portatil"))
                .verifyComplete();
    }

    // Valida que no se duplique producto en una sucursal.
    @Test
    void rejectsDuplicatedInventory() {
        Mono<BranchProductStock> flow = createBaseData()
                .flatMap(data -> inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        15
                ).then(inventoryUseCase.addProductToBranch(
                        data.franchise().id(),
                        data.branch().id(),
                        data.product().id(),
                        20
                )));

        StepVerifier.create(flow)
                .expectError(BadRequestException.class)
                .verify();
    }

    // Crea franquicia, sucursal y producto maestro para pruebas.
    private Mono<BaseData> createBaseData() {
        return franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> Mono.zip(
                        Mono.just(franchise),
                        branchUseCase.createBranch(franchise.id(), "Norte"),
                        productUseCase.createProduct(franchise.id(), "Portatil")
                ))
                .map(tuple -> new BaseData(tuple.getT1(), tuple.getT2(), tuple.getT3()));
    }

    // Agrupa datos base usados por pruebas de inventario.
    private record BaseData(Franchise franchise, Branch branch, Product product) {
    }
}
