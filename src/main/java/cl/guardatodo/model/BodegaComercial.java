package cl.guardatodo.model;

import java.math.BigDecimal;

public class BodegaComercial extends Bodega {
    private String tipoAcceso;

    public BodegaComercial(int id, String codigo, String descripcion, BigDecimal superficieM2,
                           BigDecimal tarifaBase, EstadoArriendo estado, Cliente cliente,
                           String tipoAcceso) {
        super(id, codigo, descripcion, superficieM2, tarifaBase, estado, cliente);
        this.tipoAcceso = tipoAcceso;
    }

    @Override
    public String getTipo() { return "COMERCIAL"; }

    @Override
    public String getDetalleTipo() { return tipoAcceso; }

    @Override
    public BigDecimal calcularTarifaMensual() {
        return getTarifaBase().multiply(new BigDecimal("1.25"));
    }

    public String getTipoAcceso() { return tipoAcceso; }
    public void setTipoAcceso(String tipoAcceso) { this.tipoAcceso = tipoAcceso; }
}
