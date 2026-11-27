package com.biblioteca.controller;

import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet REST genérico: traduce HTTP a llamadas del servicio y las excepciones a códigos HTTP.
 * No contiene lógica de negocio ni SQL.
 *
 * <pre>
 * GET    /api/x       -> 200  lista
 * GET    /api/x/{id}  -> 200  detalle | 404
 * POST   /api/x       -> 201  creado  | 400 | 409
 * PUT    /api/x/{id}  -> 200  actualizado | 400 | 404 | 409
 * DELETE /api/x/{id}  -> 200  mensaje | 404 | 409
 * </pre>
 */
public abstract class CrudServlet<T> extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(CrudServlet.class.getName());
    private static final Gson GSON = new Gson();

    private final Class<T> dtoClass;

    protected CrudServlet(Class<T> dtoClass) {
        this.dtoClass = dtoClass;
    }

    // --- operaciones que implementa cada recurso (delegan en su servicio) ---
    protected abstract Object listar();

    protected abstract Object obtener(long id);

    protected abstract Object crear(T dto);

    protected abstract Object actualizar(long id, T dto);

    protected abstract void eliminar(long id);

    // ------------------------------------------------------------------ HTTP

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        try {
            super.service(req, resp);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = parseId(req);
        send(resp, HttpServletResponse.SC_OK, id == null ? listar() : obtener(id));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (parseId(req) != null) {
            throw new ValidationException("POST no admite un id en la URL");
        }
        send(resp, HttpServletResponse.SC_CREATED, crear(readBody(req)));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long id = requireId(req);
        send(resp, HttpServletResponse.SC_OK, actualizar(id, readBody(req)));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long id = requireId(req);
        eliminar(id);
        send(resp, HttpServletResponse.SC_OK, Map.of("mensaje", "Eliminado correctamente"));
    }

    // ------------------------------------------------------------------ utilidades

    private T readBody(HttpServletRequest req) throws IOException {
        try (BufferedReader reader = req.getReader()) {
            T body = GSON.fromJson(reader, dtoClass);
            if (body == null) {
                throw new ValidationException("El cuerpo de la petición está vacío");
            }
            return body;
        } catch (JsonParseException e) {
            throw new ValidationException("El cuerpo de la petición no es un JSON válido");
        }
    }

    /** @return el id de la URL, o {@code null} si la petición es sobre la colección. */
    private Long parseId(HttpServletRequest req) {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            return null;
        }
        try {
            return Long.parseLong(path.substring(1));
        } catch (NumberFormatException e) {
            throw new ValidationException("El id de la URL no es un número válido");
        }
    }

    private long requireId(HttpServletRequest req) {
        Long id = parseId(req);
        if (id == null) {
            throw new ValidationException("Falta el id en la URL");
        }
        return id;
    }

    private void send(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.getWriter().write(GSON.toJson(body));
    }

    private void handleError(HttpServletResponse resp, Exception e) throws IOException {
        int status;
        String message;
        if (e instanceof ValidationException) {
            status = HttpServletResponse.SC_BAD_REQUEST;
            message = e.getMessage();
        } else if (e instanceof NotFoundException) {
            status = HttpServletResponse.SC_NOT_FOUND;
            message = e.getMessage();
        } else if (e instanceof ConflictException) {
            status = HttpServletResponse.SC_CONFLICT;
            message = e.getMessage();
        } else {
            LOG.log(Level.SEVERE, "Error interno", e);
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            message = "Error interno del servidor";
        }
        if (!resp.isCommitted()) {
            resp.reset();
            resp.setCharacterEncoding("UTF-8");
            resp.setContentType("application/json");
        }
        send(resp, status, Map.of("error", message));
    }
}
