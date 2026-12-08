package cl.sellos.model;

public enum Estado {
    PENDIENTE("Pendiente"), EN_PROCESO("En proceso"), FINALIZADA("Finalizada");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
