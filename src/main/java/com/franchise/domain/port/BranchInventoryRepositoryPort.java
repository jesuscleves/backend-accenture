package com.franchise.domain.port;

import com.franchise.domain.model.BranchInventory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchInventoryRepositoryPort {

    // Guarda el inventario de un producto en una sucursal.
    Mono<BranchInventory> save(BranchInventory inventory);

    // Busca el inventario de un producto en una sucursal.
    Mono<BranchInventory> findByFranchiseIdAndBranchIdAndProductId(
            String franchiseId,
            String branchId,
            String productId
    );

    // Lista el inventario de una sucursal.
    Flux<BranchInventory> findByFranchiseIdAndBranchId(String franchiseId, String branchId);

    // Elimina un registro de inventario.
    Mono<Void> delete(BranchInventory inventory);
}
