package cl.sellos.exception;

/** R2: un comprador no puede tener más de 5 solicitudes. */
public class LimiteSolicitudesException extends ValidacionException {
    public LimiteSolicitudesException(String comprador, int maximo) {
        super("El comprador " + comprador + " ya tiene el máximo de " + maximo
                + " solicitudes permitidas (se cuentan todos los estados).");
    }
}
