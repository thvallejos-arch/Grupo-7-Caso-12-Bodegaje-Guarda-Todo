package cl.guardatodo.dao;

import cl.guardatodo.db.DatabaseConnection;
import cl.guardatodo.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlClienteDao implements ClienteDao {
    @Override
    public List<Cliente> findAll() throws SQLException {
        String sql = "SELECT id, nombre, rut, telefono, correo FROM clientes ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                clientes.add(new Cliente(
                        results.getInt("id"),
                        results.getString("nombre"),
                        results.getString("rut"),
                        results.getString("telefono"),
                        results.getString("correo")));
            }
        }
        return clientes;
    }
}
