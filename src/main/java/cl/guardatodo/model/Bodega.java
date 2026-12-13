package cl.guardatodo.model;

import java.math.BigDecimal;

public abstract class Bodega implements Facturable {
    private int id;
    private String codigo;
    private String descripcion;
    private BigDecimal superficieM2;
    private BigDecimal tarifaBase;
    private EstadoArriendo estado;
    private Cliente cliente;

    protected Bodega(int id, String codigo, String descripcion, BigDecimal superficieM2,
                     BigDecimal tarifaBase, EstadoArriendo estado, Cliente cliente) {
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
    public EstadoArriendo getEstado() { return estado; }
    public void setEstado(EstadoArriendo estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
