package com.franchise.domain.model;

public record Product(String id, String franchiseId, String name) {
    // Representa el producto maestro de una franquicia.
}
