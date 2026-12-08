package cl.sellos.model;

public class SelloManual extends OrdenSello {
    private int caracteres;      // 1..500
    private Material material;   // goma o polímero

    public SelloManual(String codigo, String descripcion, int cantidad, Estado estado, Comprador comprador,
                       int caracteres, Material material) {
        super(codigo, descripcion, cantidad, estado, comprador);
        this.caracteres = caracteres;
        this.material = material;
    }

    /** Solicitud nueva: inicia en Pendiente. */
    public SelloManual(String codigo, String descripcion, int cantidad, Comprador comprador,
                       int caracteres, Material material) {
        super(codigo, descripcion, cantidad, comprador);
        this.caracteres = caracteres;
        this.material = material;
    }

    /** cantidad × caracteres × tarifa del material. */
    @Override
    public int calcularValor() {
        return getCantidad() * caracteres * material.getTarifa();
    }

    @Override
    public String getTipo() {
        return "SelloManual";
    }

    @Override
    protected String detalleEspecifico() {
        return caracteres + " caracteres, material " + material;
    }

    @Override
    public String obtenerResumen() {
        return resumenBase();
    }

    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) {
        this.caracteres = caracteres;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }
}
