package cl.guardatodo.dao;

import cl.guardatodo.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    List<Cliente> findAll() throws SQLException;
}
