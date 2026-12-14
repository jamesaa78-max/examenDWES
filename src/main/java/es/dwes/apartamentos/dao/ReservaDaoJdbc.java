package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Reservas con JDBC (UT2). Cada fila trae solo el {@code apartamento_id}: el apartamento se pide al
 * {@link ApartamentoDao} (una consulta más por fila; es sencillo, no el más rápido).
 */
public class ReservaDaoJdbc implements ReservaDao {

    private static final String COLUMNAS = "id, apartamento_id, entrada, salida, huespedes, estado";

    private final String url;
    private final ApartamentoDao apartamentos;

    public ReservaDaoJdbc(String url, ApartamentoDao apartamentos) {
        this.url = url;
        this.apartamentos = apartamentos;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    @Override
    public Reserva guardar(Reserva r) {
        String sql = "insert into reserva (apartamento_id, entrada, salida, huespedes, estado) values (?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getApartamento().getId());
            ps.setDate(2, Date.valueOf(r.getEntrada()));
            ps.setDate(3, Date.valueOf(r.getSalida()));
            ps.setInt(4, r.getHuespedes());
            ps.setString(5, r.getEstado().name());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                r.setId(claves.getLong(1));
            }
            return r;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la reserva", e);
        }
    }

    @Override
    public Optional<Reserva> buscar(long id) {
        return consultar("select " + COLUMNAS + " from reserva where id = ?", ps -> ps.setLong(1, id))
                .stream().findFirst();
    }

    @Override
    public List<Reserva> delApartamento(long apartamentoId) {
        return consultar("select " + COLUMNAS + " from reserva where apartamento_id = ? order by entrada, id",
                ps -> ps.setLong(1, apartamentoId));
    }

    @Override
    public List<Reserva> confirmadasQueSolapan(long apartamentoId, LocalDate entrada, LocalDate salida) {
        return consultar("select " + COLUMNAS + " from reserva where apartamento_id = ? and estado = ? "
                        + "and entrada < ? and ? < salida order by entrada",
                ps -> {
                    ps.setLong(1, apartamentoId);
                    ps.setString(2, EstadoReserva.CONFIRMADA.name());
                    ps.setDate(3, Date.valueOf(salida));
                    ps.setDate(4, Date.valueOf(entrada));
                });
    }

    @Override
    public boolean cancelar(long id) {
        String sql = "update reserva set estado = ? where id = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, EstadoReserva.CANCELADA.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo cancelar la reserva", e);
        }
    }

    /**
     * Transacción (UT2): se apaga el autocommit, se actualiza y se hace commit; si algo falla, rollback
     * y no queda ninguna reserva cancelada a medias.
     */
    @Override
    public int cancelarTodasDelApartamento(long apartamentoId) {
        String sql = "update reserva set estado = ? where apartamento_id = ? and estado = ?";
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, EstadoReserva.CANCELADA.name());
                ps.setLong(2, apartamentoId);
                ps.setString(3, EstadoReserva.CONFIRMADA.name());
                int canceladas = ps.executeUpdate();
                con.commit();
                return canceladas;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cancelar las reservas del apartamento", e);
        }
    }

    @FunctionalInterface
    private interface Parametros {
        void poner(PreparedStatement ps) throws SQLException;
    }

    private List<Reserva> consultar(String sql, Parametros parametros) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.poner(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Reserva> reservas = new ArrayList<>();
                while (rs.next()) {
                    reservas.add(mapear(rs));
                }
                return reservas;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer las reservas", e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        long apartamentoId = rs.getLong("apartamento_id");
        Reserva reserva = new Reserva(
                apartamentos.buscar(apartamentoId).orElseThrow(() -> new AccesoDatosException(
                        "La reserva apunta a un apartamento que no existe: " + apartamentoId, null)),
                rs.getDate("entrada").toLocalDate(),
                rs.getDate("salida").toLocalDate(),
                rs.getInt("huespedes"));
        reserva.setId(rs.getLong("id"));
        reserva.setEstado(EstadoReserva.valueOf(rs.getString("estado")));
        return reserva;
    }

    @Override
    public List<Reserva> todas() {
        return consultar("select " + COLUMNAS + " from reserva order by entrada, id", ps -> { });
    }

    @Override
    public Reserva actualizar(Reserva r) {
        String sql = "update reserva set apartamento_id = ?, entrada = ?, salida = ?, huespedes = ?, estado = ? where id = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, r.getApartamento().getId());
            ps.setDate(2, Date.valueOf(r.getEntrada()));
            ps.setDate(3, Date.valueOf(r.getSalida()));
            ps.setInt(4, r.getHuespedes());
            ps.setString(5, r.getEstado().name());
            ps.setLong(6, r.getId());
            ps.executeUpdate();
            return r;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar la reserva", e);
        }
    }

    @Override
    public boolean borrar(long id) {
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement("delete from reserva where id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo borrar la reserva", e);
        }
    }

    @Override
    public List<Apartamento> apartamentosOcupados(LocalDate entrada, LocalDate salida) {
        List<Reserva> solapadas = consultar("select " + COLUMNAS + " from reserva where estado = ? "
                        + "and entrada < ? and ? < salida order by entrada",
                ps -> {
                    ps.setString(1, EstadoReserva.CONFIRMADA.name());
                    ps.setDate(2, Date.valueOf(salida));
                    ps.setDate(3, Date.valueOf(entrada));
                });
        List<Apartamento> ocupados = new ArrayList<>();
        for (Reserva reserva : solapadas) {
            Apartamento apartamento = reserva.getApartamento();
            boolean yaEsta = ocupados.stream()
                    .anyMatch(otro -> otro.getId().equals(apartamento.getId()));
            if (!yaEsta) {
                ocupados.add(apartamento);
            }
        }
        ocupados.sort(Comparator.comparing(Apartamento::getNombre));
        return ocupados;
    }

    @Override
    public long nochesConfirmadas(long apartamentoId) {
        return consultar("select " + COLUMNAS + " from reserva where apartamento_id = ? and estado = ? order by entrada",
                ps -> {
                    ps.setLong(1, apartamentoId);
                    ps.setString(2, EstadoReserva.CONFIRMADA.name());
                }).stream().mapToLong(Reserva::noches).sum();
    }
}
