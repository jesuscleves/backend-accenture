package com.franchise.application.inventory;

import static com.franchise.application.common.FieldValidator.cleanId;
import static com.franchise.application.common.FieldValidator.cleanStock;

import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.BranchInventory;
import com.franchise.domain.model.BranchProductStock;
import com.franchise.domain.model.Product;
import com.franchise.domain.model.TopStockProduct;
import com.franchise.domain.port.BranchInventoryRepositoryPort;
import com.franchise.domain.port.BranchRepositoryPort;
import com.franchise.domain.port.FranchiseRepositoryPort;
import com.franchise.domain.port.ProductRepositoryPort;
import java.util.Comparator;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BranchInventoryUseCase {

    private final FranchiseRepositoryPort franchiseRepository;
    private final BranchRepositoryPort branchRepository;
    private final ProductRepositoryPort productRepository;
    private final BranchInventoryRepositoryPort inventoryRepository;

    public BranchInventoryUseCase(
            FranchiseRepositoryPort franchiseRepository,
            BranchRepositoryPort branchRepository,
            ProductRepositoryPort productRepository,
            BranchInventoryRepositoryPort inventoryRepository
    ) {
        this.franchiseRepository = franchiseRepository;
        this.branchRepository = branchRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // Asigna un producto maestro a una sucursal con stock inicial.
    public Mono<BranchProductStock> addProductToBranch(
            String franchiseId,
            String branchId,
            String productId,
            Integer stock
    ) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");
            int cleanStock = cleanStock(stock);

            return loadBranchAndProduct(cleanFranchiseId, cleanBranchId, cleanProductId)
                    .flatMap(data -> ensureInventoryIsFree(cleanFranchiseId, cleanBranchId, cleanProductId)
                            .then(inventoryRepository.save(new BranchInventory(
                                    newId(),
                                    cleanFranchiseId,
                                    cleanBranchId,
                                    cleanProductId,
                                    cleanStock
                            )))
                            .map(inventory -> toBranchProductStock(data.branch(), data.product(), inventory)));
        });
    }

    // Lista los productos disponibles en una sucursal con su stock.
    public Flux<BranchProductStock> findProductsByBranch(String franchiseId, String branchId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");

            return ensureFranchiseExists(cleanFranchiseId)
                    .then(findBranch(cleanBranchId, cleanFranchiseId))
                    .flatMapMany(branch -> inventoryRepository.findByFranchiseIdAndBranchId(cleanFranchiseId, cleanBranchId)
                            .flatMap(inventory -> findProduct(inventory.productId(), cleanFranchiseId)
                                    .map(product -> toBranchProductStock(branch, product, inventory))));
        });
    }

    // Cambia el stock de un producto en una sucursal.
    public Mono<BranchProductStock> updateProductStock(
            String franchiseId,
            String branchId,
            String productId,
            Integer stock
    ) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");
            int cleanStock = cleanStock(stock);

            return loadBranchAndProduct(cleanFranchiseId, cleanBranchId, cleanProductId)
                    .flatMap(data -> findInventory(cleanFranchiseId, cleanBranchId, cleanProductId)
                            .flatMap(inventory -> inventoryRepository.save(new BranchInventory(
                                    inventory.id(),
                                    inventory.franchiseId(),
                                    inventory.branchId(),
                                    inventory.productId(),
                                    cleanStock
                            )))
                            .map(inventory -> toBranchProductStock(data.branch(), data.product(), inventory)));
        });
    }

    // Elimina la disponibilidad de un producto en una sucursal.
    public Mono<Void> deleteProductFromBranch(String franchiseId, String branchId, String productId) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");

            return loadBranchAndProduct(cleanFranchiseId, cleanBranchId, cleanProductId)
                    .then(findInventory(cleanFranchiseId, cleanBranchId, cleanProductId))
                    .flatMap(inventoryRepository::delete);
        });
    }

    // Retorna el producto con mas stock por cada sucursal de una franquicia.
    public Flux<TopStockProduct> findTopStockProductsByBranch(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");

            return ensureFranchiseExists(cleanFranchiseId)
                    .thenMany(branchRepository.findByFranchiseId(cleanFranchiseId))
                    .flatMap(branch -> inventoryRepository.findByFranchiseIdAndBranchId(cleanFranchiseId, branch.id())
                            .collectList()
                            .flatMap(inventories -> Mono.justOrEmpty(inventories.stream()
                                    .max(Comparator.comparingInt(BranchInventory::stock))))
                            .flatMap(inventory -> findProduct(inventory.productId(), cleanFranchiseId)
                                    .map(product -> new TopStockProduct(
                                            branch.id(),
                                            branch.name(),
                                            product.id(),
                                            product.name(),
                                            inventory.stock()
                                    ))));
        });
    }

    // Verifica franquicia, sucursal y producto antes de usar inventario.
    private Mono<BranchProductData> loadBranchAndProduct(String franchiseId, String branchId, String productId) {
        return ensureFranchiseExists(franchiseId)
                .then(Mono.zip(findBranch(branchId, franchiseId), findProduct(productId, franchiseId)))
                .map(tuple -> new BranchProductData(tuple.getT1(), tuple.getT2()));
    }

    // Verifica que la franquicia exista.
    private Mono<Void> ensureFranchiseExists(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franquicia no encontrada")))
                .then();
    }

    // Busca la sucursal dentro de la franquicia.
    private Mono<Branch> findBranch(String branchId, String franchiseId) {
        return branchRepository.findByIdAndFranchiseId(branchId, franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Sucursal no encontrada")));
    }

    // Busca el producto maestro dentro de la franquicia.
    private Mono<Product> findProduct(String productId, String franchiseId) {
        return productRepository.findByIdAndFranchiseId(productId, franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado")));
    }

    // Busca el inventario de un producto en una sucursal.
    private Mono<BranchInventory> findInventory(String franchiseId, String branchId, String productId) {
        return inventoryRepository.findByFranchiseIdAndBranchIdAndProductId(franchiseId, branchId, productId)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado en la sucursal")));
    }

    // Evita duplicar el mismo producto en la misma sucursal.
    private Mono<Void> ensureInventoryIsFree(String franchiseId, String branchId, String productId) {
        return inventoryRepository.findByFranchiseIdAndBranchIdAndProductId(franchiseId, branchId, productId)
                .flatMap(inventory -> Mono.error(new BadRequestException("El producto ya existe en esta sucursal")))
                .then();
    }

    // Arma la respuesta con nombre de producto y stock local.
    private BranchProductStock toBranchProductStock(Branch branch, Product product, BranchInventory inventory) {
        return new BranchProductStock(
                branch.id(),
                branch.name(),
                product.id(),
                product.name(),
                inventory.stock()
        );
    }

    // Genera ids simples para registros nuevos.
    private String newId() {
        return UUID.randomUUID().toString();
    }

    // Agrupa sucursal y producto para evitar repetir consultas.
    private record BranchProductData(Branch branch, Product product) {
    }
}
