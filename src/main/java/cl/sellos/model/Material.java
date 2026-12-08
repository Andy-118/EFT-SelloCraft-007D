package cl.sellos.model;

public enum Material {
    GOMA("Goma", 50), POLIMERO("Polímero", 150);

    private final String etiqueta;
    private final int tarifa;

    Material(String etiqueta, int tarifa) {
        this.etiqueta = etiqueta;
        this.tarifa = tarifa;
    }

    public int getTarifa() {
        return tarifa;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
