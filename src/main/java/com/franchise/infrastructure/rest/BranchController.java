package com.franchise.infrastructure.rest;

import com.franchise.application.branch.BranchUseCase;
import com.franchise.infrastructure.rest.dto.branch.BranchDtos.BranchNameRequest;
import com.franchise.infrastructure.rest.dto.branch.BranchDtos.BranchResponse;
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
@RequestMapping("/api/franchises/{franchiseId}/branches")
public class BranchController {

    // Caso de uso dedicado al documento de sucursal.
    private final BranchUseCase useCase;

    // Spring entrega el caso de uso al crear el controlador.
    public BranchController(BranchUseCase useCase) {
        this.useCase = useCase;
    }

    // Crea una sucursal dentro de una franquicia.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BranchResponse> createBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody BranchNameRequest request
    ) {
        // La sucursal queda relacionada por franchiseId.
        return useCase.createBranch(franchiseId, request.name())
                .map(BranchResponse::from);
    }

    // Lista sucursales de una franquicia.
    @GetMapping
    public Flux<BranchResponse> findBranchesByFranchise(@PathVariable String franchiseId) {
        // La respuesta solo trae documentos de sucursal.
        return useCase.findBranchesByFranchise(franchiseId)
                .map(BranchResponse::from);
    }

    // Cambia el nombre de una sucursal.
    @PatchMapping("/{branchId}/name")
    public Mono<BranchResponse> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody BranchNameRequest request
    ) {
        // El cambio valida que la sucursal pertenezca a la franquicia.
        return useCase.updateBranchName(franchiseId, branchId, request.name())
                .map(BranchResponse::from);
    }
}
