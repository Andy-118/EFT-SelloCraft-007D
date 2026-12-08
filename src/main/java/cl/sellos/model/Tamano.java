package cl.sellos.model;

public enum Tamano {
    PEQUENO("Pequeño", 2000), GRANDE("Grande", 3500);

    private final String etiqueta;
    private final int tarifa;

    Tamano(String etiqueta, int tarifa) {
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
