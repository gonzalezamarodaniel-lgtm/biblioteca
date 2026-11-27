package com.biblioteca.dao;

import com.biblioteca.model.Categoria;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCategoriaDao implements CategoriaDao {

    private static final String SELECT = "SELECT id, nombre FROM categoria";

    private final DataSource ds;

    public JdbcCategoriaDao(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Categoria> findAll() {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            List<Categoria> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(map(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al listar categorías");
        }
    }

    @Override
    public Optional<Categoria> findById(long id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al buscar la categoría " + id);
        }
    }

    @Override
    public Optional<Categoria> findByNombre(String nombre) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al buscar la categoría por nombre");
        }
    }

    @Override
    public Categoria insert(Categoria categoria) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO categoria (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNombre());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    categoria.setId(keys.getLong(1));
                }
            }
            return categoria;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al insertar la categoría");
        }
    }

    @Override
    public boolean update(Categoria categoria) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE categoria SET nombre = ? WHERE id = ?")) {
            ps.setString(1, categoria.getNombre());
            ps.setLong(2, categoria.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al actualizar la categoría " + categoria.getId());
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM categoria WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al eliminar la categoría " + id);
        }
    }

    private Categoria map(ResultSet rs) throws SQLException {
        return new Categoria(rs.getLong("id"), rs.getString("nombre"));
    }
}
