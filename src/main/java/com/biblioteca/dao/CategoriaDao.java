package com.biblioteca.dao;

import com.biblioteca.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaDao {
    List<Categoria> findAll();

    Optional<Categoria> findById(long id);

    Optional<Categoria> findByNombre(String nombre);

    Categoria insert(Categoria categoria);

    boolean update(Categoria categoria);

    boolean delete(long id);
}
