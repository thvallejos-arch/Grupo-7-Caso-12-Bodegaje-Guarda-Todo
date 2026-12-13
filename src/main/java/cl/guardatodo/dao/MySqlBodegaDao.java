package cl.guardatodo.dao;

import cl.guardatodo.db.DatabaseConnection;
import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.BodegaComercial;
import cl.guardatodo.model.BodegaPersonal;
import cl.guardatodo.model.Cliente;
import cl.guardatodo.model.EstadoArriendo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlBodegaDao implements BodegaDao {
    private static final String SELECT_COLUMNS = """
            SELECT b.id, b.codigo, b.descripcion, b.superficie_m2, b.tarifa_base,
                   b.estado, b.tipo, b.detalle_tipo, c.id AS cliente_id,
                   c.nombre AS cliente_nombre, c.rut AS cliente_rut,
                   c.telefono AS cliente_telefono, c.correo AS cliente_correo
            FROM bodegas b
            LEFT JOIN clientes c ON c.id = b.cliente_id
            """;

    @Override
    public List<Bodega> findAll() throws SQLException {
        String sql = SELECT_COLUMNS + " ORDER BY b.codigo";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return mapRows(results);
        }
    }

    @Override
    public List<Bodega> search(String query) throws SQLException {
        String sql = SELECT_COLUMNS + """
                 WHERE LOWER(b.codigo) LIKE ? OR LOWER(b.descripcion) LIKE ?
                    OR LOWER(b.tipo) LIKE ? OR LOWER(COALESCE(c.nombre, '')) LIKE ?
                 ORDER BY b.codigo
                """;
        String pattern = "%" + query.trim().toLowerCase() + "%";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int index = 1; index <= 4; index++) {
                statement.setString(index, pattern);
            }
            try (ResultSet results = statement.executeQuery()) {
                return mapRows(results);
            }
        }
    }

    @Override
    public Optional<Bodega> findById(int id) throws SQLException {
        String sql = SELECT_COLUMNS + " WHERE b.id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(mapRow(results)) : Optional.empty();
            }
        }
    }

    @Override
    public void insert(Bodega bodega) throws SQLException {
        if (bodega.getEstado() != EstadoArriendo.RESERVADO) {
            throw new SQLException("Un arriendo nuevo debe comenzar como reservado.");
        }
        String sql = """
                INSERT INTO bodegas
                    (codigo, descripcion, superficie_m2, tarifa_base, estado, tipo, detalle_tipo, cliente_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setBodegaParameters(statement, bodega);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No se pudo insertar la bodega.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("La base de datos no devolvió el identificador de la bodega.");
                }
                bodega.setId(keys.getInt(1));
            }
        }
    }

    @Override
    public boolean update(Bodega bodega) throws SQLException {
        String sql = """
                UPDATE bodegas
                SET codigo = ?, descripcion = ?, superficie_m2 = ?, tarifa_base = ?,
                    tipo = ?, detalle_tipo = ?, cliente_id = ?
                WHERE id = ? AND estado <> 'LIBERADO'
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bodega.getCodigo());
            statement.setString(2, bodega.getDescripcion());
            statement.setBigDecimal(3, bodega.getSuperficieM2());
            statement.setBigDecimal(4, bodega.getTarifaBase());
            statement.setString(5, bodega.getTipo());
            statement.setString(6, bodega.getDetalleTipo());
            if (bodega.getCliente() == null) {
                statement.setNull(7, Types.INTEGER);
            } else {
                statement.setInt(7, bodega.getCliente().getId());
            }
            statement.setInt(8, bodega.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM bodegas WHERE id = ? AND estado <> 'LIBERADO'";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean advanceStatus(int id, EstadoArriendo estadoActual, EstadoArriendo estadoSiguiente)
            throws SQLException {
        String sql = """
                UPDATE bodegas SET estado = ?
                WHERE id = ? AND estado = ?
                  AND ((estado = 'RESERVADO' AND ? = 'OCUPADO')
                    OR (estado = 'OCUPADO' AND ? = 'POR_DESOCUPAR')
                    OR (estado = 'POR_DESOCUPAR' AND ? = 'LIBERADO'))
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, estadoSiguiente.name());
            statement.setInt(2, id);
            statement.setString(3, estadoActual.name());
            statement.setString(4, estadoSiguiente.name());
            statement.setString(5, estadoSiguiente.name());
            statement.setString(6, estadoSiguiente.name());
            return statement.executeUpdate() == 1;
        }
    }

    private void setBodegaParameters(PreparedStatement statement, Bodega bodega) throws SQLException {
        statement.setString(1, bodega.getCodigo());
        statement.setString(2, bodega.getDescripcion());
        statement.setBigDecimal(3, bodega.getSuperficieM2());
        statement.setBigDecimal(4, bodega.getTarifaBase());
        statement.setString(5, bodega.getEstado().name());
        statement.setString(6, bodega.getTipo());
        statement.setString(7, bodega.getDetalleTipo());
        if (bodega.getCliente() == null) {
            statement.setNull(8, Types.INTEGER);
        } else {
            statement.setInt(8, bodega.getCliente().getId());
        }
    }

    private List<Bodega> mapRows(ResultSet results) throws SQLException {
        List<Bodega> bodegas = new ArrayList<>();
        while (results.next()) {
            bodegas.add(mapRow(results));
        }
        return bodegas;
    }

    private Bodega mapRow(ResultSet row) throws SQLException {
        Cliente cliente = null;
        int clienteId = row.getInt("cliente_id");
        if (!row.wasNull()) {
            cliente = new Cliente(
                    clienteId,
                    row.getString("cliente_nombre"),
                    row.getString("cliente_rut"),
                    row.getString("cliente_telefono"),
                    row.getString("cliente_correo"));
        }

        int id = row.getInt("id");
        String codigo = row.getString("codigo");
        String descripcion = row.getString("descripcion");
        var superficie = row.getBigDecimal("superficie_m2");
        var tarifa = row.getBigDecimal("tarifa_base");
        EstadoArriendo estado = EstadoArriendo.valueOf(row.getString("estado"));
        String detalle = row.getString("detalle_tipo");
        return switch (row.getString("tipo")) {
            case "PERSONAL" -> new BodegaPersonal(id, codigo, descripcion, superficie, tarifa, estado, cliente, detalle);
            case "COMERCIAL" -> new BodegaComercial(id, codigo, descripcion, superficie, tarifa, estado, cliente, detalle);
            default -> throw new SQLException("Tipo de bodega desconocido en la base de datos.");
        };
    }
}
