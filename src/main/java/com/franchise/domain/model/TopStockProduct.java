package com.franchise.domain.model;

public record TopStockProduct(
        String branchId,
        String branchName,
        String productId,
        String productName,
        int stock
) {
    // Resume el producto con mayor stock de una sucursal.
}
