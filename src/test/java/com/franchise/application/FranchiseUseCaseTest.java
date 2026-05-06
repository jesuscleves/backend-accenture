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

    // Caso de uso probado sin base de datos real.
    private FranchiseUseCase useCase;

    // Antes de cada prueba se crea un repositorio en memoria.
    @BeforeEach
    void setUp() {
        useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
    }

    // Valida que se pueda crear una franquicia sin sucursales.
    @Test
    void createsFranchiseWithoutBranches() {
        // StepVerifier revisa el resultado reactivo.
        StepVerifier.create(useCase.createFranchise(" Tienda Principal "))
                .assertNext(franchise -> {
                    // El nombre se limpia y el id se genera.
                    assertThat(franchise.id()).isNotBlank();
                    assertThat(franchise.name()).isEqualTo("Tienda Principal");
                    assertThat(franchise.branches()).isEmpty();
                })
                .verifyComplete();
    }

    // Valida que se puedan listar las franquicias guardadas.
    @Test
    void findsAllFranchises() {
        // Se crean dos franquicias para revisar la lista.
        Mono<List<Franchise>> flow = useCase.createFranchise("Tienda Principal")
                .then(useCase.createFranchise("Tienda Secundaria"))
                .thenMany(useCase.findAllFranchises())
                .collectList();

        // La lista debe contener las dos franquicias.
        StepVerifier.create(flow)
                .assertNext(franchises -> assertThat(franchises)
                        .extracting(Franchise::name)
                        .containsExactlyInAnyOrder("Tienda Principal", "Tienda Secundaria"))
                .verifyComplete();
    }

    // Valida que se pueda consultar una franquicia por id.
    @Test
    void findsFranchiseById() {
        // Se crea una franquicia y luego se busca por el id generado.
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.findFranchiseById(franchise.id()));

        // La franquicia encontrada debe ser la misma.
        StepVerifier.create(flow)
                .assertNext(franchise -> assertThat(franchise.name()).isEqualTo("Tienda Principal"))
                .verifyComplete();
    }

    // Valida que se puedan listar las sucursales de una franquicia.
    @Test
    void findsBranchesByFranchise() {
        // Se crean dos sucursales dentro de la misma franquicia.
        Mono<List<Branch>> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Sur"))
                .flatMapMany(franchise -> useCase.findBranchesByFranchise(franchise.id()))
                .collectList();

        // La respuesta debe traer las sucursales creadas.
        StepVerifier.create(flow)
                .assertNext(branches -> assertThat(branches)
                        .extracting(Branch::name)
                        .containsExactlyInAnyOrder("Norte", "Sur"))
                .verifyComplete();
    }

    // Valida que se puedan listar los productos de una sucursal.
    @Test
    void findsProductsByBranch() {
        // Se crea una sucursal con dos productos.
        Mono<List<Product>> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Portatil", 4);
                })
                .flatMap(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Raton", 20);
                })
                .flatMapMany(franchise -> {
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.findProductsByBranch(franchise.id(), branchId);
                })
                .collectList();

        // La respuesta debe traer los productos de esa sucursal.
        StepVerifier.create(flow)
                .assertNext(products -> assertThat(products)
                        .extracting(Product::name)
                        .containsExactlyInAnyOrder("Portatil", "Raton"))
                .verifyComplete();
    }

    // Valida el flujo de agregar sucursal, producto y cambiar stock.
    @Test
    void addsBranchAndProductThenUpdatesStock() {
        // El flujo encadena operaciones reactivas.
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    // Se toma el id generado para crear el producto.
                    String branchId = branchIdByName(franchise, "Norte");
                    return useCase.addProduct(franchise.id(), branchId, "Portatil", 4);
                })
                .flatMap(franchise -> {
                    // Se toma el producto creado para cambiar el stock.
                    Branch branch = branchByName(franchise, "Norte");
                    String productId = productIdByName(branch, "Portatil");
                    return useCase.updateProductStock(franchise.id(), branch.id(), productId, 12);
                });

        // El stock final debe ser el nuevo valor.
        StepVerifier.create(flow)
                .assertNext(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");
                    Product product = productByName(branch, "Portatil");

                    assertThat(product.stock()).isEqualTo(12);
                })
                .verifyComplete();
    }

    // Valida que un producto pueda eliminarse de una sucursal.
    @Test
    void deletesProductFromBranch() {
        // Se crean dos productos para confirmar que solo se borra uno.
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
                    // Se elimina el producto Portatil.
                    Branch branch = branchByName(franchise, "Norte");
                    String productId = productIdByName(branch, "Portatil");
                    return useCase.deleteProduct(franchise.id(), branch.id(), productId);
                });

        // Solo debe quedar el producto Raton.
        StepVerifier.create(flow)
                .assertNext(franchise -> {
                    Branch branch = branchByName(franchise, "Norte");

                    assertThat(branch.products())
                            .extracting(Product::name)
                            .containsExactly("Raton");
                })
                .verifyComplete();
    }

    // Valida la consulta del producto con mayor stock por sucursal.
    @Test
    void returnsTopStockProductForEachBranch() {
        // Se crean dos sucursales y productos con stocks diferentes.
        Mono<List<TopStockProduct>> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> {
                    // Se guarda el id de cada sucursal para usarlo despues.
                    String northId = branchIdByName(franchise, "Norte");
                    return useCase.addBranch(franchise.id(), "Sur")
                            .map(updated -> new TestContext(updated.id(), northId, branchIdByName(updated, "Sur")));
                })
                // En Norte gana Caja grande.
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.northId(), "Caja pequena", 2)
                        .thenReturn(context))
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.northId(), "Caja grande", 10)
                        .thenReturn(context))
                // En Sur queda Escritorio como mayor stock.
                .flatMap(context -> useCase.addProduct(context.franchiseId(), context.southId(), "Escritorio", 5)
                        .thenReturn(context))
                .flatMapMany(context -> useCase.findTopStockProductsByBranch(context.franchiseId()))
                .collectList();

        // La consulta debe traer un producto ganador por sucursal.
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

    // Valida que no se acepte stock negativo.
    @Test
    void rejectsNegativeStock() {
        // El producto se intenta crear con stock menor que cero.
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.addBranch(franchise.id(), "Norte"))
                .flatMap(franchise -> useCase.addProduct(
                        franchise.id(),
                        branchIdByName(franchise, "Norte"),
                        "Portatil",
                        -1
                ));

        // La regla debe responder con error de solicitud.
        StepVerifier.create(flow)
                .expectError(BadRequestException.class)
                .verify();
    }

    // Busca el id de una sucursal por nombre.
    private String branchIdByName(Franchise franchise, String name) {
        return branchByName(franchise, name).id();
    }

    // Busca una sucursal por nombre dentro de la franquicia.
    private Branch branchByName(Franchise franchise, String name) {
        return franchise.branches().stream()
                .filter(branch -> branch.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    // Busca el id de un producto por nombre.
    private String productIdByName(Branch branch, String name) {
        return productByName(branch, name).id();
    }

    // Busca un producto por nombre dentro de la sucursal.
    private Product productByName(Branch branch, String name) {
        return branch.products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    // Guarda ids usados durante la prueba de mayor stock.
    private record TestContext(String franchiseId, String northId, String southId) {
    }
}
