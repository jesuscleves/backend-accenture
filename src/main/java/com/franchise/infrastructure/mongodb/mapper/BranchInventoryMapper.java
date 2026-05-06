package com.franchise.infrastructure.mongodb.mapper;

import com.franchise.domain.model.BranchInventory;
import com.franchise.infrastructure.mongodb.document.BranchInventoryDocument;
import org.springframework.stereotype.Component;

@Component
public class BranchInventoryMapper {

    // Convierte el inventario del dominio al documento de Mongo.
    public BranchInventoryDocument toDocument(BranchInventory inventory) {
        return new BranchInventoryDocument(
                inventory.id(),
                inventory.franchiseId(),
                inventory.branchId(),
                inventory.productId(),
                inventory.stock()
        );
    }

    // Convierte el documento de Mongo al modelo de dominio.
    public BranchInventory toDomain(BranchInventoryDocument document) {
        return new BranchInventory(
                document.id(),
                document.franchiseId(),
                document.branchId(),
                document.productId(),
                document.stock()
        );
    }
}
