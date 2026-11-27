package com.biblioteca.dto;

import java.util.List;

/**
 * Objeto de transferencia de un libro.
 * <ul>
 *   <li>Entrada (POST/PUT): se usan {@code titulo, isbn, anio, autorId, categoriaIds}.</li>
 *   <li>Salida (GET): además se rellenan {@code autorNombre} y {@code categorias}.</li>
 * </ul>
 */
public class LibroDTO {
    private Long id;
    private String titulo;
    private String isbn;
    private Integer anio;
    private Long autorId;
    private String autorNombre;
    private List<Long> categoriaIds;
    private List<CategoriaDTO> categorias;

    public LibroDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public Long getAutorId() { return autorId; }
    public void setAutorId(Long autorId) { this.autorId = autorId; }
    public String getAutorNombre() { return autorNombre; }
    public void setAutorNombre(String autorNombre) { this.autorNombre = autorNombre; }
    public List<Long> getCategoriaIds() { return categoriaIds; }
    public void setCategoriaIds(List<Long> categoriaIds) { this.categoriaIds = categoriaIds; }
    public List<CategoriaDTO> getCategorias() { return categorias; }
    public void setCategorias(List<CategoriaDTO> categorias) { this.categorias = categorias; }
}
