package com.franchise.application.common;

import com.franchise.domain.exception.BadRequestException;

public final class FieldValidator {

    private FieldValidator() {
        // Constructor privado para no crear instancias.
    }

    // Limpia un nombre y valida que no este vacio.
    public static String cleanName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("El nombre es obligatorio");
        }

        return name.trim();
    }

    // Limpia un id y valida que no este vacio.
    public static String cleanId(String id, String message) {
        if (id == null || id.trim().isEmpty()) {
            throw new BadRequestException(message);
        }

        return id.trim();
    }

    // Valida que el stock exista y no sea negativo.
    public static int cleanStock(Integer stock) {
        if (stock == null) {
            throw new BadRequestException("El stock es obligatorio");
        }
        if (stock < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }

        return stock;
    }
}
