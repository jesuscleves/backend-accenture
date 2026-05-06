package com.franchise.infrastructure.mongodb.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "branches")
@CompoundIndex(name = "branch_name_by_franchise", def = "{'franchiseId': 1, 'name': 1}", unique = true)
public record BranchDocument(
        @Id String id,
        String franchiseId,
        String name
) {
    // Documento de Mongo para la sucursal.
}
