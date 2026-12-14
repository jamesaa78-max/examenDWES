package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Trabajador;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Trabajadores con JDBC (UT2). */
public class TrabajadorDaoJdbc implements TrabajadorDao {

    private static final String COLUMNAS = "id, nombre, apellidos, dni, direccion, iban_cuenta, precio_hora";

    private final String url;

    public TrabajadorDaoJdbc(String url) {
        this.url = url;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    @Override
    public Trabajador guardar(Trabajador t) {
        String sql = "insert into trabajador (nombre, apellidos, dni, direccion, iban_cuenta, precio_hora) "
                + "values (?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getApellidos());
            ps.setString(3, t.getDni());
            ps.setString(4, t.getDireccion());
            ps.setString(5, t.getIbanCuenta());
            ps.setBigDecimal(6, t.getPrecioHora());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                t.setId(claves.getLong(1));
            }
            return t;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el trabajador", e);
        }
    }

    @Override
    public Optional<Trabajador> buscar(long id) {
        return consultar("select " + COLUMNAS + " from trabajador where id = ?", ps -> ps.setLong(1, id))
                .stream().findFirst();
    }

    @Override
    public Optional<Trabajador> buscarPorDni(String dni) {
        return consultar("select " + COLUMNAS + " from trabajador where dni = ?", ps -> ps.setString(1, dni))
                .stream().findFirst();
    }

    @Override
    public List<Trabajador> todos() {
        return consultar("select " + COLUMNAS + " from trabajador order by apellidos, nombre", ps -> { });
    }

    @FunctionalInterface
    private interface Parametros {
        void poner(PreparedStatement ps) throws SQLException;
    }

    private List<Trabajador> consultar(String sql, Parametros parametros) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.poner(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Trabajador> lista = new ArrayList<>();
                while (rs.next()) {
                    Trabajador t = new Trabajador(rs.getString("nombre"), rs.getString("apellidos"),
                            rs.getString("dni"), rs.getString("direccion"), rs.getString("iban_cuenta"),
                            rs.getBigDecimal("precio_hora"));
                    t.setId(rs.getLong("id"));
                    lista.add(t);
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer los trabajadores", e);
        }
    }

    @Override
    public Trabajador actualizar(Trabajador t) {
        String sql = "update trabajador set nombre = ?, apellidos = ?, dni = ?, direccion = ?, iban_cuenta = ?, "
                + "precio_hora = ? where id = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getApellidos());
            ps.setString(3, t.getDni());
            ps.setString(4, t.getDireccion());
            ps.setString(5, t.getIbanCuenta());
            ps.setBigDecimal(6, t.getPrecioHora());
            ps.setLong(7, t.getId());
            ps.executeUpdate();
            return t;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el trabajador", e);
        }
    }

    @Override
    public boolean borrar(long id) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement("delete from trabajador where id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo borrar el trabajador", e);
        }
    }
}
