package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ApartamentoDao;
import es.dwes.apartamentos.dao.ApartamentoDaoMemoria;
import es.dwes.apartamentos.dao.ReservaDao;
import es.dwes.apartamentos.dao.ReservaDaoMemoria;
import es.dwes.apartamentos.dao.ServicioDao;
import es.dwes.apartamentos.dao.ServicioDaoMemoria;
import es.dwes.apartamentos.dao.TrabajadorDao;
import es.dwes.apartamentos.dao.TrabajadorDaoMemoria;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.Trabajador;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;

/**
 * Las reglas, sin base de datos: los servicios con DAO en memoria (UT3). Deja preparados
 * dos apartamentos (id 1: 4 plazas a 90 €; id 2: 6 plazas a 120 €) y dos trabajadores (id 1: 12 €/h; id 2: 15 €/h).
 */
abstract class BaseServicioTest {

    ApartamentoDao apartamentos;
    ReservaDao reservas;
    TrabajadorDao trabajadores;
    ServicioDao servicios;

    @BeforeEach
    void preparar() {
        apartamentos = new ApartamentoDaoMemoria();
        reservas = new ReservaDaoMemoria();
        trabajadores = new TrabajadorDaoMemoria();
        servicios = new ServicioDaoMemoria();
        apartamentos.guardar(new Apartamento("Casa del Río", "Cangas de Onís", 4, new BigDecimal("90.00"), true));
        apartamentos.guardar(new Apartamento("Cabaña del Pico", "Llanes", 6, new BigDecimal("120.00"), false));
        trabajadores.guardar(new Trabajador("Marta", "Alonso Pérez", "11111111H", "Calle 1", "ES01", new BigDecimal("12.00")));
        trabajadores.guardar(new Trabajador("Luis", "Blanco Gil", "22222222J", "Calle 2", "ES02", new BigDecimal("15.00")));
    }

    static LocalDate dic(int dia) {
        return LocalDate.of(2026, 12, dia);
    }

    static String mensaje(Runnable accion) {
        return org.junit.jupiter.api.Assertions.assertThrows(ReglaDeNegocioException.class, accion::run).getMessage();
    }
}
