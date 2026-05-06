package com.franchise.application.branch;

import static org.assertj.core.api.Assertions.assertThat;

import com.franchise.application.franchise.FranchiseUseCase;
import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.testsupport.InMemoryBranchRepository;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class BranchUseCaseTest {

    private FranchiseUseCase franchiseUseCase;
    private BranchUseCase branchUseCase;

    // Se comparten repositorios en memoria entre casos de uso.
    @BeforeEach
    void setUp() {
        InMemoryFranchiseRepository franchiseRepository = new InMemoryFranchiseRepository();
        franchiseUseCase = new FranchiseUseCase(franchiseRepository);
        branchUseCase = new BranchUseCase(franchiseRepository, new InMemoryBranchRepository());
    }

    // Valida creacion de sucursal.
    @Test
    void createsBranch() {
        Mono<Branch> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> branchUseCase.createBranch(franchise.id(), "Norte"));

        StepVerifier.create(flow)
                .assertNext(branch -> assertThat(branch.name()).isEqualTo("Norte"))
                .verifyComplete();
    }

    // Valida listado de sucursales.
    @Test
    void findsBranchesByFranchise() {
        Mono<List<Branch>> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> branchUseCase.createBranch(franchise.id(), "Norte")
                        .then(branchUseCase.createBranch(franchise.id(), "Sur"))
                        .thenReturn(franchise))
                .flatMapMany(franchise -> branchUseCase.findBranchesByFranchise(franchise.id()))
                .collectList();

        StepVerifier.create(flow)
                .assertNext(branches -> assertThat(branches)
                        .extracting(Branch::name)
                        .containsExactlyInAnyOrder("Norte", "Sur"))
                .verifyComplete();
    }

    // Valida cambio de nombre de sucursal.
    @Test
    void updatesBranchName() {
        Mono<Branch> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> branchUseCase.createBranch(franchise.id(), "Norte")
                        .flatMap(branch -> branchUseCase.updateBranchName(franchise.id(), branch.id(), "Centro")));

        StepVerifier.create(flow)
                .assertNext(branch -> assertThat(branch.name()).isEqualTo("Centro"))
                .verifyComplete();
    }

    // Valida que no existan dos sucursales con el mismo nombre.
    @Test
    void rejectsDuplicatedBranchName() {
        Mono<Branch> flow = franchiseUseCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> branchUseCase.createBranch(franchise.id(), "Norte")
                        .then(branchUseCase.createBranch(franchise.id(), "norte")));

        StepVerifier.create(flow)
                .expectError(BadRequestException.class)
                .verify();
    }
}
