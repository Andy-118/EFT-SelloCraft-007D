package cl.sellos.model;

public class SelloAutomatico extends OrdenSello {
    private Tamano tamano;   // pequeño o grande
    private Tinta tinta;     // negra o color

    public SelloAutomatico(String codigo, String descripcion, int cantidad, Estado estado, Comprador comprador,
                           Tamano tamano, Tinta tinta) {
        super(codigo, descripcion, cantidad, estado, comprador);
        this.tamano = tamano;
        this.tinta = tinta;
    }

    /** Solicitud nueva: inicia en Pendiente. */
    public SelloAutomatico(String codigo, String descripcion, int cantidad, Comprador comprador,
                           Tamano tamano, Tinta tinta) {
        super(codigo, descripcion, cantidad, comprador);
        this.tamano = tamano;
        this.tinta = tinta;
    }

    /** cantidad × (tarifa por tamaño + recargo por tinta). */
    @Override
    public int calcularValor() {
        return getCantidad() * (tamano.getTarifa() + tinta.getRecargo());
    }

    @Override
    public String getTipo() {
        return "SelloAutomatico";
    }

    @Override
    protected String detalleEspecifico() {
        return "tamaño " + tamano + ", tinta " + tinta;
    }

    @Override
    public String obtenerResumen() {
        return resumenBase();
    }

    public Tamano getTamano() {
        return tamano;
    }

    public void setTamano(Tamano tamano) {
        this.tamano = tamano;
    }

    public Tinta getTinta() {
        return tinta;
    }

    public void setTinta(Tinta tinta) {
        this.tinta = tinta;
    }
}
