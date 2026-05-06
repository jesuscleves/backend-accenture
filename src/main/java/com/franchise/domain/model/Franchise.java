package com.franchise.domain.model;

import java.util.List;

public record Franchise(String id, String name, List<Branch> branches) {

    // Si no llegan sucursales, se deja una lista vacia.
    public Franchise {
        branches = branches == null ? List.of() : List.copyOf(branches);
    }
}
