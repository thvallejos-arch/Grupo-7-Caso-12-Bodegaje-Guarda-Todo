package guardatodo.modelo;

import java.time.LocalDate;

public class ArriendoBodega extends Arriendo {
    private final int metros;
    private final boolean climatizada;

    public ArriendoBodega(String codigo, Cliente cliente, LocalDate fecha, int meses, int metros, boolean climatizada) {
        super(codigo, cliente, fecha, meses);
        if (metros < 1 || metros > 30) throw new IllegalArgumentException("Los metros deben estar entre 1 y 30");
        this.metros = metros;
        this.climatizada = climatizada;
    }
    @Override public int calcularValor() {
        int base = metros * 8000;
        if (climatizada) {
            base = base + base * 20 / 100;
        }
        return base;
    }
    @Override public String getTipo() { return "Bodega"; }
    public int getMetros() { return metros; }
    public boolean isClimatizada() { return climatizada; }
}
