package es.dwes.apartamentos.examen;

import static org.junit.jupiter.api.Assertions.fail;

import es.dwes.apartamentos.dao.DaoFactory;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Los datos del examen. YA ESTÁ HECHO: no se modifica.
 *
 * <p>Los tests del examen no traen los datos escritos: los leen de la base de datos {@code datos/examen}, que
 * rellenas tú antes de cada apartado con {@code ./mvnw -o test -Pdatos "-Dexamen.paso=a"} (o b, o c).
 * Cada test trabaja sobre una <b>copia en memoria</b> de esa base de datos (así puede escribir sin estropearla) y
 * calcula con ella el resultado correcto. Por eso un valor escrito a mano en tu código deja de valer en cuanto
 * cambian los datos: al cargar los del apartado siguiente y al corregir, que se hace con más datos.
 */
public final class DatosExamen {

    /** La base de datos del examen: un fichero de H2 en la carpeta {@code datos/} del proyecto (Git la ignora). */
    public static final String URL_FICHERO = CargadorExamen.URL_EXAMEN;
    private static final Path FICHERO = Path.of("datos", "examen.mv.db");
    private static final String COMO = "Cárgalos con: ./mvnw -o test -Pdatos \"-Dexamen.paso=a\" "
            + "(o b, o c; cada uno necesita el anterior).";

    /** Una fila de la tabla {@code apartamento}. */
    public record Apto(String nombre, String ciudad, int plazas, BigDecimal precioNoche, boolean petFriendly) { }

    /** Una fila de la tabla {@code reserva}, con el nombre de su apartamento. */
    public record Res(String apartamento, LocalDate entrada, LocalDate salida, int huespedes, boolean confirmada) {
        public long noches() {
            return ChronoUnit.DAYS.between(entrada, salida);
        }

        boolean solapa(LocalDate otraEntrada, LocalDate otraSalida) {
            return entrada.isBefore(otraSalida) && otraEntrada.isBefore(salida);
        }
    }

    /** Unas fechas de estancia. */
    public record Ventana(LocalDate entrada, LocalDate salida) {
        public long noches() {
            return ChronoUnit.DAYS.between(entrada, salida);
        }

        @Override
        public String toString() {
            return "del " + entrada + " al " + salida;
        }
    }

    private final String url;
    private final List<Apto> apartamentos = new ArrayList<>();
    private final List<Res> reservas = new ArrayList<>();

    private DatosExamen(String url) {
        this.url = url;
    }

    // --- Lo que usan los tests ---------------------------------------------------------------------------------

    /**
     * Una copia en memoria, nueva para cada test, de la base de datos del examen.
     *
     * @param paso el apartado que se está probando ("a", "b" o "c"): sus datos tienen que estar cargados
     */
    public static DatosExamen copia(String paso) {
        if (!Files.exists(FICHERO)) {
            fail("Todavía no hay datos del examen. " + COMO);
        }
        DatosExamen datos = new DatosExamen("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        try {
            List<String> guion = new ArrayList<>();
            try (Connection origen = DriverManager.getConnection(URL_FICHERO, "sa", "");
                    Statement st = origen.createStatement()) {
                if (!cargados(origen).contains(paso)) {
                    fail("Faltan los datos del apartado " + paso.toUpperCase() + ". " + COMO);
                }
                try (ResultSet rs = st.executeQuery("script")) {
                    while (rs.next()) {
                        guion.add(rs.getString(1));
                    }
                }
            }
            try (Connection destino = DriverManager.getConnection(datos.url, "sa", "");
                    Statement st = destino.createStatement()) {
                for (String sentencia : guion) {
                    st.execute(sentencia);
                }
                datos.leer(destino);
            }
        } catch (SQLException e) {
            fail("No se pudo copiar la base de datos del examen (¿la tienes abierta en otro programa?): " + e.getMessage());
        }
        return datos;
    }

    /** La URL de la copia: con ella trabajan los DAO "jdbc" y "jpa" del test. */
    public String url() {
        return url;
    }

    /**
     * Los DAO del modo pedido con los datos del examen. "jdbc" y "jpa" trabajan sobre la copia; "memoria" recibe
     * las mismas filas una a una (sus id pueden no coincidir con los de la base de datos: búscalos por nombre).
     */
    public DaoFactory fabrica(String modo) {
        if (!modo.equals("memoria")) {
            return DaoFactory.crear(modo, url);
        }
        DaoFactory fabrica = DaoFactory.crear("memoria", null);
        Map<String, Apartamento> porNombre = new LinkedHashMap<>();
        for (Apto a : apartamentos) {
            porNombre.put(a.nombre(), fabrica.apartamentoDao().guardar(
                    new Apartamento(a.nombre(), a.ciudad(), a.plazas(), a.precioNoche(), a.petFriendly())));
        }
        for (Res r : reservas) {
            Reserva reserva = fabrica.reservaDao().guardar(
                    new Reserva(porNombre.get(r.apartamento()), r.entrada(), r.salida(), r.huespedes()));
            if (!r.confirmada()) {
                reserva.setEstado(EstadoReserva.CANCELADA);
                fabrica.reservaDao().actualizar(reserva);
            }
        }
        return fabrica;
    }

