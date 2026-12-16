package modelo;

public enum EstadoVuelo {
    A_TIEMPO("A tiempo"),
    RETRASADO("Retrasado"),
    CANCELADO("Cancelado");

    private final String descripcion;

    EstadoVuelo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
