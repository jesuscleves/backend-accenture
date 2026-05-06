package com.franchise.infrastructure.rest.dto.branch;

import com.franchise.domain.model.Branch;
import jakarta.validation.constraints.NotBlank;

public final class BranchDtos {

    private BranchDtos() {
        // Constructor privado para agrupar DTOs sin crear objetos.
    }

    public record BranchNameRequest(
            @NotBlank(message = "El nombre es obligatorio")
            String name
    ) {
        // Datos usados para crear o renombrar una sucursal.
    }

    public record BranchResponse(String id, String franchiseId, String name) {

        // Convierte el dominio en respuesta HTTP.
        public static BranchResponse from(Branch branch) {
            return new BranchResponse(branch.id(), branch.franchiseId(), branch.name());
        }
    }
}
