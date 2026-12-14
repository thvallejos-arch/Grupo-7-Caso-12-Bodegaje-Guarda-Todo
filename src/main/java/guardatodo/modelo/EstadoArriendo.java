package guardatodo.modelo;

public enum EstadoArriendo {
    RESERVADO("Reservado"), OCUPADO("Ocupado"), POR_DESOCUPAR("Por desocupar"), LIBERADO("Liberado");

    private final String texto;
    EstadoArriendo(String texto) { this.texto = texto; }

    public EstadoArriendo siguiente() {
        if (this == RESERVADO) {
            return OCUPADO;
        }
        if (this == OCUPADO) {
            return POR_DESOCUPAR;
        }
        return LIBERADO;
    }
    @Override public String toString() { return texto; }
}
