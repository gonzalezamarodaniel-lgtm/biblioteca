package com.biblioteca.service;

import com.biblioteca.dao.AutorDao;
import com.biblioteca.dao.LibroDao;
import com.biblioteca.dto.AutorDTO;
import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Autor;

import java.util.List;
import java.util.stream.Collectors;

public class AutorService {

    private final AutorDao autorDao;
    private final LibroDao libroDao;

    public AutorService(AutorDao autorDao, LibroDao libroDao) {
        this.autorDao = autorDao;
        this.libroDao = libroDao;
    }

    public List<AutorDTO> listar() {
        return autorDao.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public AutorDTO obtener(long id) {
        return autorDao.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("No existe el autor con id " + id));
    }

    public AutorDTO crear(AutorDTO dto) {
        Autor autor = validar(dto);
        return toDto(autorDao.insert(autor));
    }

    public AutorDTO actualizar(long id, AutorDTO dto) {
        Autor autor = validar(dto);
        autor.setId(id);
        if (!autorDao.update(autor)) {
            throw new NotFoundException("No existe el autor con id " + id);
        }
        return toDto(autor);
    }

    public void eliminar(long id) {
        if (autorDao.findById(id).isEmpty()) {
            throw new NotFoundException("No existe el autor con id " + id);
        }
        if (libroDao.countByAutor(id) > 0) {
            throw new ConflictException("No se puede eliminar un autor que tiene libros asociados");
        }
        autorDao.delete(id);
    }

    private Autor validar(AutorDTO dto) {
        if (dto == null) {
            throw new ValidationException("Faltan los datos del autor");
        }
        String nombre = dto.getNombre() == null ? "" : dto.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new ValidationException("El nombre del autor es obligatorio");
        }
        if (nombre.length() > 100) {
            throw new ValidationException("El nombre del autor no puede superar los 100 caracteres");
        }
        String nacionalidad = dto.getNacionalidad() == null ? null : dto.getNacionalidad().trim();
        if (nacionalidad != null && nacionalidad.length() > 60) {
            throw new ValidationException("La nacionalidad no puede superar los 60 caracteres");
        }
        if (nacionalidad != null && nacionalidad.isEmpty()) {
            nacionalidad = null;
        }
        return new Autor(null, nombre, nacionalidad);
    }

    private AutorDTO toDto(Autor a) {
        return new AutorDTO(a.getId(), a.getNombre(), a.getNacionalidad());
    }
}
