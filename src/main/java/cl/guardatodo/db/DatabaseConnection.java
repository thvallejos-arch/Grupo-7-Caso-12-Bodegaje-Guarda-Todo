package cl.guardatodo.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/guarda_todo?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String URL = System.getenv().getOrDefault("GUARDA_TODO_DB_URL", DEFAULT_URL);
    private static final String USER = System.getenv().getOrDefault("GUARDA_TODO_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("GUARDA_TODO_DB_PASSWORD", "");

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(Connection connection) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
