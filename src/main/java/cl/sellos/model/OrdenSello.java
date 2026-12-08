package cl.sellos.model;

import cl.sellos.util.Formato;

/** C1: elemento principal (clase abstracta). */
public abstract class OrdenSello implements Resumible {
    private final String codigo;     // SEL-0001, inmutable (C5)
    private String descripcion;
    private int cantidad;
    private Estado estado;
    private Comprador comprador;

    protected OrdenSello(String codigo, String descripcion, int cantidad, Estado estado, Comprador comprador) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.estado = estado;
        this.comprador = comprador;
    }

    /** Toda solicitud nueva inicia en Pendiente (C6). */
    protected OrdenSello(String codigo, String descripcion, int cantidad, Comprador comprador) {
        this(codigo, descripcion, cantidad, Estado.PENDIENTE, comprador);
    }

    /** C2: costo total en pesos chilenos; cada subtipo lo redefine. */
    public abstract int calcularValor();

    /** Nombre del subtipo para mostrar en la tabla. */
    public abstract String getTipo();

    /** Texto con los datos propios del subtipo. */
    protected abstract String detalleEspecifico();

    /** Parte común del resumen, reutilizada por los subtipos. */
    protected String resumenBase() {
        return String.format("Solicitud %s (%s)%nComprador: %s <%s>%nDescripción: %s%nCantidad: %d unidad(es)%n"
                        + "Detalle: %s%nEstado: %s%nValor total: %s",
                codigo, getTipo(), comprador.getNombre(), comprador.getCorreo(), descripcion, cantidad,
                detalleEspecifico(), estado, Formato.pesos(calcularValor()));
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        this.comprador = comprador;
    }
}
