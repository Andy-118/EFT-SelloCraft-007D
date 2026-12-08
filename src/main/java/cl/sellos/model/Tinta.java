package cl.sellos.model;

public enum Tinta {
    NEGRA("Negra", 0), COLOR("Color", 500);

    private final String etiqueta;
    private final int recargo;

    Tinta(String etiqueta, int recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public int getRecargo() {
        return recargo;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
