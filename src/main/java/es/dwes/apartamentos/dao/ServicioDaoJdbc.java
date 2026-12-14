package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Servicio;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Servicios con JDBC (UT2). El trabajador y el apartamento se piden a sus DAO. */
public class ServicioDaoJdbc implements ServicioDao {

    private static final String COLUMNAS = "id, trabajador_id, apartamento_id, nombre_servicio, minutos";

    private final String url;
    private final TrabajadorDao trabajadores;
    private final ApartamentoDao apartamentos;

    public ServicioDaoJdbc(String url, TrabajadorDao trabajadores, ApartamentoDao apartamentos) {
        this.url = url;
        this.trabajadores = trabajadores;
        this.apartamentos = apartamentos;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    @Override
    public Servicio guardar(Servicio s) {
        String sql = "insert into servicio (trabajador_id, apartamento_id, nombre_servicio, minutos) values (?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getTrabajador().getId());
            ps.setLong(2, s.getApartamento().getId());
            ps.setString(3, s.getNombreServicio());
            ps.setInt(4, s.getMinutos());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                s.setId(claves.getLong(1));
            }
            return s;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el servicio", e);
        }
    }

    @Override
    public Optional<Servicio> buscar(long id) {
        return consultar("select " + COLUMNAS + " from servicio where id = ?", ps -> ps.setLong(1, id))
                .stream().findFirst();
    }

    @Override
    public Map<String, Long> minutosPorApartamento() {
        String sql = "select a.nombre, sum(s.minutos) as total from servicio s "
                + "join apartamento a on a.id = s.apartamento_id group by a.nombre order by a.nombre";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            Map<String, Long> total = new LinkedHashMap<>();
            while (rs.next()) {
                total.put(rs.getString("nombre"), rs.getLong("total"));
            }
            return total;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron sumar los minutos", e);
        }
    }

    @FunctionalInterface
    private interface Parametros {
        void poner(PreparedStatement ps) throws SQLException;
    }

    private List<Servicio> consultar(String sql, Parametros parametros) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.poner(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Servicio> lista = new ArrayList<>();
                while (rs.next()) {
                    long trabajadorId = rs.getLong("trabajador_id");
                    long apartamentoId = rs.getLong("apartamento_id");
                    Servicio s = new Servicio(
                            trabajadores.buscar(trabajadorId).orElseThrow(() -> new AccesoDatosException(
                                    "El servicio apunta a un trabajador que no existe: " + trabajadorId, null)),
                            apartamentos.buscar(apartamentoId).orElseThrow(() -> new AccesoDatosException(
                                    "El servicio apunta a un apartamento que no existe: " + apartamentoId, null)),
                            rs.getString("nombre_servicio"), rs.getInt("minutos"));
                    s.setId(rs.getLong("id"));
                    lista.add(s);
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer los servicios", e);
        }
    }

    @Override
    public List<Servicio> todos() {
        return consultar("select " + COLUMNAS + " from servicio order by id", ps -> { });
    }

    @Override
    public Servicio actualizar(Servicio s) {
        String sql = "update servicio set trabajador_id = ?, apartamento_id = ?, nombre_servicio = ?, minutos = ? where id = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, s.getTrabajador().getId());
            ps.setLong(2, s.getApartamento().getId());
            ps.setString(3, s.getNombreServicio());
            ps.setInt(4, s.getMinutos());
            ps.setLong(5, s.getId());
            ps.executeUpdate();
            return s;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el servicio", e);
        }
    }

    @Override
    public boolean borrar(long id) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement("delete from servicio where id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo borrar el servicio", e);
        }
    }

    @Override
    public long contarDelApartamento(long apartamentoId) {
        return contar("select count(*) from servicio where apartamento_id = ?", apartamentoId);
    }

    @Override
    public long contarDelTrabajador(long trabajadorId) {
        return contar("select count(*) from servicio where trabajador_id = ?", trabajadorId);
    }

    private long contar(String sql, long id) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron contar los servicios", e);
        }
    }
}
