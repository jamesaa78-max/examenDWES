package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Apartamentos con JDBC (UT2): SQL a mano, siempre con PreparedStatement. */
public class ApartamentoDaoJdbc implements ApartamentoDao {

    private static final String COLUMNAS = "id, nombre, ciudad, plazas, precio_noche, pet_friendly";

    private final String url;

    public ApartamentoDaoJdbc(String url) {
        this.url = url;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    @Override
    public Apartamento guardar(Apartamento a) {
        String sql = "insert into apartamento (nombre, ciudad, plazas, precio_noche, pet_friendly) values (?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getCiudad());
            ps.setInt(3, a.getPlazas());
            ps.setBigDecimal(4, a.getPrecioNoche());
            ps.setBoolean(5, a.isPetFriendly());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                a.setId(claves.getLong(1));
            }
            return a;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el apartamento", e);
        }
    }

    @Override
    public Optional<Apartamento> buscar(long id) {
        return consultar("select " + COLUMNAS + " from apartamento where id = ?", ps -> ps.setLong(1, id))
                .stream().findFirst();
    }

    @Override
    public Optional<Apartamento> buscarPorNombre(String nombre) {
        return consultar("select " + COLUMNAS + " from apartamento where nombre = ?", ps -> ps.setString(1, nombre))
                .stream().findFirst();
    }

    @Override
    public List<Apartamento> todos() {
        return consultar("select " + COLUMNAS + " from apartamento order by nombre", ps -> { });
    }

    @Override
    public List<Apartamento> deLaCiudad(String ciudad) {
        return consultar("select " + COLUMNAS + " from apartamento where ciudad = ? order by nombre",
                ps -> ps.setString(1, ciudad));
    }

    /** Parámetros de un PreparedStatement: se rellenan dentro del try-with-resources. */
    @FunctionalInterface
    private interface Parametros {
        void poner(PreparedStatement ps) throws SQLException;
    }

    private List<Apartamento> consultar(String sql, Parametros parametros) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.poner(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Apartamento> lista = new ArrayList<>();
                while (rs.next()) {
                    Apartamento a = new Apartamento(rs.getString("nombre"), rs.getString("ciudad"),
                            rs.getInt("plazas"), rs.getBigDecimal("precio_noche"), rs.getBoolean("pet_friendly"));
                    a.setId(rs.getLong("id"));
                    lista.add(a);
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer los apartamentos", e);
        }
    }

    @Override
    public Apartamento actualizar(Apartamento a) {
        String sql = "update apartamento set nombre = ?, ciudad = ?, plazas = ?, precio_noche = ?, pet_friendly = ? "
                + "where id = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getCiudad());
            ps.setInt(3, a.getPlazas());
            ps.setBigDecimal(4, a.getPrecioNoche());
            ps.setBoolean(5, a.isPetFriendly());
            ps.setLong(6, a.getId());
            ps.executeUpdate();
            return a;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el apartamento", e);
        }
    }

    @Override
    public boolean borrar(long id) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement("delete from apartamento where id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo borrar el apartamento", e);
        }
    }
}
