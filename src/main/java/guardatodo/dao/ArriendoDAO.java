package guardatodo.dao;

import guardatodo.modelo.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDAO {
    public List<Arriendo> listar() throws SQLException {
        List<Arriendo> lista = new ArrayList<>();
        String sql = "SELECT * FROM arriendo a JOIN cliente c ON c.rut = a.rut_cliente ORDER BY codigo";
        try (Connection c = ConexionBD.abrir(); ResultSet r = c.createStatement().executeQuery(sql)) {
            while (r.next()) {
                Cliente cliente = new Cliente(r.getString("rut"), r.getString("nombre"), r.getString("telefono"));
                String codigo = r.getString("codigo");
                LocalDate fecha = r.getDate("fecha_inicio").toLocalDate();
                int meses = r.getInt("meses");

                Arriendo a;
                if (r.getString("tipo").equals("Bodega")) {
                    a = new ArriendoBodega(codigo, cliente, fecha, meses,
                            r.getInt("metros"), r.getBoolean("climatizada"));
                } else {
                    a = new ArriendoContenedor(codigo, cliente, fecha, meses,
                            r.getInt("tamano_pies"), r.getBoolean("seguro"));
                }
                a.restaurarEstado(EstadoArriendo.valueOf(r.getString("estado")));
                lista.add(a);
            }
        }
        return lista;
    }

    public boolean existe(String codigo) throws SQLException {
        try (Connection c = ConexionBD.abrir();
             PreparedStatement p = c.prepareStatement("SELECT 1 FROM arriendo WHERE codigo=?")) {
            p.setString(1, codigo);
            return p.executeQuery().next();
        }
    }

    public void insertar(Arriendo a) throws SQLException {
        guardar("INSERT INTO arriendo (tipo,rut_cliente,fecha_inicio,meses,metros,climatizada,tamano_pies,seguro,codigo) "
              + "VALUES (?,?,?,?,?,?,?,?,?)", a);
    }
    public void actualizar(Arriendo a) throws SQLException {
        guardar("UPDATE arriendo SET tipo=?,rut_cliente=?,fecha_inicio=?,meses=?,metros=?,climatizada=?,"
              + "tamano_pies=?,seguro=? WHERE codigo=? AND estado<>'LIBERADO'", a);
    }
    private void guardar(String sql, Arriendo a) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, a.getTipo());
            p.setString(2, a.getCliente().getRut());
            p.setDate(3, Date.valueOf(a.getFechaInicio()));
            p.setInt(4, a.getMeses());

            if (a instanceof ArriendoBodega) {
                ArriendoBodega bodega = (ArriendoBodega) a;
                p.setInt(5, bodega.getMetros());
                p.setBoolean(6, bodega.isClimatizada());
                p.setNull(7, Types.INTEGER);
                p.setNull(8, Types.BOOLEAN);
            } else {
                ArriendoContenedor contenedor = (ArriendoContenedor) a;
                p.setNull(5, Types.INTEGER);
                p.setNull(6, Types.BOOLEAN);
                p.setInt(7, contenedor.getPies());
                p.setBoolean(8, contenedor.isSeguro());
            }
            p.setString(9, a.getCodigo());
            p.executeUpdate();
        }
    }

    public void cambiarEstado(String codigo, EstadoArriendo nuevo) throws SQLException {
        try (Connection c = ConexionBD.abrir();
             PreparedStatement p = c.prepareStatement("UPDATE arriendo SET estado=? WHERE codigo=?")) {
            p.setString(1, nuevo.name());
            p.setString(2, codigo);
            p.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        try (Connection c = ConexionBD.abrir();
             PreparedStatement p = c.prepareStatement("DELETE FROM arriendo WHERE codigo=? AND estado<>'LIBERADO'")) {
            p.setString(1, codigo);
            p.executeUpdate();
        }
    }
}
