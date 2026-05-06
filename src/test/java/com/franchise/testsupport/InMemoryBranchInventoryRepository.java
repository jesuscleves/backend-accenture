package com.franchise.testsupport;

import com.franchise.domain.model.BranchInventory;
import com.franchise.domain.port.BranchInventoryRepositoryPort;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class InMemoryBranchInventoryRepository implements BranchInventoryRepositoryPort {

    // Mapa sencillo para probar inventario sin Mongo.
    private final Map<String, BranchInventory> data = new ConcurrentHashMap<>();

    // Guarda el inventario en memoria.
    @Override
    public Mono<BranchInventory> save(BranchInventory inventory) {
        return Mono.defer(() -> {
            data.put(inventory.id(), inventory);
            return Mono.just(inventory);
        });
    }

    // Busca un producto dentro de una sucursal.
    @Override
    public Mono<BranchInventory> findByFranchiseIdAndBranchIdAndProductId(
            String franchiseId,
            String branchId,
            String productId
    ) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(inventory -> inventory.franchiseId().equals(franchiseId))
                .filter(inventory -> inventory.branchId().equals(branchId))
                .filter(inventory -> inventory.productId().equals(productId))
                .next();
    }

    // Lista el inventario de una sucursal.
    @Override
    public Flux<BranchInventory> findByFranchiseIdAndBranchId(String franchiseId, String branchId) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(inventory -> inventory.franchiseId().equals(franchiseId))
                .filter(inventory -> inventory.branchId().equals(branchId));
    }

    // Elimina un inventario.
    @Override
    public Mono<Void> delete(BranchInventory inventory) {
        return Mono.defer(() -> {
            data.remove(inventory.id());
            return Mono.empty();
        });
    }
}
