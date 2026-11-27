package com.biblioteca.model;

/** Entidad que mapea la tabla {@code libro}. */
public class Libro {
    private Long id;
    private String titulo;
    private String isbn;
    private Integer anio;
    private Long autorId;

    public Libro() {
    }

    public Libro(Long id, String titulo, String isbn, Integer anio, Long autorId) {
        this.id = id;
        this.titulo = titulo;
        this.isbn = isbn;
        this.anio = anio;
        this.autorId = autorId;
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
}
