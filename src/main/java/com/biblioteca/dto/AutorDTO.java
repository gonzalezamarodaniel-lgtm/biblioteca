package com.biblioteca.dto;

/** Objeto de transferencia de un autor (entrada y salida de la API). */
public class AutorDTO {
    private Long id;
    private String nombre;
    private String nacionalidad;

    public AutorDTO() {
    }

    public AutorDTO(Long id, String nombre, String nacionalidad) {
        this.id = id;
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }
}
