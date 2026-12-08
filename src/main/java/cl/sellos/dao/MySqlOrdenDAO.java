package cl.sellos.dao;

import cl.sellos.db.ConexionBD;
import cl.sellos.exception.PersistenciaException;
import cl.sellos.model.Comprador;
import cl.sellos.model.Estado;
import cl.sellos.model.Material;
import cl.sellos.model.OrdenSello;
import cl.sellos.model.SelloAutomatico;
import cl.sellos.model.SelloManual;
import cl.sellos.model.Tamano;
import cl.sellos.model.Tinta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación concreta del DAO sobre MySQL. Todo con PreparedStatement. */
public class MySqlOrdenDAO implements OrdenDAO {

    private static final String BASE = """
            SELECT o.codigo, o.descripcion, o.cantidad, o.estado, o.tipo, o.comprador_codigo,
                   c.nombre, c.correo,
                   m.caracteres, m.material,
                   a.tamano, a.tinta
            FROM orden_sello o
            JOIN comprador c ON c.codigo = o.comprador_codigo
            LEFT JOIN sello_manual m ON m.codigo = o.codigo
            LEFT JOIN sello_automatico a ON a.codigo = o.codigo
            """;

    // ---------------------------------------------------------------- INSERT
    @Override
    public void insertar(OrdenSello o) throws PersistenciaException {
        String sql = "INSERT INTO orden_sello (codigo, descripcion, cantidad, estado, tipo, comprador_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.abrir()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, o.getCodigo());
                    ps.setString(2, o.getDescripcion().trim());
                    ps.setInt(3, o.getCantidad());
                    ps.setString(4, o.getEstado().name());
                    ps.setString(5, tipoBD(o));
                    ps.setString(6, o.getComprador().getCodigo());
                    verificarFilas(ps.executeUpdate(), "registrar la solicitud " + o.getCodigo());
                }
                insertarSubtipo(cn, o);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la solicitud: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- UPDATE
    @Override
    public void actualizar(OrdenSello o) throws PersistenciaException {
        String sql = "UPDATE orden_sello SET descripcion = ?, cantidad = ?, estado = ?, tipo = ?, "
                + "comprador_codigo = ? WHERE codigo = ?";
        try (Connection cn = ConexionBD.abrir()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, o.getDescripcion().trim());
                    ps.setInt(2, o.getCantidad());
                    ps.setString(3, o.getEstado().name());
                    ps.setString(4, tipoBD(o));
                    ps.setString(5, o.getComprador().getCodigo());
                    ps.setString(6, o.getCodigo());
                    verificarFilas(ps.executeUpdate(), "actualizar la solicitud " + o.getCodigo());
                }
                // El subtipo puede haber cambiado: se limpian ambas tablas y se inserta la correcta.
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM sello_manual WHERE codigo = ?")) {
                    ps.setString(1, o.getCodigo());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM sello_automatico WHERE codigo = ?")) {
                    ps.setString(1, o.getCodigo());
                    ps.executeUpdate();
                }
                insertarSubtipo(cn, o);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la solicitud: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- DELETE
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM orden_sello WHERE codigo = ?";   // los subtipos caen por ON DELETE CASCADE
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate(), "eliminar la solicitud " + codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la solicitud: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- SELECT
    @Override
    public List<OrdenSello> listar() throws PersistenciaException {
        return consultar("ORDER BY o.codigo");
    }

    @Override
    public Optional<OrdenSello> buscarPorCodigo(String codigo) throws PersistenciaException {
        return consultar("WHERE o.codigo = ?", codigo).stream().findFirst();
    }

    @Override
    public List<OrdenSello> buscarPorTexto(String texto) throws PersistenciaException {
        String patron = "%" + texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return consultar("WHERE o.codigo LIKE ? OR c.nombre LIKE ? ORDER BY o.codigo", patron, patron);
    }

    @Override
    public List<OrdenSello> buscarPorComprador(String codigoComprador) throws PersistenciaException {
        return consultar("WHERE o.comprador_codigo = ? ORDER BY o.codigo", codigoComprador);
    }

    @Override
    public boolean existe(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM orden_sello WHERE codigo = ?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorComprador(String codigoComprador, String codigoExcluido) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_sello WHERE comprador_codigo = ? AND codigo <> ?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigoComprador);
            ps.setString(2, codigoExcluido == null ? "" : codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar las solicitudes del comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public String ultimoCodigo() throws PersistenciaException {
        String sql = "SELECT MAX(codigo) FROM orden_sello";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener el último código: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- auxiliares
    private List<OrdenSello> consultar(String complemento, String... parametros) throws PersistenciaException {
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(BASE + complemento)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<OrdenSello> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar las solicitudes: " + e.getMessage(), e);
        }
    }

    /** Mapea la fila al subtipo correcto. */
    private OrdenSello mapear(ResultSet rs) throws SQLException {
        Comprador comprador = new Comprador(rs.getString("comprador_codigo"), rs.getString("nombre"),
                rs.getString("correo"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad");
        Estado estado = Estado.valueOf(rs.getString("estado"));

        if ("MANUAL".equals(rs.getString("tipo"))) {
            return new SelloManual(codigo, descripcion, cantidad, estado, comprador,
                    rs.getInt("caracteres"), Material.valueOf(rs.getString("material")));
        }
        return new SelloAutomatico(codigo, descripcion, cantidad, estado, comprador,
                Tamano.valueOf(rs.getString("tamano")), Tinta.valueOf(rs.getString("tinta")));
    }

    private void insertarSubtipo(Connection cn, OrdenSello o) throws SQLException, PersistenciaException {
        if (o instanceof SelloManual m) {
            String sql = "INSERT INTO sello_manual (codigo, caracteres, material) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, m.getCodigo());
                ps.setInt(2, m.getCaracteres());
                ps.setString(3, m.getMaterial().name());
                verificarFilas(ps.executeUpdate(), "guardar los datos del sello manual");
            }
        } else if (o instanceof SelloAutomatico a) {
            String sql = "INSERT INTO sello_automatico (codigo, tamano, tinta) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, a.getCodigo());
                ps.setString(2, a.getTamano().name());
                ps.setString(3, a.getTinta().name());
                verificarFilas(ps.executeUpdate(), "guardar los datos del sello automático");
            }
        }
    }

    private String tipoBD(OrdenSello o) {
        return (o instanceof SelloManual) ? "MANUAL" : "AUTOMATICO";
    }

    /** Verifica filas afectadas: evita mostrar éxito falso. */
    private void verificarFilas(int filas, String operacion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + operacion + " (filas afectadas: " + filas + ").");
        }
    }
}
