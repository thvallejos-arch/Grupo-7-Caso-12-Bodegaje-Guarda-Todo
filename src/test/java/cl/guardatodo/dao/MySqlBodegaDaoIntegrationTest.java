package cl.guardatodo.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.BodegaPersonal;
import cl.guardatodo.model.EstadoBodega;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class MySqlBodegaDaoIntegrationTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "GUARDA_TODO_INTEGRATION_TESTS", matches = "true")
    void crudPersisteYRecuperaSubtipoDesdeMySql() throws Exception {
        BodegaDao dao = new MySqlBodegaDao();
        String codigo = "IT-" + UUID.randomUUID().toString().substring(0, 8);
        BodegaPersonal bodega = new BodegaPersonal(0, codigo, "Prueba de integración",
                new BigDecimal("8.50"), new BigDecimal("45000.00"),
                EstadoBodega.DISPONIBLE, null, "Reforzado");
        try {
            dao.insert(bodega);
            assertTrue(bodega.getId() > 0);

            Bodega recuperada = dao.findById(bodega.getId()).orElseThrow();
            assertInstanceOf(BodegaPersonal.class, recuperada);
            assertEquals("Reforzado", recuperada.getDetalleTipo());

            bodega.setDescripcion("Descripción editada");
            bodega.setEstado(EstadoBodega.OCUPADA);
            assertTrue(dao.update(bodega));
            assertEquals("Descripción editada", dao.findById(bodega.getId()).orElseThrow().getDescripcion());
            assertEquals(1, dao.search(codigo).size());
        } finally {
            if (bodega.getId() > 0) {
                dao.delete(bodega.getId());
            }
        }
    }
}