    public List<Apto> apartamentos() {
        return List.copyOf(apartamentos);
    }

    public List<Res> reservas() {
        return List.copyOf(reservas);
    }

    public Apto apartamento(String nombre) {
        return apartamentos.stream().filter(a -> a.nombre().equals(nombre)).findFirst().orElseThrow();
    }

    /** El número de plazas del apartamento más grande: con un huésped más ya no cabe en ninguno. */
    public int maxPlazas() {
        return apartamentos.stream().mapToInt(Apto::plazas).max().orElse(0);
    }

    /** Lo correcto: nombres de los apartamentos con alguna reserva confirmada que se pisa con esas fechas, por nombre. */
    public List<String> ocupados(Ventana v) {
        return reservas.stream()
                .filter(r -> r.confirmada() && r.solapa(v.entrada(), v.salida()))
                .map(Res::apartamento).distinct().sorted().toList();
    }

    /** Lo correcto: noches que suman las reservas confirmadas de ese apartamento. */
    public long nochesConfirmadas(String nombre) {
        return reservas.stream().filter(r -> r.confirmada() && r.apartamento().equals(nombre)).mapToLong(Res::noches).sum();
    }

    /** Lo correcto: los libres en esas fechas donde caben esos huéspedes, por precio y, a igual precio, por nombre. */
    public List<Apto> libres(Ventana v, int huespedes) {
        List<String> ocupados = ocupados(v);
        return apartamentos.stream()
                .filter(a -> a.plazas() >= huespedes && !ocupados.contains(a.nombre()))
                .sorted(Comparator.comparing(Apto::precioNoche).thenComparing(Apto::nombre))
                .toList();
    }

    /**
     * Las fechas con las que se prueba: estancias de 1, 3 y 7 noches que empiezan cada día, desde un poco antes
     * de la primera reserva que hay en la base de datos hasta un poco después de la última.
     */
    public List<Ventana> ventanas() {
        LocalDate primera = reservas.stream().map(Res::entrada).min(Comparator.naturalOrder()).orElseThrow();
        LocalDate ultima = reservas.stream().map(Res::salida).max(Comparator.naturalOrder()).orElseThrow();
        List<Ventana> ventanas = new ArrayList<>();
        for (LocalDate dia = primera.minusDays(2); !dia.isAfter(ultima.plusDays(1)); dia = dia.plusDays(1)) {
            for (int noches : new int[] {1, 3, 7}) {
                ventanas.add(new Ventana(dia, dia.plusDays(noches)));
            }
        }
        return ventanas;
    }

    /** Un día posterior a todas las reservas: los tests que crean sus propias reservas las ponen a partir de aquí. */
    public LocalDate diaLibre() {
        return reservas.stream().map(Res::salida).max(Comparator.naturalOrder()).orElseThrow().plusDays(30);
    }

    /** Como sale un texto en una página que lo escribe con {@code <c:out>}. */
    public static String comoHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&#034;").replace("'", "&#039;");
    }

    private static List<String> cargados(Connection con) throws SQLException {
        List<String> pasos = new ArrayList<>();
        try (Statement st = con.createStatement()) {
            st.execute("create table if not exists paso_cargado (paso varchar(20) primary key)");
            try (ResultSet rs = st.executeQuery("select paso from paso_cargado")) {
                while (rs.next()) {
                    pasos.add(rs.getString(1));
                }
            }
        }
        return pasos;
    }

    private void leer(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery(
                    "select nombre, ciudad, plazas, precio_noche, pet_friendly from apartamento order by id")) {
                while (rs.next()) {
                    apartamentos.add(new Apto(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4),
                            rs.getBoolean(5)));
                }
            }
            try (ResultSet rs = st.executeQuery("select a.nombre, r.entrada, r.salida, r.huespedes, r.estado "
                    + "from reserva r join apartamento a on a.id = r.apartamento_id order by r.id")) {
                while (rs.next()) {
                    reservas.add(new Res(rs.getString(1), rs.getDate(2).toLocalDate(), rs.getDate(3).toLocalDate(),
                            rs.getInt(4), rs.getString(5).equals("CONFIRMADA")));
                }
            }
        }
    }
}
