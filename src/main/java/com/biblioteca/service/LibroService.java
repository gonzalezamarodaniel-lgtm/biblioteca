package com.biblioteca.service;

import com.biblioteca.dao.AutorDao;
import com.biblioteca.dao.CategoriaDao;
import com.biblioteca.dao.LibroDao;
import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.dto.LibroDTO;
import com.biblioteca.exception.DuplicateException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Categoria;
import com.biblioteca.model.Libro;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class LibroService {

    private static final Pattern ISBN = Pattern.compile("^[0-9Xx-]{10,20}$");
    private static final int ANIO_MINIMO = 1000;

    private final LibroDao libroDao;
    private final AutorDao autorDao;
    private final CategoriaDao categoriaDao;

    public LibroService(LibroDao libroDao, AutorDao autorDao, CategoriaDao categoriaDao) {
        this.libroDao = libroDao;
        this.autorDao = autorDao;
        this.categoriaDao = categoriaDao;
    }

    public List<LibroDTO> listar() {
        Map<Long, String> autores = autorDao.findAll().stream()
                .collect(Collectors.toMap(Autor::getId, Autor::getNombre));
        Map<Long, List<Categoria>> categorias = libroDao.findAllCategoriasByLibro();
        return libroDao.findAll().stream()
                .map(l -> toDto(l, autores.get(l.getAutorId()),
                        categorias.getOrDefault(l.getId(), List.of())))
                .collect(Collectors.toList());
    }

    public LibroDTO obtener(long id) {
        Libro libro = libroDao.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el libro con id " + id));
        String autor = autorDao.findById(libro.getAutorId()).map(Autor::getNombre).orElse(null);
        return toDto(libro, autor, libroDao.findCategorias(id));
    }

    public LibroDTO crear(LibroDTO dto) {
        Libro libro = validar(dto);
        List<Long> categoriaIds = validarReferencias(dto, libro);
        if (libroDao.findByIsbn(libro.getIsbn()).isPresent()) {
            throw new DuplicateException("Ya existe un libro con el ISBN " + libro.getIsbn());
        }
        Libro creado = libroDao.insert(libro, categoriaIds);
        return obtener(creado.getId());
    }

    public LibroDTO actualizar(long id, LibroDTO dto) {
        Libro libro = validar(dto);
        libro.setId(id);
        List<Long> categoriaIds = validarReferencias(dto, libro);
        libroDao.findByIsbn(libro.getIsbn()).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new DuplicateException("Ya existe un libro con el ISBN " + libro.getIsbn());
            }
        });
        if (!libroDao.update(libro, categoriaIds)) {
            throw new NotFoundException("No existe el libro con id " + id);
        }
        return obtener(id);
    }

    public void eliminar(long id) {
        if (!libroDao.delete(id)) {
            throw new NotFoundException("No existe el libro con id " + id);
        }
    }

    // ------------------------------------------------------------------ validaciones

    private Libro validar(LibroDTO dto) {
        if (dto == null) {
            throw new ValidationException("Faltan los datos del libro");
        }
        String titulo = dto.getTitulo() == null ? "" : dto.getTitulo().trim();
        if (titulo.isEmpty()) {
            throw new ValidationException("El título es obligatorio");
        }
        if (titulo.length() > 200) {
            throw new ValidationException("El título no puede superar los 200 caracteres");
        }
        String isbn = dto.getIsbn() == null ? "" : dto.getIsbn().trim();
        if (isbn.isEmpty()) {
            throw new ValidationException("El ISBN es obligatorio");
        }
        if (!ISBN.matcher(isbn).matches()) {
            throw new ValidationException("El ISBN no es válido (10-20 caracteres: dígitos, X y guiones)");
        }
        Integer anio = dto.getAnio();
        int anioMaximo = Year.now().getValue();
        if (anio == null || anio < ANIO_MINIMO || anio > anioMaximo) {
            throw new ValidationException("El año debe estar entre " + ANIO_MINIMO + " y " + anioMaximo);
        }
        if (dto.getAutorId() == null) {
            throw new ValidationException("El autor es obligatorio");
        }
        return new Libro(null, titulo, isbn, anio, dto.getAutorId());
    }

    /** Comprueba que el autor y las categorías existen y devuelve los ids de categoría sin duplicados. */
    private List<Long> validarReferencias(LibroDTO dto, Libro libro) {
        if (autorDao.findById(libro.getAutorId()).isEmpty()) {
            throw new ValidationException("El autor indicado no existe");
        }
        List<Long> ids = new ArrayList<>(new LinkedHashSet<>(
                dto.getCategoriaIds() == null ? List.<Long>of() : dto.getCategoriaIds()));
        for (Long categoriaId : ids) {
            if (categoriaId == null || categoriaDao.findById(categoriaId).isEmpty()) {
                throw new ValidationException("La categoría con id " + categoriaId + " no existe");
            }
        }
        return ids;
    }

    private LibroDTO toDto(Libro libro, String autorNombre, List<Categoria> categorias) {
        LibroDTO dto = new LibroDTO();
        dto.setId(libro.getId());
        dto.setTitulo(libro.getTitulo());
        dto.setIsbn(libro.getIsbn());
        dto.setAnio(libro.getAnio());
        dto.setAutorId(libro.getAutorId());
        dto.setAutorNombre(autorNombre);
        dto.setCategorias(categorias.stream()
                .map(c -> new CategoriaDTO(c.getId(), c.getNombre()))
                .collect(Collectors.toList()));
        dto.setCategoriaIds(categorias.stream().map(Categoria::getId).collect(Collectors.toList()));
        return dto;
    }
}
