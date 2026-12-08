package cl.sellos.model;

/** C4: entidad relacionada. Una entidad puede tener 0..N solicitudes. */
public class Comprador {
    private final String codigo;   // ENT-0001
    private String nombre;
    private String correo;

    public Comprador(String codigo, String nombre, String correo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
