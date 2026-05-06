package com.franchise.infrastructure.mongodb.repository;

import com.franchise.infrastructure.mongodb.document.ProductDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReactiveProductMongoRepository extends ReactiveMongoRepository<ProductDocument, String> {

    // Spring crea la consulta por franquicia.
    Flux<ProductDocument> findByFranchiseId(String franchiseId);

    // Spring crea la consulta por producto y franquicia.
    Mono<ProductDocument> findByIdAndFranchiseId(String id, String franchiseId);

    // Spring crea la consulta por nombre sin importar mayusculas.
    Mono<ProductDocument> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name);
}
