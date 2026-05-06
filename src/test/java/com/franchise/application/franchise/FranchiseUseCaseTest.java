package com.franchise.application.franchise;

import static org.assertj.core.api.Assertions.assertThat;

import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Franchise;
import com.franchise.testsupport.InMemoryFranchiseRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class FranchiseUseCaseTest {

    // Caso de uso probado sin Mongo real.
    private FranchiseUseCase useCase;

    // Cada prueba inicia con memoria limpia.
    @BeforeEach
    void setUp() {
        useCase = new FranchiseUseCase(new InMemoryFranchiseRepository());
    }

    // Valida creacion de franquicia.
    @Test
    void createsFranchise() {
        StepVerifier.create(useCase.createFranchise(" Tienda Principal "))
                .assertNext(franchise -> {
                    // El nombre debe quedar limpio.
                    assertThat(franchise.id()).isNotBlank();
                    assertThat(franchise.name()).isEqualTo("Tienda Principal");
                })
                .verifyComplete();
    }

    // Valida listado de franquicias.
    @Test
    void findsAllFranchises() {
        Mono<List<Franchise>> flow = useCase.createFranchise("Tienda Principal")
                .then(useCase.createFranchise("Tienda Secundaria"))
                .thenMany(useCase.findAllFranchises())
                .collectList();

        StepVerifier.create(flow)
                .assertNext(franchises -> assertThat(franchises)
                        .extracting(Franchise::name)
                        .containsExactly("Tienda Principal", "Tienda Secundaria"))
                .verifyComplete();
    }

    // Valida actualizacion de nombre.
    @Test
    void updatesFranchiseName() {
        Mono<Franchise> flow = useCase.createFranchise("Tienda Principal")
                .flatMap(franchise -> useCase.updateFranchiseName(franchise.id(), "Tienda Nueva"));

        StepVerifier.create(flow)
                .assertNext(franchise -> assertThat(franchise.name()).isEqualTo("Tienda Nueva"))
                .verifyComplete();
    }

    // Valida error cuando no existe.
    @Test
    void failsWhenFranchiseDoesNotExist() {
        StepVerifier.create(useCase.findFranchiseById("no-existe"))
                .expectError(NotFoundException.class)
                .verify();
    }
}
