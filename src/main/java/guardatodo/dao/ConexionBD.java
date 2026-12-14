package guardatodo.dao;

import java.sql.*;

public class ConexionBD {
    // Cambia el usuario y la clave por los de tu MySQL
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/guardatodo", "root", "");
    }
}
