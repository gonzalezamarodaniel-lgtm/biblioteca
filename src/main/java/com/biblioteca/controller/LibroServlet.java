package com.biblioteca.controller;

import com.biblioteca.config.AppContextListener;
import com.biblioteca.dto.LibroDTO;
import com.biblioteca.service.LibroService;
import jakarta.servlet.annotation.WebServlet;

@WebServlet("/api/libros/*")
public class LibroServlet extends CrudServlet<LibroDTO> {

    private LibroService service;

    public LibroServlet() {
        super(LibroDTO.class);
    }

    @Override
    public void init() {
        service = (LibroService) getServletContext().getAttribute(AppContextListener.LIBRO_SERVICE);
    }

    @Override
    protected Object listar() { return service.listar(); }

    @Override
    protected Object obtener(long id) { return service.obtener(id); }

    @Override
    protected Object crear(LibroDTO dto) { return service.crear(dto); }

    @Override
    protected Object actualizar(long id, LibroDTO dto) { return service.actualizar(id, dto); }

    @Override
    protected void eliminar(long id) { service.eliminar(id); }
}
