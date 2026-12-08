package cl.sellos.exception;

/** Error de validación de una regla de negocio (C7). */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
