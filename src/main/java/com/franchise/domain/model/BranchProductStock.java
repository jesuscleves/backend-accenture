package com.franchise.domain.model;

public record BranchProductStock(
        String branchId,
        String branchName,
        String productId,
        String productName,
        int stock
) {
    // Une el producto maestro con el stock disponible en una sucursal.
}
