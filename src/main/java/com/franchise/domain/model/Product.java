package com.franchise.domain.model;

public record Product(String id, String name, int stock) {

    public Product {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
    }
}
