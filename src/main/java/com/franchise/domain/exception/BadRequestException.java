package com.franchise.domain.exception;

public class BadRequestException extends RuntimeException {

    // Error usado cuando la solicitud trae datos incorrectos.
    public BadRequestException(String message) {
        super(message);
    }
}
