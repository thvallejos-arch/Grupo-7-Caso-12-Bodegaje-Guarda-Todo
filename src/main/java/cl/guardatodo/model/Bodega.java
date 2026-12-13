package cl.guardatodo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Bodega implements Facturable {
    private int id;
    private String codigo;
    private String descripcion;
    private BigDecimal superficieM2;
    private BigDecimal tarifaBase;
    private EstadoBodega estado;
    private Cliente cliente;

    protected Bodega(int id, String codigo, String descripcion, BigDecimal superficieM2,
                     BigDecimal tarifaBase, EstadoBodega estado, Cliente cliente) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.superficieM2 = superficieM2;
        this.tarifaBase = tarifaBase;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract String getTipo();
    public abstract String getDetalleTipo();

    public BigDecimal calcularTarifaMensual(BigDecimal descuentoPorcentual) {
        if (descuentoPorcentual == null
                || descuentoPorcentual.signum() < 0
                || descuentoPorcentual.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100 por ciento.");
        }
        return calcularTarifaMensual()
                .multiply(new BigDecimal("100").subtract(descuentoPorcentual))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getSuperficieM2() { return superficieM2; }
    public void setSuperficieM2(BigDecimal superficieM2) { this.superficieM2 = superficieM2; }
    public BigDecimal getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(BigDecimal tarifaBase) { this.tarifaBase = tarifaBase; }
    public EstadoBodega getEstado() { return estado; }
    public void setEstado(EstadoBodega estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
