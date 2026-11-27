package com.biblioteca.exception;

/** Se intenta crear un registro con un valor único ya existente (HTTP 409). */
public class DuplicateException extends ConflictException {
    public DuplicateException(String message) {
        super(message);
    }

    public DuplicateException(String message, Throwable cause) {
        super(message, cause);
    }
}
