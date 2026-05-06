package com.franchise.infrastructure.mongodb.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
public record FranchiseDocument(
        @Id String id,
        String name
) {
    // Documento de Mongo para la franquicia.
}
