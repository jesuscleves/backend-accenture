package com.franchise.infrastructure.mongodb.document;

public record ProductDocument(
        String id,
        String name,
        int stock
) {
    // Forma en la que Mongo guarda un producto.
}
