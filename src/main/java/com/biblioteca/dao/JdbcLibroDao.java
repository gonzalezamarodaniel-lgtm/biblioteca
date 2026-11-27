package com.biblioteca.dao;

import com.biblioteca.model.Categoria;
import com.biblioteca.model.Libro;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JdbcLibroDao implements LibroDao {

    private static final String SELECT = "SELECT id, titulo, isbn, anio, autor_id FROM libro";

    private final DataSource ds;

    public JdbcLibroDao(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Libro> findAll() {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY titulo");
             ResultSet rs = ps.executeQuery()) {
            List<Libro> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(map(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al listar libros");
        }
    }

    @Override
    public Optional<Libro> findById(long id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al buscar el libro " + id);
        }
    }

    @Override
    public Optional<Libro> findByIsbn(String isbn) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE isbn = ?")) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al buscar el libro por ISBN");
        }
    }

    @Override
    public long countByAutor(long autorId) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM libro WHERE autor_id = ?")) {
            ps.setLong(1, autorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al contar los libros del autor " + autorId);
        }
    }

    @Override
    public List<Categoria> findCategorias(long libroId) {
        String sql = "SELECT c.id, c.nombre FROM categoria c "
                + "JOIN libro_categoria lc ON lc.categoria_id = c.id "
                + "WHERE lc.libro_id = ? ORDER BY c.nombre";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, libroId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Categoria> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Categoria(rs.getLong("id"), rs.getString("nombre")));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al obtener las categorías del libro " + libroId);
        }
    }

    @Override
    public Map<Long, List<Categoria>> findAllCategoriasByLibro() {
        String sql = "SELECT lc.libro_id, c.id, c.nombre FROM libro_categoria lc "
                + "JOIN categoria c ON c.id = lc.categoria_id ORDER BY c.nombre";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<Long, List<Categoria>> mapa = new HashMap<>();
            while (rs.next()) {
                mapa.computeIfAbsent(rs.getLong("libro_id"), k -> new ArrayList<>())
                        .add(new Categoria(rs.getLong("id"), rs.getString("nombre")));
            }
            return mapa;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al obtener las categorías de los libros");
        }
    }

    @Override
    public Libro insert(Libro libro, List<Long> categoriaIds) {
        String sql = "INSERT INTO libro (titulo, isbn, anio, autor_id) VALUES (?, ?, ?, ?)";
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, libro.getTitulo());
                    ps.setString(2, libro.getIsbn());
                    ps.setInt(3, libro.getAnio());
                    ps.setLong(4, libro.getAutorId());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            libro.setId(keys.getLong(1));
                        }
                    }
                }
                insertCategorias(con, libro.getId(), categoriaIds);
                con.commit();
                return libro;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al insertar el libro");
        }
    }

    @Override
    public boolean update(Libro libro, List<Long> categoriaIds) {
        String sql = "UPDATE libro SET titulo = ?, isbn = ?, anio = ?, autor_id = ? WHERE id = ?";
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, libro.getTitulo());
                    ps.setString(2, libro.getIsbn());
                    ps.setInt(3, libro.getAnio());
                    ps.setLong(4, libro.getAutorId());
                    ps.setLong(5, libro.getId());
                    filas = ps.executeUpdate();
                }
                if (filas == 0) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM libro_categoria WHERE libro_id = ?")) {
                    ps.setLong(1, libro.getId());
                    ps.executeUpdate();
                }
                insertCategorias(con, libro.getId(), categoriaIds);
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al actualizar el libro " + libro.getId());
        }
    }

    @Override
    public boolean delete(long id) {
        // libro_categoria se limpia sola gracias a ON DELETE CASCADE
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM libro WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al eliminar el libro " + id);
        }
    }

    private void insertCategorias(Connection con, long libroId, List<Long> categoriaIds) throws SQLException {
        if (categoriaIds == null || categoriaIds.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO libro_categoria (libro_id, categoria_id) VALUES (?, ?)")) {
            for (Long categoriaId : categoriaIds) {
                ps.setLong(1, libroId);
                ps.setLong(2, categoriaId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Libro map(ResultSet rs) throws SQLException {
        return new Libro(rs.getLong("id"), rs.getString("titulo"), rs.getString("isbn"),
                rs.getInt("anio"), rs.getLong("autor_id"));
    }
}
