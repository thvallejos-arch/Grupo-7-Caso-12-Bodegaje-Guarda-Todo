package cl.guardatodo.model;

import java.math.BigDecimal;

public class BodegaPersonal extends Bodega {
    private String nivelSeguridad;

    public BodegaPersonal(int id, String codigo, String descripcion, BigDecimal superficieM2,
                          BigDecimal tarifaBase, EstadoArriendo estado, Cliente cliente,
                          String nivelSeguridad) {
        super(id, codigo, descripcion, superficieM2, tarifaBase, estado, cliente);
        this.nivelSeguridad = nivelSeguridad;
    }

    @Override
    public String getTipo() { return "PERSONAL"; }

    @Override
    public String getDetalleTipo() { return nivelSeguridad; }

    @Override
    public BigDecimal calcularTarifaMensual() {
        return getTarifaBase().multiply(new BigDecimal("1.10"));
    }

    public String getNivelSeguridad() { return nivelSeguridad; }
    public void setNivelSeguridad(String nivelSeguridad) { this.nivelSeguridad = nivelSeguridad; }
}
