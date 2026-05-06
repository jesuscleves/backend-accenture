package com.franchise.testsupport;

import com.franchise.domain.model.Branch;
import com.franchise.domain.port.BranchRepositoryPort;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class InMemoryBranchRepository implements BranchRepositoryPort {

    // Mapa sencillo para probar sucursales sin Mongo.
    private final Map<String, Branch> data = new ConcurrentHashMap<>();

    // Guarda la sucursal en memoria.
    @Override
    public Mono<Branch> save(Branch branch) {
        return Mono.defer(() -> {
            data.put(branch.id(), branch);
            return Mono.just(branch);
        });
    }

    // Busca una sucursal por id.
    @Override
    public Mono<Branch> findById(String id) {
        return Mono.defer(() -> Mono.justOrEmpty(data.get(id)));
    }

    // Busca una sucursal por id y franquicia.
    @Override
    public Mono<Branch> findByIdAndFranchiseId(String id, String franchiseId) {
        return Mono.defer(() -> Mono.justOrEmpty(data.get(id)))
                .filter(branch -> branch.franchiseId().equals(franchiseId));
    }

    // Busca una sucursal por nombre y franquicia.
    @Override
    public Mono<Branch> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(branch -> branch.franchiseId().equals(franchiseId))
                .filter(branch -> branch.name().equalsIgnoreCase(name))
                .next();
    }

    // Lista las sucursales de una franquicia.
    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return Flux.defer(() -> Flux.fromIterable(data.values()))
                .filter(branch -> branch.franchiseId().equals(franchiseId));
    }
}
