package cl.guardatodo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BodegaPolimorfismoTest {
    @Test
    void avanzaElEstadoEnOrdenYLiberadoEsFinal() {
        EstadoArriendo estado = EstadoArriendo.RESERVADO;
        estado = estado.siguiente();
        assertEquals(EstadoArriendo.OCUPADO, estado);
        estado = estado.siguiente();
        assertEquals(EstadoArriendo.POR_DESOCUPAR, estado);
        estado = estado.siguiente();
        assertEquals(EstadoArriendo.LIBERADO, estado);
        assertFalse(estado.puedeAvanzar());
        assertThrows(IllegalStateException.class, estado::siguiente);
    }

    @Test
    void calculaTarifaSegunTipoAlRecorrerColeccionPolimorfica() {
        List<Bodega> bodegas = List.of(
                new BodegaPersonal(1, "P-1", "Personal", new BigDecimal("10"),
                        new BigDecimal("10000"), EstadoArriendo.RESERVADO, null, "Estándar"),
                new BodegaComercial(2, "C-1", "Comercial", new BigDecimal("20"),
                        new BigDecimal("10000"), EstadoArriendo.RESERVADO, null, "Carga"));

        assertEquals(new BigDecimal("11000.00"), bodegas.get(0).calcularTarifaMensual());
        assertEquals(new BigDecimal("12500.00"), bodegas.get(1).calcularTarifaMensual());
    }

}
