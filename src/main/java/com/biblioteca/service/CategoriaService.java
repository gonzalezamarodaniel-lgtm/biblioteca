package com.biblioteca.service;

import com.biblioteca.dao.CategoriaDao;
import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.exception.DuplicateException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Categoria;

import java.util.List;
import java.util.stream.Collectors;

public class CategoriaService {

    private final CategoriaDao categoriaDao;

    public CategoriaService(CategoriaDao categoriaDao) {
        this.categoriaDao = categoriaDao;
    }

    public List<CategoriaDTO> listar() {
        return categoriaDao.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public CategoriaDTO obtener(long id) {
        return categoriaDao.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("No existe la categoría con id " + id));
    }

    public CategoriaDTO crear(CategoriaDTO dto) {
        String nombre = validarNombre(dto);
        if (categoriaDao.findByNombre(nombre).isPresent()) {
            throw new DuplicateException("Ya existe la categoría '" + nombre + "'");
        }
        return toDto(categoriaDao.insert(new Categoria(null, nombre)));
    }

    public CategoriaDTO actualizar(long id, CategoriaDTO dto) {
        String nombre = validarNombre(dto);
        categoriaDao.findByNombre(nombre).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new DuplicateException("Ya existe la categoría '" + nombre + "'");
            }
        });
        Categoria categoria = new Categoria(id, nombre);
        if (!categoriaDao.update(categoria)) {
            throw new NotFoundException("No existe la categoría con id " + id);
        }
        return toDto(categoria);
    }

    public void eliminar(long id) {
        if (!categoriaDao.delete(id)) {
            throw new NotFoundException("No existe la categoría con id " + id);
        }
    }

    private String validarNombre(CategoriaDTO dto) {
        if (dto == null || dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            throw new ValidationException("El nombre de la categoría es obligatorio");
        }
        String nombre = dto.getNombre().trim();
        if (nombre.length() > 60) {
            throw new ValidationException("El nombre de la categoría no puede superar los 60 caracteres");
        }
        return nombre;
    }

    private CategoriaDTO toDto(Categoria c) {
        return new CategoriaDTO(c.getId(), c.getNombre());
    }
}
