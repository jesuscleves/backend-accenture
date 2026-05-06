package com.franchise.infrastructure.mongodb.adapter;

import com.franchise.domain.model.BranchInventory;
import com.franchise.domain.port.BranchInventoryRepositoryPort;
import com.franchise.infrastructure.mongodb.mapper.BranchInventoryMapper;
import com.franchise.infrastructure.mongodb.repository.ReactiveBranchInventoryMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class BranchInventoryMongoAdapter implements BranchInventoryRepositoryPort {

    private final ReactiveBranchInventoryMongoRepository repository;
    private final BranchInventoryMapper mapper;

    public BranchInventoryMongoAdapter(
            ReactiveBranchInventoryMongoRepository repository,
            BranchInventoryMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // Guarda el inventario en Mongo.
    @Override
    public Mono<BranchInventory> save(BranchInventory inventory) {
        return repository.save(mapper.toDocument(inventory))
                .map(mapper::toDomain);
    }

    // Busca el inventario de un producto dentro de una sucursal.
    @Override
    public Mono<BranchInventory> findByFranchiseIdAndBranchIdAndProductId(
            String franchiseId,
            String branchId,
            String productId
    ) {
        return repository.findByFranchiseIdAndBranchIdAndProductId(franchiseId, branchId, productId)
                .map(mapper::toDomain);
    }

    // Lista el inventario de una sucursal.
    @Override
    public Flux<BranchInventory> findByFranchiseIdAndBranchId(String franchiseId, String branchId) {
        return repository.findByFranchiseIdAndBranchId(franchiseId, branchId)
                .map(mapper::toDomain);
    }

    // Elimina un inventario guardado.
    @Override
    public Mono<Void> delete(BranchInventory inventory) {
        return repository.delete(mapper.toDocument(inventory));
    }
}
