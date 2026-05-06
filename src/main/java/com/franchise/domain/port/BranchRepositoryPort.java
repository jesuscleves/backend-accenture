package com.franchise.domain.port;

import com.franchise.domain.model.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchRepositoryPort {

    // Guarda una sucursal.
    Mono<Branch> save(Branch branch);

    // Busca una sucursal por id.
    Mono<Branch> findById(String id);

    // Busca una sucursal que pertenezca a una franquicia.
    Mono<Branch> findByIdAndFranchiseId(String id, String franchiseId);

    // Busca una sucursal por nombre dentro de una franquicia.
    Mono<Branch> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name);

    // Lista las sucursales de una franquicia.
    Flux<Branch> findByFranchiseId(String franchiseId);
}
