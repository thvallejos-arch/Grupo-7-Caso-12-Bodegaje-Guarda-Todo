package guardatodo.dao;

import guardatodo.modelo.Cliente;
import java.sql.*;
import java.util.*;

public class ClienteDAO {
    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection c = ConexionBD.abrir();
             ResultSet r = c.createStatement().executeQuery("SELECT * FROM cliente ORDER BY nombre")) {
            while (r.next())
                lista.add(new Cliente(r.getString("rut"), r.getString("nombre"), r.getString("telefono")));
        }
        return lista;
    }
    public void insertar(Cliente cl) throws SQLException {
        try (Connection c = ConexionBD.abrir();
             PreparedStatement p = c.prepareStatement("INSERT INTO cliente VALUES (?,?,?)")) {
            p.setString(1, cl.getRut());
            p.setString(2, cl.getNombre());
            p.setString(3, cl.getTelefono());
            p.executeUpdate();
        }
    }
}
