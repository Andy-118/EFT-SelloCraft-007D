package cl.sellos.util;

import cl.sellos.exception.EntidadInvalidaException;
import cl.sellos.exception.ValidacionException;
import cl.sellos.model.Comprador;
import cl.sellos.model.OrdenSello;
import cl.sellos.model.SelloAutomatico;
import cl.sellos.model.SelloManual;

import java.util.regex.Pattern;

/** C7: reglas de validación con mensajes descriptivos. */
public final class Validador {
    private static final Pattern CODIGO_ORDEN = Pattern.compile("^SEL-\\d{4}$");
    private static final Pattern CODIGO_COMPRADOR = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private Validador() {
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    public static void validarComprador(Comprador c) throws EntidadInvalidaException {
        if (c == null) {
            throw new EntidadInvalidaException("Debe seleccionar o registrar un comprador.");
        }
        if (vacio(c.getCodigo()) || !CODIGO_COMPRADOR.matcher(c.getCodigo()).matches()) {
            throw new EntidadInvalidaException("El código del comprador debe tener el formato ENT-0001.");
        }
        if (vacio(c.getNombre())) {
            throw new EntidadInvalidaException("El nombre del comprador no puede estar vacío.");
        }
        if (vacio(c.getCorreo())) {
            throw new EntidadInvalidaException("El correo del comprador no puede estar vacío.");
        }
        if (!CORREO.matcher(c.getCorreo().trim()).matches()) {
            throw new EntidadInvalidaException("El correo del comprador no tiene un formato válido (ej: nombre@dominio.cl).");
        }
    }

    public static void validarOrden(OrdenSello o) throws ValidacionException {
        if (vacio(o.getCodigo()) || !CODIGO_ORDEN.matcher(o.getCodigo()).matches()) {
            throw new ValidacionException("El código debe tener el formato SEL-0001 (SEL- y cuatro dígitos).");
        }
        if (vacio(o.getDescripcion())) {
            throw new ValidacionException("La descripción no puede estar vacía.");
        }
        if (o.getCantidad() < 1 || o.getCantidad() > 100) {
            throw new ValidacionException("La cantidad de unidades debe estar entre 1 y 100.");
        }
        if (o.getEstado() == null) {
            throw new ValidacionException("Debe seleccionar un estado.");
        }
        validarComprador(o.getComprador());

        if (o instanceof SelloManual m) {
            if (m.getCaracteres() < 1 || m.getCaracteres() > 500) {
                throw new ValidacionException("Los caracteres del sello manual deben estar entre 1 y 500.");
            }
            if (m.getMaterial() == null) {
                throw new ValidacionException("Debe seleccionar el material (goma o polímero).");
            }
        } else if (o instanceof SelloAutomatico a) {
            if (a.getTamano() == null) {
                throw new ValidacionException("Debe seleccionar el tamaño (pequeño o grande).");
            }
            if (a.getTinta() == null) {
                throw new ValidacionException("Debe seleccionar la tinta (negra o color).");
            }
        } else {
            throw new ValidacionException("Tipo de solicitud no reconocido.");
        }
    }
}
