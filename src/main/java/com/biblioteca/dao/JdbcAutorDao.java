package com.biblioteca.dao;

import com.biblioteca.model.Autor;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAutorDao implements AutorDao {

    private static final String SELECT = "SELECT id, nombre, nacionalidad FROM autor";

    private final DataSource ds;

    public JdbcAutorDao(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Autor> findAll() {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            List<Autor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(map(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al listar autores");
        }
    }

    @Override
    public Optional<Autor> findById(long id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al buscar el autor " + id);
        }
    }

    @Override
    public Autor insert(Autor autor) {
        String sql = "INSERT INTO autor (nombre, nacionalidad) VALUES (?, ?)";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, autor.getNombre());
            ps.setString(2, autor.getNacionalidad());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    autor.setId(keys.getLong(1));
                }
            }
            return autor;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al insertar el autor");
        }
    }

    @Override
    public boolean update(Autor autor) {
        String sql = "UPDATE autor SET nombre = ?, nacionalidad = ? WHERE id = ?";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, autor.getNombre());
            ps.setString(2, autor.getNacionalidad());
            ps.setLong(3, autor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al actualizar el autor " + autor.getId());
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM autor WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate(e, "Error al eliminar el autor " + id);
        }
    }

    private Autor map(ResultSet rs) throws SQLException {
        return new Autor(rs.getLong("id"), rs.getString("nombre"), rs.getString("nacionalidad"));
    }
}
