package com.franchise.infrastructure.rest.dto;

import com.franchise.domain.model.Product;

public record ProductResponse(
        String id,
        String name,
        int stock
) {

    // Convierte el producto en la respuesta de la API.
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.name(), product.stock());
    }
}
