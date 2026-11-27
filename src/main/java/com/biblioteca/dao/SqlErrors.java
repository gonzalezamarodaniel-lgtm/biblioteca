package com.biblioteca.dao;

import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.DataAccessException;
import com.biblioteca.exception.DuplicateException;

import java.sql.SQLException;

/** Traduce los errores SQL (MySQL y H2) a excepciones propias de la aplicación. */
final class SqlErrors {

    private SqlErrors() {
    }

    static RuntimeException translate(SQLException e, String contexto) {
        // Los errores de executeBatch llegan envueltos: se recorre la cadena de causas.
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql) {
                if (isDuplicate(sql)) {
                    return new DuplicateException("Ya existe un registro con ese valor único", e);
                }
                if (isForeignKey(sql)) {
                    return new ConflictException("Operación no permitida por integridad referencial", e);
                }
            }
        }
        return new DataAccessException(contexto, e);
    }

    private static boolean isDuplicate(SQLException e) {
        // MySQL: 1062 | H2: 23505
        return e.getErrorCode() == 1062 || "23505".equals(e.getSQLState());
    }

    private static boolean isForeignKey(SQLException e) {
        // MySQL: 1451 (hijos existentes) y 1452 (padre inexistente) | H2: 23503 y 23506
        int code = e.getErrorCode();
        String state = e.getSQLState();
        return code == 1451 || code == 1452 || "23503".equals(state) || "23506".equals(state);
    }
}
