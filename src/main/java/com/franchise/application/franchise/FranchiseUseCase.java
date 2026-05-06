package com.franchise.application.franchise;

import static com.franchise.application.common.FieldValidator.cleanId;
import static com.franchise.application.common.FieldValidator.cleanName;

import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.port.FranchiseRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class FranchiseUseCase {

    private final FranchiseRepositoryPort franchiseRepository;

    public FranchiseUseCase(FranchiseRepositoryPort franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    // Crea una franquicia con nombre limpio.
    public Mono<Franchise> createFranchise(String name) {
        return Mono.defer(() -> franchiseRepository.save(new Franchise(newId(), cleanName(name))));
    }

    // Lista todas las franquicias.
    public Flux<Franchise> findAllFranchises() {
        return franchiseRepository.findAll();
    }

    // Busca una franquicia por id y falla si no existe.
    public Mono<Franchise> findFranchiseById(String franchiseId) {
        return Mono.defer(() -> findFranchise(cleanId(franchiseId, "El id de la franquicia es obligatorio")));
    }

    // Cambia el nombre de una franquicia existente.
    public Mono<Franchise> updateFranchiseName(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanFranchiseName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> franchiseRepository.save(new Franchise(franchise.id(), cleanFranchiseName)));
        });
    }

    // Busca la franquicia y entrega error claro si no existe.
    private Mono<Franchise> findFranchise(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franquicia no encontrada")));
    }

    // Genera ids simples para registros nuevos.
    private String newId() {
        return UUID.randomUUID().toString();
    }
}
