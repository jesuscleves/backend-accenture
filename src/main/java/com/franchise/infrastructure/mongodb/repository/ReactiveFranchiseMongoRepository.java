package com.franchise.infrastructure.mongodb.repository;

import com.franchise.infrastructure.mongodb.document.FranchiseDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ReactiveFranchiseMongoRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
    // Spring crea la implementacion de este repositorio.
}
