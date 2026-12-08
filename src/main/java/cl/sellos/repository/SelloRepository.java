package cl.sellos.repository;

import cl.sellos.dao.CompradorDAO;
import cl.sellos.dao.OrdenDAO;
import cl.sellos.exception.CodigoDuplicadoException;
import cl.sellos.exception.LimiteSolicitudesException;
import cl.sellos.exception.PersistenciaException;
import cl.sellos.exception.ValidacionException;
import cl.sellos.model.Comprador;
import cl.sellos.model.OrdenSello;
import cl.sellos.util.Validador;

import java.util.List;

/**
 * Centraliza las operaciones. Depende de los contratos DAO (inyectados por constructor),
 * nunca de la implementación concreta. Los controladores solo hablan con esta clase.
 */
public class SelloRepository {
    public static final int MAX_SOLICITUDES_POR_COMPRADOR = 5;   // R2

    private final OrdenDAO ordenDAO;
    private final CompradorDAO compradorDAO;

    public SelloRepository(OrdenDAO ordenDAO, CompradorDAO compradorDAO) {
        this.ordenDAO = ordenDAO;
        this.compradorDAO = compradorDAO;
    }

    // ------------------------------------------------------------ consultas
    public List<OrdenSello> listar() throws PersistenciaException {
        return ordenDAO.listar();
    }

    /** Sobrecarga 1: búsqueda por código de solicitud o nombre de comprador (texto parcial). */
    public List<OrdenSello> buscar(String texto) throws PersistenciaException {
        if (texto == null || texto.isBlank()) {
            return ordenDAO.listar();
        }
        return ordenDAO.buscarPorTexto(texto.trim());
    }

    /** Sobrecarga 2: búsqueda por entidad relacionada. */
    public List<OrdenSello> buscar(Comprador comprador) throws PersistenciaException {
        return ordenDAO.buscarPorComprador(comprador.getCodigo());
    }

    public List<Comprador> listarCompradores() throws PersistenciaException {
        return compradorDAO.listar();
    }

    public boolean existeComprador(String codigo) throws PersistenciaException {
        return compradorDAO.existe(codigo);
    }

    public String siguienteCodigoOrden() throws PersistenciaException {
        return siguiente(ordenDAO.ultimoCodigo(), "SEL-");
    }

    public String siguienteCodigoComprador() throws PersistenciaException {
        return siguiente(compradorDAO.ultimoCodigo(), "ENT-");
    }

    // ------------------------------------------------------------ operaciones
    public void registrar(OrdenSello orden) throws ValidacionException, PersistenciaException {
        Validador.validarOrden(orden);
        if (ordenDAO.existe(orden.getCodigo())) {
            throw new CodigoDuplicadoException(orden.getCodigo());
        }
        verificarLimite(orden);
        asegurarComprador(orden.getComprador());
        ordenDAO.insertar(orden);
    }

    public void actualizar(OrdenSello orden) throws ValidacionException, PersistenciaException {
        Validador.validarOrden(orden);
        if (!ordenDAO.existe(orden.getCodigo())) {
            throw new ValidacionException("La solicitud " + orden.getCodigo() + " ya no existe.");
        }
        verificarLimite(orden);
        asegurarComprador(orden.getComprador());
        ordenDAO.actualizar(orden);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        ordenDAO.eliminar(codigo);
    }

    // ------------------------------------------------------------ privados
    /** R2: cuenta las demás solicitudes del comprador (excluye la que se edita, para no contarla dos veces). */
    private void verificarLimite(OrdenSello orden) throws LimiteSolicitudesException, PersistenciaException {
        int otras = ordenDAO.contarPorComprador(orden.getComprador().getCodigo(), orden.getCodigo());
        if (otras >= MAX_SOLICITUDES_POR_COMPRADOR) {
            throw new LimiteSolicitudesException(orden.getComprador().getNombre(), MAX_SOLICITUDES_POR_COMPRADOR);
        }
    }

    /** Si el comprador no existe, se registra durante el ingreso. */
    private void asegurarComprador(Comprador comprador) throws PersistenciaException {
        if (!compradorDAO.existe(comprador.getCodigo())) {
            compradorDAO.insertar(comprador);
        }
    }

    private String siguiente(String ultimo, String prefijo) {
        int numero = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(prefijo.length()));
        return String.format("%s%04d", prefijo, numero + 1);
    }
}
