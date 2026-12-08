package cl.sellos.dao;

import cl.sellos.exception.PersistenciaException;
import cl.sellos.model.Comprador;

import java.util.List;
import java.util.Optional;

public interface CompradorDAO {
    void insertar(Comprador comprador) throws PersistenciaException;

    List<Comprador> listar() throws PersistenciaException;

    Optional<Comprador> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    String ultimoCodigo() throws PersistenciaException;
}
