package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import es.dwes.apartamentos.modelo.Servicio;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Los tres indicadores, con fechas fijas (hoy = 1 de diciembre de 2026; ventana: hasta el 31 de diciembre, sin incluir). */
class EstadisticasServiceTest extends BaseServicioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private EstadisticasDto calcular() {
        return new EstadisticasService(apartamentos, reservas, servicios).calcular(HOY);
    }

    private static void igual(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " pero fue " + real);
    }

    @Test
    void sinDatosTodoEsCeroSinDividirPorCero() {
        EstadisticasDto e = calcular();
        assertEquals(2, e.apartamentos());
        igual("0", e.ocupacionPorcentaje());
        igual("0", e.ingresos());
        igual("0", e.costeSobreIngresosPorcentaje());
        assertEquals(0, e.reservasConfirmadas());
    }

    @Test
    void laOcupacionCuentaSoloNochesConfirmadasDentroDeLaVentana() {
        var casa = apartamentos.buscar(1).orElseThrow();
        reservas.guardar(new Reserva(casa, dic(10), dic(20), 2));                       // 10 noches dentro
        reservas.guardar(new Reserva(casa, LocalDate.of(2026, 11, 28), dic(3), 2));     // 2 noches dentro (1 y 2 de dic)
        reservas.guardar(new Reserva(casa, dic(30), LocalDate.of(2027, 1, 5), 2));      // solo la noche del 30 (el 31 ya no)
        Reserva cancelada = new Reserva(casa, dic(5), dic(8), 2);
        cancelada.setEstado(EstadoReserva.CANCELADA);
        reservas.guardar(cancelada);                                                    // cancelada: no cuenta
        EstadisticasDto e = calcular();
        assertEquals(13, e.nochesOcupadas());
        igual("21.7", e.ocupacionPorcentaje());      // 13 / (2 apartamentos × 30 días) = 21,67 %
        assertEquals(3, e.reservasConfirmadas());
        assertEquals(1, e.reservasCanceladas());
    }

    @Test
    void losIngresosSumanTodasLasConfirmadasAunqueEstenFueraDeLaVentana() {
        reservas.guardar(new Reserva(apartamentos.buscar(1).orElseThrow(), dic(10), dic(12), 2));     // 2 × 90
        reservas.guardar(new Reserva(apartamentos.buscar(2).orElseThrow(), LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 3), 2)); // 2 × 120
        igual("420", calcular().ingresos());
    }

    @Test
    void elCosteSobreIngresosEsUnPorcentajeConUnDecimal() {
        reservas.guardar(new Reserva(apartamentos.buscar(1).orElseThrow(), dic(10), dic(12), 2));     // ingresos 180
        servicios.guardar(new Servicio(trabajadores.buscar(1).orElseThrow(), apartamentos.buscar(1).orElseThrow(), "Limpieza", 90));  // 18,00 €
        servicios.guardar(new Servicio(trabajadores.buscar(2).orElseThrow(), apartamentos.buscar(2).orElseThrow(), "Llaves", 30));    // 7,50 €
        EstadisticasDto e = calcular();
        igual("25.5", e.costeServicios());
        igual(e.ingresos().subtract(e.costeServicios()).toPlainString(), e.beneficio());
        igual("14.2", e.costeSobreIngresosPorcentaje());      // 25,5 / 180 = 14,17 %
        assertEquals(90L, e.minutosPorApartamento().get("Casa del Río"));
    }
}
