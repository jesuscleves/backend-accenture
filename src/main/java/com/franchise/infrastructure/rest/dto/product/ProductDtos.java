package com.franchise.infrastructure.rest.dto.product;

import com.franchise.domain.model.Product;
import jakarta.validation.constraints.NotBlank;

public final class ProductDtos {

    private ProductDtos() {
        // Constructor privado para agrupar DTOs sin crear objetos.
    }

    public record ProductNameRequest(
            @NotBlank(message = "El nombre es obligatorio")
            String name
    ) {
        // Datos usados para crear o renombrar un producto maestro.
    }

    public record ProductResponse(String id, String franchiseId, String name) {

        // Convierte el dominio en respuesta HTTP.
        public static ProductResponse from(Product product) {
            return new ProductResponse(product.id(), product.franchiseId(), product.name());
        }
    }
}
