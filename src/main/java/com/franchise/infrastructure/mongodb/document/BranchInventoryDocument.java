package com.franchise.infrastructure.mongodb.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "branch_inventory")
@CompoundIndex(
        name = "inventory_product_by_branch",
        def = "{'franchiseId': 1, 'branchId': 1, 'productId': 1}",
        unique = true
)
public record BranchInventoryDocument(
        @Id String id,
        String franchiseId,
        String branchId,
        String productId,
        int stock
) {
    // Documento de Mongo para el inventario de una sucursal.
}
