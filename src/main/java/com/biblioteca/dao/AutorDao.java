package com.biblioteca.dao;

import com.biblioteca.model.Autor;

import java.util.List;
import java.util.Optional;

public interface AutorDao {
    List<Autor> findAll();

    Optional<Autor> findById(long id);

    /** Inserta y devuelve el autor con el id generado. */
    Autor insert(Autor autor);

    /** @return {@code false} si no existe ningún autor con ese id. */
    boolean update(Autor autor);

    /** @return {@code false} si no existe ningún autor con ese id. */
    boolean delete(long id);
}
