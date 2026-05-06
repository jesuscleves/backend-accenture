package com.franchise.application.branch;

import static com.franchise.application.common.FieldValidator.cleanId;
import static com.franchise.application.common.FieldValidator.cleanName;

import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.port.BranchRepositoryPort;
import com.franchise.domain.port.FranchiseRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BranchUseCase {

    private final FranchiseRepositoryPort franchiseRepository;
    private final BranchRepositoryPort branchRepository;

    public BranchUseCase(FranchiseRepositoryPort franchiseRepository, BranchRepositoryPort branchRepository) {
        this.franchiseRepository = franchiseRepository;
        this.branchRepository = branchRepository;
    }

    // Crea una sucursal para una franquicia existente.
    public Mono<Branch> createBranch(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchName = cleanName(name);

            return ensureFranchiseExists(cleanFranchiseId)
                    .then(ensureBranchNameIsFree(cleanFranchiseId, cleanBranchName, null))
                    .then(branchRepository.save(new Branch(newId(), cleanFranchiseId, cleanBranchName)));
        });
    }

    // Lista las sucursales de una franquicia.
    public Flux<Branch> findBranchesByFranchise(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");

            return ensureFranchiseExists(cleanFranchiseId)
                    .thenMany(branchRepository.findByFranchiseId(cleanFranchiseId));
        });
    }

    // Cambia el nombre de una sucursal.
    public Mono<Branch> updateBranchName(String franchiseId, String branchId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanBranchName = cleanName(name);

            return ensureFranchiseExists(cleanFranchiseId)
                    .then(findBranch(cleanBranchId, cleanFranchiseId))
                    .flatMap(branch -> ensureBranchNameIsFree(cleanFranchiseId, cleanBranchName, branch.id())
                            .then(branchRepository.save(new Branch(branch.id(), branch.franchiseId(), cleanBranchName))));
        });
    }

    // Verifica que la franquicia exista.
    private Mono<Void> ensureFranchiseExists(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franquicia no encontrada")))
                .then();
    }

    // Busca la sucursal dentro de la franquicia.
    private Mono<Branch> findBranch(String branchId, String franchiseId) {
        return branchRepository.findByIdAndFranchiseId(branchId, franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Sucursal no encontrada")));
    }

    // Evita sucursales duplicadas por nombre dentro de la misma franquicia.
    private Mono<Void> ensureBranchNameIsFree(String franchiseId, String name, String currentBranchId) {
        return branchRepository.findByFranchiseIdAndNameIgnoreCase(franchiseId, name)
                .filter(branch -> !branch.id().equals(currentBranchId))
                .flatMap(branch -> Mono.error(new BadRequestException("El nombre de la sucursal ya existe en esta franquicia")))
                .then();
    }

    // Genera ids simples para registros nuevos.
    private String newId() {
        return UUID.randomUUID().toString();
    }
}
