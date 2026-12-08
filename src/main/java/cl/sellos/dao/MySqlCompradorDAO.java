package cl.sellos.dao;

import cl.sellos.db.ConexionBD;
import cl.sellos.exception.PersistenciaException;
import cl.sellos.model.Comprador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlCompradorDAO implements CompradorDAO {

    @Override
    public void insertar(Comprador c) throws PersistenciaException {
        String sql = "INSERT INTO comprador (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre().trim());
            ps.setString(3, c.getCorreo().trim());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se registró el comprador " + c.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Comprador> listar() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM comprador ORDER BY codigo";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Comprador> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los compradores: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Comprador> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM comprador WHERE codigo = ?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existe(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM comprador WHERE codigo = ?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public String ultimoCodigo() throws PersistenciaException {
        String sql = "SELECT MAX(codigo) FROM comprador";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener el último código de comprador: " + e.getMessage(), e);
        }
    }

    private Comprador mapear(ResultSet rs) throws SQLException {
        return new Comprador(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
    }
}
