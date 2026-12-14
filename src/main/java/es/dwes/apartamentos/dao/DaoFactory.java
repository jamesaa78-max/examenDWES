package es.dwes.apartamentos.dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

/**
 * Fábrica de DAO (UT3): decide QUÉ implementación se usa. El resto del programa pide los DAO y no sabe
 * cuáles recibe.
 *
 * <p>Modos: {@code "jpa"} (Hibernate), {@code "jdbc"} (SQL a mano) y {@code "memoria"} (sin base de datos).
 */
public final class DaoFactory implements AutoCloseable {

    private final ApartamentoDao apartamentoDao;
    private final ReservaDao reservaDao;
    private final TrabajadorDao trabajadorDao;
    private final ServicioDao servicioDao;
    private final EntityManagerFactory emf;

    private DaoFactory(ApartamentoDao apartamentoDao, ReservaDao reservaDao, TrabajadorDao trabajadorDao,
                       ServicioDao servicioDao, EntityManagerFactory emf) {
        this.apartamentoDao = apartamentoDao;
        this.reservaDao = reservaDao;
        this.trabajadorDao = trabajadorDao;
        this.servicioDao = servicioDao;
        this.emf = emf;
    }

    /**
     * @param modo {@code "jpa"}, {@code "jdbc"} o {@code "memoria"}
     * @param url  URL JDBC de la base de datos; en modo {@code "memoria"} no se usa
     * @throws IllegalArgumentException si el modo es nulo o desconocido
     */
    public static DaoFactory crear(String modo, String url) {
        if (modo == null) {
            throw new IllegalArgumentException("Falta el modo de acceso a datos (jpa, jdbc o memoria)");
        }
        switch (modo) {
            case "memoria":
                return new DaoFactory(new ApartamentoDaoMemoria(), new ReservaDaoMemoria(),
                        new TrabajadorDaoMemoria(), new ServicioDaoMemoria(), null);
            case "jpa":
                EntityManagerFactory emf = Persistence.createEntityManagerFactory("apartamentos",
                        Map.of("jakarta.persistence.jdbc.url", url));
                return new DaoFactory(new ApartamentoDaoJpa(emf), new ReservaDaoJpa(emf),
                        new TrabajadorDaoJpa(emf), new ServicioDaoJpa(emf), emf);
            case "jdbc":
                crearTablas(url);
                ApartamentoDao apartamentos = new ApartamentoDaoJdbc(url);
                TrabajadorDao trabajadores = new TrabajadorDaoJdbc(url);
                return new DaoFactory(apartamentos, new ReservaDaoJdbc(url, apartamentos), trabajadores,
                        new ServicioDaoJdbc(url, trabajadores, apartamentos), null);
            default:
                throw new IllegalArgumentException("Modo de acceso a datos desconocido: " + modo);
        }
    }

    public ApartamentoDao apartamentoDao() { return apartamentoDao; }
    public ReservaDao reservaDao() { return reservaDao; }
    public TrabajadorDao trabajadorDao() { return trabajadorDao; }
    public ServicioDao servicioDao() { return servicioDao; }

    /** Cierra la conexión de Hibernate si la hay. */
    @Override
    public void close() {
        if (emf != null) {
            emf.close();
        }
    }

    /** Ejecuta schema.sql (con JDBC no hay Hibernate que cree las tablas). */
    private static void crearTablas(String url) {
        try (InputStream entrada = DaoFactory.class.getResourceAsStream("/schema.sql")) {
            String guion = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection con = DriverManager.getConnection(url, "sa", "");
                    Statement st = con.createStatement()) {
                for (String sentencia : guion.split(";")) {
                    if (!sentencia.isBlank()) {
                        st.execute(sentencia);
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new AccesoDatosException("No se pudieron crear las tablas", e);
        }
    }
}
