package com.franchise.infrastructure.rest.dto.franchise;

import com.franchise.domain.model.Franchise;
import jakarta.validation.constraints.NotBlank;

public final class FranchiseDtos {

    private FranchiseDtos() {
        // Constructor privado para agrupar DTOs sin crear objetos.
    }

    public record FranchiseNameRequest(
            @NotBlank(message = "El nombre es obligatorio")
            String name
    ) {
        // Datos usados para crear o renombrar una franquicia.
    }

    public record FranchiseResponse(String id, String name) {

        // Convierte el dominio en respuesta HTTP.
        public static FranchiseResponse from(Franchise franchise) {
            return new FranchiseResponse(franchise.id(), franchise.name());
        }
    }
}
