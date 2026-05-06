package com.franchise.testsupport;

import com.franchise.domain.model.Franchise;
import com.franchise.domain.port.FranchiseRepositoryPort;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import reactor.core.publisher.Mono;

public class InMemoryFranchiseRepository implements FranchiseRepositoryPort {

    // Mapa sencillo para probar sin levantar Mongo.
    private final Map<String, Franchise> data = new ConcurrentHashMap<>();

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        data.put(franchise.id(), franchise);
        return Mono.just(franchise);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return Mono.justOrEmpty(data.get(id));
    }
}
