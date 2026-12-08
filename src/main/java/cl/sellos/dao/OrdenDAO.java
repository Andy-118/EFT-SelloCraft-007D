package cl.sellos.dao;

import cl.sellos.exception.PersistenciaException;
import cl.sellos.model.OrdenSello;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos de solicitudes (no confundir con Resumible). */
public interface OrdenDAO {
    void insertar(OrdenSello orden) throws PersistenciaException;

    void actualizar(OrdenSello orden) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<OrdenSello> listar() throws PersistenciaException;

    Optional<OrdenSello> buscarPorCodigo(String codigo) throws PersistenciaException;

    /** Coincidencia parcial por código de solicitud o nombre del comprador. */
    List<OrdenSello> buscarPorTexto(String texto) throws PersistenciaException;

    List<OrdenSello> buscarPorComprador(String codigoComprador) throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    /** Cuenta las solicitudes del comprador (todos los estados) sin contar la de código "codigoExcluido". */
    int contarPorComprador(String codigoComprador, String codigoExcluido) throws PersistenciaException;

    /** Mayor código registrado o null si no hay. */
    String ultimoCodigo() throws PersistenciaException;
}
