package com.biblioteca.dao;

import com.biblioteca.model.Categoria;
import com.biblioteca.model.Libro;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface LibroDao {
    List<Libro> findAll();

    Optional<Libro> findById(long id);

    Optional<Libro> findByIsbn(String isbn);

    long countByAutor(long autorId);

    /** Categorías de un libro concreto. */
    List<Categoria> findCategorias(long libroId);

    /** Categorías de todos los libros en una sola consulta (clave: id del libro). */
    Map<Long, List<Categoria>> findAllCategoriasByLibro();

    /** Inserta el libro y sus categorías en una única transacción. */
    Libro insert(Libro libro, List<Long> categoriaIds);

    /** Actualiza el libro y reemplaza sus categorías en una única transacción. */
    boolean update(Libro libro, List<Long> categoriaIds);

    boolean delete(long id);
}
