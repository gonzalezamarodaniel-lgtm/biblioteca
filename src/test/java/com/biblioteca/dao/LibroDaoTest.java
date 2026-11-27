package com.biblioteca.dao;

import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.DuplicateException;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Categoria;
import com.biblioteca.model.Libro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LibroDaoTest extends DaoTestBase {

    private LibroDao libroDao;
    private AutorDao autorDao;
    private CategoriaDao categoriaDao;

    private Autor autor;
    private Categoria novela;
    private Categoria clasico;

    @BeforeEach
    void setUp() {
        libroDao = new JdbcLibroDao(DS);
        autorDao = new JdbcAutorDao(DS);
        categoriaDao = new JdbcCategoriaDao(DS);

        autor = autorDao.insert(new Autor(null, "Miguel de Cervantes", "Española"));
        novela = categoriaDao.insert(new Categoria(null, "Novela"));
        clasico = categoriaDao.insert(new Categoria(null, "Clásico"));
    }

    private Libro nuevoLibro(String isbn) {
        return new Libro(null, "Don Quijote", isbn, 1605, autor.getId());
    }

    @Test
    @DisplayName("insert guarda el libro y sus categorías")
    void insertarConCategorias() {
        Libro l = libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of(novela.getId(), clasico.getId()));

        assertNotNull(l.getId());
        Libro leido = libroDao.findById(l.getId()).orElseThrow();
        assertEquals("Don Quijote", leido.getTitulo());
        assertEquals(1605, leido.getAnio());
        assertEquals(autor.getId(), leido.getAutorId());
        assertEquals(2, libroDao.findCategorias(l.getId()).size());
    }

    @Test
    @DisplayName("update cambia los datos y reemplaza las categorías")
    void actualizar() {
        Libro l = libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of(novela.getId()));
        l.setTitulo("El ingenioso hidalgo");

        assertTrue(libroDao.update(l, List.of(clasico.getId())));

        assertEquals("El ingenioso hidalgo", libroDao.findById(l.getId()).orElseThrow().getTitulo());
        List<Categoria> categorias = libroDao.findCategorias(l.getId());
        assertEquals(1, categorias.size());
        assertEquals("Clásico", categorias.get(0).getNombre());
    }

    @Test
    @DisplayName("delete elimina el libro y sus filas de la tabla intermedia (ON DELETE CASCADE)")
    void borrarEnCascada() {
        Libro l = libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of(novela.getId()));

        assertTrue(libroDao.delete(l.getId()));

        assertTrue(libroDao.findById(l.getId()).isEmpty());
        assertTrue(libroDao.findCategorias(l.getId()).isEmpty());
        // la categoría sigue existiendo
        assertTrue(categoriaDao.findById(novela.getId()).isPresent());
    }

    @Test
    @DisplayName("findAllCategoriasByLibro agrupa las categorías por libro")
    void categoriasAgrupadas() {
        Libro a = libroDao.insert(nuevoLibro("111-1111111111"), List.of(novela.getId(), clasico.getId()));
        Libro b = libroDao.insert(nuevoLibro("222-2222222222"), List.of(novela.getId()));

        Map<Long, List<Categoria>> mapa = libroDao.findAllCategoriasByLibro();

        assertEquals(2, mapa.get(a.getId()).size());
        assertEquals(1, mapa.get(b.getId()).size());
    }

    @Test
    @DisplayName("findByIsbn y countByAutor")
    void consultasAuxiliares() {
        libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of());

        assertTrue(libroDao.findByIsbn("978-84-376-0494-7").isPresent());
        assertTrue(libroDao.findByIsbn("000-0000000000").isEmpty());
        assertEquals(1, libroDao.countByAutor(autor.getId()));
        assertEquals(0, libroDao.countByAutor(999));
    }

    // ---------------------------------------------------------- casos límite

    @Test
    @DisplayName("ISBN duplicado lanza DuplicateException")
    void isbnDuplicado() {
        libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of());

        assertThrows(DuplicateException.class,
                () -> libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of()));
    }

    @Test
    @DisplayName("Autor inexistente (violación de FK) lanza ConflictException")
    void autorInexistente() {
        Libro huerfano = new Libro(null, "Huérfano", "333-3333333333", 2000, 999L);

        assertThrows(ConflictException.class, () -> libroDao.insert(huerfano, List.of()));
    }

    @Test
    @DisplayName("Si falla una categoría se hace rollback y el libro NO queda guardado")
    void rollbackTransaccional() {
        // la categoría 999 no existe -> falla el INSERT en libro_categoria
        assertThrows(ConflictException.class,
                () -> libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of(novela.getId(), 999L)));

        assertTrue(libroDao.findByIsbn("978-84-376-0494-7").isEmpty());
        assertTrue(libroDao.findAll().isEmpty());
    }

    @Test
    @DisplayName("Borrar un autor con libros viola ON DELETE RESTRICT")
    void borrarAutorConLibros() {
        libroDao.insert(nuevoLibro("978-84-376-0494-7"), List.of());

        assertThrows(ConflictException.class, () -> autorDao.delete(autor.getId()));
    }

    @Test
    @DisplayName("update y delete de un libro inexistente devuelven false")
    void inexistente() {
        Libro fantasma = new Libro(999L, "Fantasma", "444-4444444444", 2000, autor.getId());

        assertFalse(libroDao.update(fantasma, List.of()));
        assertFalse(libroDao.delete(999));
        assertTrue(libroDao.findById(999).isEmpty());
    }
}
