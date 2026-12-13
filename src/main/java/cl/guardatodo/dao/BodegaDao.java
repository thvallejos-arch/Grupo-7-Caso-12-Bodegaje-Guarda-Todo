package cl.guardatodo.dao;

import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.EstadoArriendo;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BodegaDao {
    List<Bodega> findAll() throws SQLException;
    List<Bodega> search(String query) throws SQLException;
    Optional<Bodega> findById(int id) throws SQLException;
    void insert(Bodega bodega) throws SQLException;
    boolean update(Bodega bodega) throws SQLException;
    boolean delete(int id) throws SQLException;
    boolean advanceStatus(int id, EstadoArriendo estadoActual, EstadoArriendo estadoSiguiente) throws SQLException;
}
