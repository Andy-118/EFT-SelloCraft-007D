package cl.sellos.exception;

/** Datos del comprador (entidad relacionada) inválidos. */
public class EntidadInvalidaException extends ValidacionException {
    public EntidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
