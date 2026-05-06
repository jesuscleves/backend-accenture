package com.franchise.infrastructure.mongodb.repository;

import com.franchise.infrastructure.mongodb.document.BranchInventoryDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReactiveBranchInventoryMongoRepository extends ReactiveMongoRepository<BranchInventoryDocument, String> {

    // Spring crea la consulta del inventario de una sucursal.
    Flux<BranchInventoryDocument> findByFranchiseIdAndBranchId(String franchiseId, String branchId);

    // Spring crea la consulta del inventario de un producto en una sucursal.
    Mono<BranchInventoryDocument> findByFranchiseIdAndBranchIdAndProductId(
            String franchiseId,
            String branchId,
            String productId
    );
}
