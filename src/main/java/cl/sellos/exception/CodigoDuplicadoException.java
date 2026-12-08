package cl.sellos.exception;

/** El código de la solicitud ya existe. */
public class CodigoDuplicadoException extends ValidacionException {
    public CodigoDuplicadoException(String codigo) {
        super("Ya existe una solicitud con el código " + codigo + ".");
    }
}
