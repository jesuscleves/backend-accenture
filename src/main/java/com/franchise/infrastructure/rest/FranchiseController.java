package com.franchise.infrastructure.rest;

import com.franchise.application.franchise.FranchiseUseCase;
import com.franchise.infrastructure.rest.dto.franchise.FranchiseDtos.FranchiseNameRequest;
import com.franchise.infrastructure.rest.dto.franchise.FranchiseDtos.FranchiseResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
public class FranchiseController {

    // Caso de uso dedicado al documento de franquicia.
    private final FranchiseUseCase useCase;

    // Spring entrega el caso de uso al crear el controlador.
    public FranchiseController(FranchiseUseCase useCase) {
        this.useCase = useCase;
    }

    // Crea una franquicia.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> createFranchise(@Valid @RequestBody FranchiseNameRequest request) {
        // Solo se guarda informacion propia de la franquicia.
        return useCase.createFranchise(request.name())
                .map(FranchiseResponse::from);
    }

    // Lista todas las franquicias.
    @GetMapping
    public Flux<FranchiseResponse> findAllFranchises() {
        // La lista no mezcla sucursales ni productos.
        return useCase.findAllFranchises()
                .map(FranchiseResponse::from);
    }

    // Consulta una franquicia por id.
    @GetMapping("/{franchiseId}")
    public Mono<FranchiseResponse> findFranchiseById(@PathVariable String franchiseId) {
        // Se retorna solo el documento de franquicia.
        return useCase.findFranchiseById(franchiseId)
                .map(FranchiseResponse::from);
    }

    // Cambia el nombre de una franquicia.
    @PatchMapping("/{franchiseId}/name")
    public Mono<FranchiseResponse> updateFranchiseName(
            @PathVariable String franchiseId,
            @Valid @RequestBody FranchiseNameRequest request
    ) {
        // El cambio no toca sucursales, productos ni inventario.
        return useCase.updateFranchiseName(franchiseId, request.name())
                .map(FranchiseResponse::from);
    }
}
