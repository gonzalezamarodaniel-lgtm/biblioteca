package com.biblioteca.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Crea el pool de conexiones (HikariCP) leyendo TODA la configuración de variables de entorno.
 * No hay credenciales ni URLs escritas en el código.
 */
public final class Database {

    private Database() {
    }

    public static HikariDataSource createDataSource() {
        String host = required("DB_HOST");
        String port = required("DB_PORT");
        String name = required("DB_NAME");

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
        cfg.setUsername(required("DB_USER"));
        cfg.setPassword(required("DB_PASSWORD"));
        cfg.setPoolName("biblioteca-pool");
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        // Si la BD aún no responde, reintenta hasta 30 s antes de fallar
        cfg.setInitializationFailTimeout(30_000);
        return new HikariDataSource(cfg);
    }

    private static String required(String variable) {
        String value = System.getenv(variable);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno obligatoria: " + variable);
        }
        return value;
    }
}
