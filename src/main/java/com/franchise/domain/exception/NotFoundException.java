package com.franchise.domain.exception;

public class NotFoundException extends RuntimeException {

    // Error usado cuando no se encuentra un dato pedido.
    public NotFoundException(String message) {
        super(message);
    }
}
