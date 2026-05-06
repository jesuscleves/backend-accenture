package com.franchise.infrastructure.mongodb.document;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
public record FranchiseDocument(
        @Id String id,
        String name,
        List<BranchDocument> branches
) {
    // Documento principal que queda en la coleccion de Mongo.
}
