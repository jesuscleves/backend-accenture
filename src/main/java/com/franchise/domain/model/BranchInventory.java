package com.franchise.domain.model;

public record BranchInventory(String id, String franchiseId, String branchId, String productId, int stock) {

    // Representa el stock de un producto dentro de una sucursal.
    public BranchInventory {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }
}
