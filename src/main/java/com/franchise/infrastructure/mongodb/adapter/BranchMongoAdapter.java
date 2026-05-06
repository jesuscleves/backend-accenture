package com.franchise.infrastructure.mongodb.adapter;

import com.franchise.domain.model.Branch;
import com.franchise.domain.port.BranchRepositoryPort;
import com.franchise.infrastructure.mongodb.mapper.BranchMapper;
import com.franchise.infrastructure.mongodb.repository.ReactiveBranchMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class BranchMongoAdapter implements BranchRepositoryPort {

    private final ReactiveBranchMongoRepository repository;
    private final BranchMapper mapper;

    public BranchMongoAdapter(ReactiveBranchMongoRepository repository, BranchMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // Guarda una sucursal en Mongo.
    @Override
    public Mono<Branch> save(Branch branch) {
        return repository.save(mapper.toDocument(branch))
                .map(mapper::toDomain);
    }

    // Busca una sucursal por id.
    @Override
    public Mono<Branch> findById(String id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    // Busca una sucursal que pertenezca a una franquicia.
    @Override
    public Mono<Branch> findByIdAndFranchiseId(String id, String franchiseId) {
        return repository.findByIdAndFranchiseId(id, franchiseId)
                .map(mapper::toDomain);
    }

    // Busca una sucursal por nombre dentro de una franquicia.
    @Override
    public Mono<Branch> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name) {
        return repository.findByFranchiseIdAndNameIgnoreCase(franchiseId, name)
                .map(mapper::toDomain);
    }

    // Lista las sucursales de una franquicia.
    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return repository.findByFranchiseId(franchiseId)
                .map(mapper::toDomain);
    }
}
