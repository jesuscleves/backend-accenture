package com.franchise.domain.model;

public record Product(String id, String name, int stock) {

    // El stock no debe quedar por debajo de cero.
    public Product {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }
}
