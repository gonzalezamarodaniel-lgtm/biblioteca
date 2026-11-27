package com.biblioteca.dao;

import com.biblioteca.exception.DuplicateException;
import com.biblioteca.model.Categoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaDaoTest extends DaoTestBase {

    private CategoriaDao dao;

    @BeforeEach
    void setUp() {
        dao = new JdbcCategoriaDao(DS);
    }

    @Test
    @DisplayName("CRUD completo de categorías")
    void crudCompleto() {
        Categoria c = dao.insert(new Categoria(null, "Novela"));
        assertNotNull(c.getId());
        assertEquals("Novela", dao.findById(c.getId()).orElseThrow().getNombre());

        c.setNombre("Novela histórica");
        assertTrue(dao.update(c));
        assertEquals("Novela histórica", dao.findById(c.getId()).orElseThrow().getNombre());

        assertEquals(1, dao.findAll().size());
        assertTrue(dao.delete(c.getId()));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    @DisplayName("findByNombre encuentra por nombre exacto")
    void buscarPorNombre() {
        dao.insert(new Categoria(null, "Clásico"));

        assertTrue(dao.findByNombre("Clásico").isPresent());
        assertTrue(dao.findByNombre("No existe").isEmpty());
    }

    // ---------------------------------------------------------- casos límite

    @Test
    @DisplayName("Un nombre duplicado lanza DuplicateException")
    void nombreDuplicado() {
        dao.insert(new Categoria(null, "Aventuras"));

        assertThrows(DuplicateException.class, () -> dao.insert(new Categoria(null, "Aventuras")));
    }

    @Test
    @DisplayName("update y delete de un id inexistente devuelven false")
    void inexistente() {
        assertFalse(dao.update(new Categoria(999L, "X")));
        assertFalse(dao.delete(999));
    }
}
