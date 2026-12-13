package cl.guardatodo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BodegaPolimorfismoTest {
    @Test
    void calculaTarifaSegunTipoAlRecorrerColeccionPolimorfica() {
        List<Bodega> bodegas = List.of(
                new BodegaPersonal(1, "P-1", "Personal", new BigDecimal("10"),
                        new BigDecimal("10000"), EstadoBodega.DISPONIBLE, null, "Estándar"),
                new BodegaComercial(2, "C-1", "Comercial", new BigDecimal("20"),
                        new BigDecimal("10000"), EstadoBodega.DISPONIBLE, null, "Carga"));

        assertEquals(new BigDecimal("11000.00"), bodegas.get(0).calcularTarifaMensual());
        assertEquals(new BigDecimal("12500.00"), bodegas.get(1).calcularTarifaMensual());
    }

    @Test
    void aplicaDescuentoConMetodoSobrecargado() {
        Bodega bodega = new BodegaPersonal(1, "P-1", "Personal", new BigDecimal("10"),
                new BigDecimal("10000"), EstadoBodega.DISPONIBLE, null, "Estándar");

        assertEquals(new BigDecimal("9900.00"), bodega.calcularTarifaMensual(new BigDecimal("10")));
    }
}
