package com.franchise.infrastructure.rest.dto;

import com.franchise.domain.model.Franchise;
import java.util.List;

public record FranchiseResponse(
        String id,
        String name,
        List<BranchResponse> branches
) {

    // Convierte la franquicia en la respuesta de la API.
    public static FranchiseResponse from(Franchise franchise) {
        return new FranchiseResponse(
                franchise.id(),
                franchise.name(),
                franchise.branches().stream()
                        .map(BranchResponse::from)
                        .toList()
        );
    }
}
