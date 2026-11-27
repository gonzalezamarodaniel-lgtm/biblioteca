package com.biblioteca.dao;

import org.h2.jdbcx.JdbcDataSource;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;

import javax.sql.DataSource;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;

/**
 * Base de los tests de integración del DAO: BD H2 en memoria (modo MySQL)
 * que se recrea desde cero antes de cada test.
 */
abstract class DaoTestBase {

    protected static final DataSource DS = crearDataSource();

    private static DataSource crearDataSource() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:biblioteca;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        ds.setPassword("");
        return ds;
    }

    @BeforeEach
    void recrearEsquema() throws Exception {
        try (Connection con = DS.getConnection();
             Reader reader = new InputStreamReader(
                     DaoTestBase.class.getResourceAsStream("/schema-test.sql"), StandardCharsets.UTF_8)) {
            RunScript.execute(con, reader);
        }
    }
}
