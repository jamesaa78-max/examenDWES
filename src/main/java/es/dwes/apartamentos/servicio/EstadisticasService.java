package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ApartamentoDao;
import es.dwes.apartamentos.dao.ReservaDao;
import es.dwes.apartamentos.dao.ServicioDao;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import es.dwes.apartamentos.modelo.Servicio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Calcula los tres indicadores del negocio (UT3):
 * <ol>
 *   <li><b>Ocupación</b> de los próximos 30 días: noches reservadas (confirmadas) entre noches disponibles
 *       (apartamentos × 30).</li>
 *   <li><b>Ingresos</b> de las reservas confirmadas.</li>
 *   <li><b>Coste de servicios sobre ingresos</b>: qué parte de lo que se factura se va en pagar a los trabajadores.</li>
 * </ol>
 */
public class EstadisticasService {

    public static final int DIAS_VENTANA = 30;

    private final ApartamentoDao apartamentos;
    private final ReservaDao reservas;
    private final ServicioDao servicios;

    public EstadisticasService(ApartamentoDao apartamentos, ReservaDao reservas, ServicioDao servicios) {
        this.apartamentos = apartamentos;
        this.reservas = reservas;
        this.servicios = servicios;
    }

    /** @param hoy el día desde el que se cuenta la ventana de ocupación (se pasa para poder probarlo con fechas fijas) */
    public EstadisticasDto calcular(LocalDate hoy) {
        int numApartamentos = apartamentos.todos().size();
        List<Reserva> todas = reservas.todas();
        List<Reserva> confirmadas = todas.stream().filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA).toList();

        LocalDate fin = hoy.plusDays(DIAS_VENTANA);
        long nochesOcupadas = confirmadas.stream().mapToLong(r -> nochesEnVentana(r, hoy, fin)).sum();
        BigDecimal disponibles = BigDecimal.valueOf((long) numApartamentos * DIAS_VENTANA);
        BigDecimal ocupacion = porcentaje(BigDecimal.valueOf(nochesOcupadas), disponibles);

        BigDecimal ingresos = confirmadas.stream().map(Reserva::importe).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal coste = servicios.todos().stream().map(Servicio::coste).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal beneficio = ingresos.subtract(coste);
        return new EstadisticasDto(numApartamentos, DIAS_VENTANA, ocupacion, nochesOcupadas, ingresos, coste, beneficio, EscalaGrafica.ejeY(ingresos.max(coste).max(beneficio.abs())),
                porcentaje(coste, ingresos), confirmadas.size(), todas.size() - confirmadas.size(),
                servicios.minutosPorApartamento());
    }

    /** Noches de la reserva que caen dentro de [desde, hasta). */
    private static long nochesEnVentana(Reserva reserva, LocalDate desde, LocalDate hasta) {
        LocalDate ini = reserva.getEntrada().isAfter(desde) ? reserva.getEntrada() : desde;
        LocalDate fin = reserva.getSalida().isBefore(hasta) ? reserva.getSalida() : hasta;
        return Math.max(0, ChronoUnit.DAYS.between(ini, fin));
    }

    /** parte / total × 100 con un decimal; 0 si el total es 0. */
    private static BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
    }
}
