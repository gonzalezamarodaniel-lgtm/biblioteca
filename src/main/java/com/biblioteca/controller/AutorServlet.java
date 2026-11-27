package com.biblioteca.controller;

import com.biblioteca.config.AppContextListener;
import com.biblioteca.dto.AutorDTO;
import com.biblioteca.service.AutorService;
import jakarta.servlet.annotation.WebServlet;

@WebServlet("/api/autores/*")
public class AutorServlet extends CrudServlet<AutorDTO> {

    private AutorService service;

    public AutorServlet() {
        super(AutorDTO.class);
    }

    @Override
    public void init() {
        service = (AutorService) getServletContext().getAttribute(AppContextListener.AUTOR_SERVICE);
    }

    @Override
    protected Object listar() { return service.listar(); }

    @Override
    protected Object obtener(long id) { return service.obtener(id); }

    @Override
    protected Object crear(AutorDTO dto) { return service.crear(dto); }

    @Override
    protected Object actualizar(long id, AutorDTO dto) { return service.actualizar(id, dto); }

    @Override
    protected void eliminar(long id) { service.eliminar(id); }
}
