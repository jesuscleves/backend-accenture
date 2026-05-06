package com.franchise.domain.port;

import com.franchise.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepositoryPort {

    // Guarda un producto maestro.
    Mono<Product> save(Product product);

    // Busca un producto por id.
    Mono<Product> findById(String id);

    // Busca un producto que pertenezca a una franquicia.
    Mono<Product> findByIdAndFranchiseId(String id, String franchiseId);

    // Busca un producto por nombre dentro de una franquicia.
    Mono<Product> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name);

    // Lista los productos maestros de una franquicia.
    Flux<Product> findByFranchiseId(String franchiseId);
}
