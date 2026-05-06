package com.franchise.infrastructure.mongodb.adapter;

import com.franchise.domain.model.Franchise;
import com.franchise.domain.port.FranchiseRepositoryPort;
import com.franchise.infrastructure.mongodb.mapper.FranchiseMapper;
import com.franchise.infrastructure.mongodb.repository.ReactiveFranchiseMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class FranchiseMongoAdapter implements FranchiseRepositoryPort {

    private final ReactiveFranchiseMongoRepository repository;
    private final FranchiseMapper mapper;

    public FranchiseMongoAdapter(ReactiveFranchiseMongoRepository repository, FranchiseMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // Lista todas las franquicias guardadas en Mongo.
    @Override
    public Flux<Franchise> findAll() {
        return repository.findAll()
                .map(mapper::toDomain);
    }

    // Guarda la franquicia usando el repositorio reactivo de Mongo.
    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return repository.save(mapper.toDocument(franchise))
                .map(mapper::toDomain);
    }

    // Busca una franquicia por id en Mongo.
    @Override
    public Mono<Franchise> findById(String id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
