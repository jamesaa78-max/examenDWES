package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.Trabajador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base de los tests de contrato (UT3): las tres implementaciones de cada DAO tienen que comportarse igual.
 * Cada subclase solo dice qué modo prueba; los tests son los mismos. Deja preparados dos apartamentos
 * y dos trabajadores.
 */
abstract class ContratoBase {

    static final LocalDate DIA = LocalDate.of(2026, 12, 14);

    abstract String modo();

    DaoFactory fabrica;
    ApartamentoDao apartamentos;
    ReservaDao reservas;
    TrabajadorDao trabajadores;
    ServicioDao servicios;
    Apartamento casaRio;     // Cangas de Onís, 4 plazas, 90 €/noche
    Apartamento cabanaPico;  // Llanes, 6 plazas, 120 €/noche
    Trabajador marta;        // 12 €/hora
    Trabajador luis;         // 15 €/hora

    @BeforeEach
    void preparar() {
        fabrica = DaoFactory.crear(modo(), "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        apartamentos = fabrica.apartamentoDao();
        reservas = fabrica.reservaDao();
        trabajadores = fabrica.trabajadorDao();
        servicios = fabrica.servicioDao();
        casaRio = apartamentos.guardar(new Apartamento("Casa del Río", "Cangas de Onís", 4, new BigDecimal("90.00"), true));
        cabanaPico = apartamentos.guardar(new Apartamento("Cabaña del Pico", "Llanes", 6, new BigDecimal("120.00"), false));
        marta = trabajadores.guardar(new Trabajador("Marta", "Alonso Pérez", "11111111A", "Calle Uno 1, Gijón",
                "ES0000000000000000000001", new BigDecimal("12.00")));
        luis = trabajadores.guardar(new Trabajador("Luis", "Blanco Gil", "22222222B", "Calle Dos 2, Oviedo",
                "ES0000000000000000000002", new BigDecimal("15.00")));
    }

    @AfterEach
    void cerrar() {
        fabrica.close();
    }

    /** Un día de diciembre de 2026. */
    static LocalDate dic(int dia) {
        return LocalDate.of(2026, 12, dia);
    }
}
