package cl.guardatodo.model;

public enum EstadoArriendo {
    RESERVADO("Reservado"),
    OCUPADO("Ocupado"),
    POR_DESOCUPAR("Por desocupar"),
    LIBERADO("Liberado");

    private final String nombre;

    EstadoArriendo(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean puedeAvanzar() {
        return this != LIBERADO;
    }

    public EstadoArriendo siguiente() {
        return switch (this) {
            case RESERVADO -> OCUPADO;
            case OCUPADO -> POR_DESOCUPAR;
            case POR_DESOCUPAR -> LIBERADO;
            case LIBERADO -> throw new IllegalStateException("El arriendo ya está liberado.");
        };
    }

    @Override
    public String toString() {
        return nombre;
    }
}
