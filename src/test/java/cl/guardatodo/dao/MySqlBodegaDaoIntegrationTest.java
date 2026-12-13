package cl.guardatodo.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import cl.guardatodo.db.DatabaseConnection;
import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.BodegaPersonal;
import cl.guardatodo.model.EstadoArriendo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
                EstadoArriendo.RESERVADO, null, "Reforzado");
        try {
            dao.insert(bodega);
            assertTrue(bodega.getId() > 0);

            Bodega recuperada = dao.findById(bodega.getId()).orElseThrow();
            assertInstanceOf(BodegaPersonal.class, recuperada);
            assertEquals("Reforzado", recuperada.getDetalleTipo());
            assertFalse(dao.advanceStatus(bodega.getId(),
                    EstadoArriendo.RESERVADO, EstadoArriendo.POR_DESOCUPAR));
            assertTrue(dao.advanceStatus(bodega.getId(),
                    EstadoArriendo.RESERVADO, EstadoArriendo.OCUPADO));

            bodega.setDescripcion("Descripción editada");
            bodega.setEstado(EstadoArriendo.RESERVADO);
            assertTrue(dao.update(bodega));
            Bodega editada = dao.findById(bodega.getId()).orElseThrow();
            assertEquals("Descripción editada", editada.getDescripcion());
            assertEquals(EstadoArriendo.OCUPADO, editada.getEstado());
            assertEquals(1, dao.search(codigo).size());

            assertTrue(dao.advanceStatus(bodega.getId(),
                    EstadoArriendo.OCUPADO, EstadoArriendo.POR_DESOCUPAR));
            assertTrue(dao.advanceStatus(bodega.getId(),
                    EstadoArriendo.POR_DESOCUPAR, EstadoArriendo.LIBERADO));
            bodega.setEstado(EstadoArriendo.RESERVADO);
            assertFalse(dao.update(bodega));
            assertFalse(dao.delete(bodega.getId()));
        } finally {
            if (bodega.getId() > 0) {
                try (Connection connection = DatabaseConnection.getConnection();
                     PreparedStatement statement = connection.prepareStatement(
                             "DELETE FROM bodegas WHERE id = ?")) {
                    statement.setInt(1, bodega.getId());
                    statement.executeUpdate();
                }
            }
        }
    }
}
