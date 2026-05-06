package com.franchise.testsupport;

import com.franchise.domain.model.Franchise;
import com.franchise.domain.port.FranchiseRepositoryPort;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class InMemoryFranchiseRepository implements FranchiseRepositoryPort {

    // Mapa sencillo para probar sin levantar Mongo.
    private final Map<String, Franchise> data = new ConcurrentHashMap<>();

    // Lista todos los datos guardados en memoria.
    @Override
    public Flux<Franchise> findAll() {
        return Flux.defer(() -> Flux.fromStream(data.values().stream()
                .sorted(Comparator.comparing(Franchise::name))));
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return Mono.defer(() -> {
            data.put(franchise.id(), franchise);
            return Mono.just(franchise);
        });
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return Mono.defer(() -> Mono.justOrEmpty(data.get(id)));
    }
}
