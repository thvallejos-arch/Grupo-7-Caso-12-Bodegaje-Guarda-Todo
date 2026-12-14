package guardatodo.modelo;

import java.time.LocalDate;

public abstract class Arriendo implements Cobrable {
    private final String codigo;
    private final Cliente cliente;
    private final LocalDate fechaInicio;
    private final int meses;
    private EstadoArriendo estado = EstadoArriendo.RESERVADO;

    protected Arriendo(String codigo, Cliente cliente, LocalDate fechaInicio, int meses) {
        if (codigo == null || !codigo.matches("BG-\\d{4}"))
            throw new IllegalArgumentException("Código inválido. Formato: BG-0001");
        if (cliente == null) throw new IllegalArgumentException("Selecciona un cliente");
        if (fechaInicio == null) throw new IllegalArgumentException("Elige la fecha de inicio");
        if (meses < 1 || meses > 36) throw new IllegalArgumentException("Los meses deben estar entre 1 y 36");
        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaInicio = fechaInicio;
        this.meses = meses;
    }

    public abstract int calcularValor();
    public abstract String getTipo();

    public void avanzarEstado() { estado = estado.siguiente(); }
    public void restaurarEstado(EstadoArriendo guardado) { estado = guardado; }

    @Override public String detalleCobro() {
        return codigo + ": $" + calcularValor() + " al mes, total $" + (calcularValor() * meses);
    }

    public String getValorMensual() { return "$" + calcularValor(); }
    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public int getMeses() { return meses; }
    public EstadoArriendo getEstado() { return estado; }
}
