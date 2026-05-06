package com.franchise.domain.port;

import com.franchise.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepositoryPort {

    // Guarda la franquicia sin importar donde viva la base de datos.
    Mono<Franchise> save(Franchise franchise);

    // Busca una franquicia por su id.
    Mono<Franchise> findById(String id);
}
