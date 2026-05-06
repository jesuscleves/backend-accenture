package com.franchise.domain.model;

import java.util.List;

public record Branch(String id, String name, List<Product> products) {

    // Si no llegan productos, se deja una lista vacia.
    public Branch {
        products = products == null ? List.of() : List.copyOf(products);
    }
}
