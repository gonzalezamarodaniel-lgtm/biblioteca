package com.biblioteca.dao;

import com.biblioteca.model.Autor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AutorDaoTest extends DaoTestBase {

    private AutorDao dao;

    @BeforeEach
    void setUp() {
        dao = new JdbcAutorDao(DS);
    }

    @Test
    @DisplayName("insert genera id y findById devuelve el autor")
    void insertYBuscar() {
        Autor creado = dao.insert(new Autor(null, "Isabel Allende", "Chilena"));

        assertNotNull(creado.getId());
        Autor leido = dao.findById(creado.getId()).orElseThrow();
        assertEquals("Isabel Allende", leido.getNombre());
        assertEquals("Chilena", leido.getNacionalidad());
    }

    @Test
    @DisplayName("findAll devuelve los autores ordenados por nombre")
    void listarOrdenado() {
        dao.insert(new Autor(null, "Zola", null));
        dao.insert(new Autor(null, "Austen", "Británica"));

        List<Autor> autores = dao.findAll();

        assertEquals(2, autores.size());
        assertEquals("Austen", autores.get(0).getNombre());
        assertEquals("Zola", autores.get(1).getNombre());
    }

    @Test
    @DisplayName("update modifica los datos")
    void actualizar() {
        Autor a = dao.insert(new Autor(null, "Cervantes", "Española"));
        a.setNombre("Miguel de Cervantes");

        assertTrue(dao.update(a));
        assertEquals("Miguel de Cervantes", dao.findById(a.getId()).orElseThrow().getNombre());
    }

    @Test
    @DisplayName("delete elimina el registro")
    void borrar() {
        Autor a = dao.insert(new Autor(null, "Borges", "Argentina"));

        assertTrue(dao.delete(a.getId()));
        assertTrue(dao.findById(a.getId()).isEmpty());
    }

    // ---------------------------------------------------------- casos límite

    @Test
    @DisplayName("findById de un id inexistente devuelve vacío")
    void buscarInexistente() {
        assertEquals(Optional.empty(), dao.findById(999));
    }

    @Test
    @DisplayName("update y delete de un id inexistente devuelven false")
    void modificarInexistente() {
        assertFalse(dao.update(new Autor(999L, "Nadie", null)));
        assertFalse(dao.delete(999));
    }
}
