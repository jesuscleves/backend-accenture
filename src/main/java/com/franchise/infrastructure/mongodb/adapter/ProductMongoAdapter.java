package com.franchise.infrastructure.mongodb.adapter;

import com.franchise.domain.model.Product;
import com.franchise.domain.port.ProductRepositoryPort;
import com.franchise.infrastructure.mongodb.mapper.ProductMapper;
import com.franchise.infrastructure.mongodb.repository.ReactiveProductMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductMongoAdapter implements ProductRepositoryPort {

    private final ReactiveProductMongoRepository repository;
    private final ProductMapper mapper;

    public ProductMongoAdapter(ReactiveProductMongoRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // Guarda un producto maestro en Mongo.
    @Override
    public Mono<Product> save(Product product) {
        return repository.save(mapper.toDocument(product))
                .map(mapper::toDomain);
    }

    // Busca un producto por id.
    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    // Busca un producto que pertenezca a una franquicia.
    @Override
    public Mono<Product> findByIdAndFranchiseId(String id, String franchiseId) {
        return repository.findByIdAndFranchiseId(id, franchiseId)
                .map(mapper::toDomain);
    }

    // Busca un producto por nombre dentro de una franquicia.
    @Override
    public Mono<Product> findByFranchiseIdAndNameIgnoreCase(String franchiseId, String name) {
        return repository.findByFranchiseIdAndNameIgnoreCase(franchiseId, name)
                .map(mapper::toDomain);
    }

    // Lista los productos maestros de una franquicia.
    @Override
    public Flux<Product> findByFranchiseId(String franchiseId) {
        return repository.findByFranchiseId(franchiseId)
                .map(mapper::toDomain);
    }
}
