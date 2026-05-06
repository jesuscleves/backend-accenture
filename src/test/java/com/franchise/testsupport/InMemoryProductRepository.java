package com.franchise.testsupport;

import com.franchise.domain.model.Product;
import com.franchise.domain.port.ProductRepositoryPort;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class InMemoryProductRepository implements ProductRepositoryPort {

    // Mapa sencillo para probar productos sin Mongo.
    private final Map<String, Product> data = new ConcurrentHashMap<>();

    // Guarda el producto en memoria.
    @Override
    public Mono<Product> save(Product product) {
        return Mono.defer(() -> {
            data.put(product.id(), product);
            return Mono.just(product);
        });
    }

    // Busca un producto por id.
    @Override
    public Mono<Product> findById(String id) {
        return Mono.defer(() -> Mono.justOrEmpty(data.get(id)));
    }

    // Busca un producto por id y franquicia.
    @Override
    public Mono<Product> findByIdAndFranchiseId(String id, String franchiseId) {
        return Mono.defer(() -> Mono.justOrEmpty(data.get(id)))
                .filter(product -> product.franchiseId().equals(franchiseId));
    }

    // Busca un producto por nombre y franquicia.
    @Override
    public Mono<Product> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(product -> product.franchiseId().equals(franchiseId))
                .filter(product -> product.name().equalsIgnoreCase(name))
                .next();
    }

    // Lista los productos de una franquicia.
    @Override
    public Flux<Product> findByFranchiseId(String franchiseId) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(product -> product.franchiseId().equals(franchiseId));
    }
}
