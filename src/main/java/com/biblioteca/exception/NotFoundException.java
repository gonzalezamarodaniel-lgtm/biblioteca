package com.biblioteca.exception;

/** El registro solicitado no existe (HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
