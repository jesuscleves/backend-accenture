package com.franchise.infrastructure.rest.dto;

import com.franchise.domain.model.TopStockProduct;

public record TopStockProductResponse(
        String branchId,
        String branchName,
        String productId,
        String productName,
        int stock
) {

    // Convierte el mayor stock en la respuesta de la API.
    public static TopStockProductResponse from(TopStockProduct product) {
        return new TopStockProductResponse(
                product.branchId(),
                product.branchName(),
                product.productId(),
                product.productName(),
                product.stock()
        );
    }
}
