package com.biblioteca.controller;

import com.biblioteca.config.AppContextListener;
import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.service.CategoriaService;
import jakarta.servlet.annotation.WebServlet;

@WebServlet("/api/categorias/*")
public class CategoriaServlet extends CrudServlet<CategoriaDTO> {

    private CategoriaService service;

    public CategoriaServlet() {
        super(CategoriaDTO.class);
    }

    @Override
    public void init() {
        service = (CategoriaService) getServletContext().getAttribute(AppContextListener.CATEGORIA_SERVICE);
    }

    @Override
    protected Object listar() { return service.listar(); }

    @Override
    protected Object obtener(long id) { return service.obtener(id); }

    @Override
    protected Object crear(CategoriaDTO dto) { return service.crear(dto); }

    @Override
    protected Object actualizar(long id, CategoriaDTO dto) { return service.actualizar(id, dto); }

    @Override
    protected void eliminar(long id) { service.eliminar(id); }
}
