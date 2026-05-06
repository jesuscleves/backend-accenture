package com.franchise.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record NameRequest(
        @NotBlank(message = "Name is required")
        String name
) {
}
