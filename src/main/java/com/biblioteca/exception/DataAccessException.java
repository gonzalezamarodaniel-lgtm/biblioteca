package com.biblioteca.exception;

/** Error técnico inesperado en la capa de acceso a datos (HTTP 500). */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
