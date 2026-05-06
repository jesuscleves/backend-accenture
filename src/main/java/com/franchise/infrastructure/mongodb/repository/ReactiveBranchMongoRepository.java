package com.franchise.infrastructure.mongodb.repository;

import com.franchise.infrastructure.mongodb.document.BranchDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReactiveBranchMongoRepository extends ReactiveMongoRepository<BranchDocument, String> {

    // Spring crea la consulta por franquicia.
    Flux<BranchDocument> findByFranchiseId(String franchiseId);

    // Spring crea la consulta por sucursal y franquicia.
    Mono<BranchDocument> findByIdAndFranchiseId(String id, String franchiseId);

    // Spring crea la consulta por nombre sin importar mayusculas.
    Mono<BranchDocument> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name);
}
