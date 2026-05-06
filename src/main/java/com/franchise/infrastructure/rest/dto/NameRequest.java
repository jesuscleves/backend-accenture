package com.franchise.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record NameRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String name
) {
    // Datos usados cuando solo se recibe un nombre.
}
