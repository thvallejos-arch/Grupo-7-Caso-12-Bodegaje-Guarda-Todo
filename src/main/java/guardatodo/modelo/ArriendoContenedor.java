package guardatodo.modelo;

import java.time.LocalDate;

public class ArriendoContenedor extends Arriendo {
    private final int pies;
    private final boolean seguro;

    public ArriendoContenedor(String codigo, Cliente cliente, LocalDate fecha, int meses, int pies, boolean seguro) {
        super(codigo, cliente, fecha, meses);
        if (pies != 10 && pies != 20 && pies != 40)
            throw new IllegalArgumentException("El tamaño debe ser 10, 20 o 40 pies");
        this.pies = pies;
        this.seguro = seguro;
    }
    @Override public int calcularValor() {
        int base;
        if (pies == 10) {
            base = 45000;
        } else if (pies == 20) {
            base = 70000;
        } else {
            base = 120000;
        }
        if (seguro) {
            base = base + 10000;
        }
        return base;
    }
    @Override public String getTipo() { return "Contenedor"; }
    public int getPies() { return pies; }
    public boolean isSeguro() { return seguro; }
}
