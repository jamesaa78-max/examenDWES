package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Test propio del apartado B3: comprueba {@code disponibles} con datos creados en esta clase, sin usar
 * los datos del examen. Se apoya en los dos apartamentos que deja preparados {@link BaseServicioTest} y añade
 * los suyos para poder ver el filtrado por plazas, las reservas canceladas y el orden por precio y nombre.
 */
class DisponibilidadPropiaServiceTest extends BaseServicioTest {

    private ReservaService servicio() {
        return new ReservaService(apartamentos, reservas);
    }

    @Test
    void disponiblesQuitaOcupadosAplicaLasPlazasYOrdenaPorPrecioYNombre() {
        // Dos apartamentos al mismo precio para comprobar el desempate por nombre.
        Apartamento alfa = apartamentos.guardar(
                new Apartamento("Alfa Económico", "Oviedo", 2, new BigDecimal("50.00"), false));
        Apartamento zeta = apartamentos.guardar(
                new Apartamento("Zeta Económico", "Gijón", 2, new BigDecimal("50.00"), false));
        apartamentos.guardar(new Apartamento("Familiar Grande", "Llanes", 8, new BigDecimal("150.00"), true));

        Apartamento casaDelRio = apartamentos.buscarPorNombre("Casa del Río").orElseThrow();
        reservas.guardar(new Reserva(casaDelRio, dic(11), dic(13), 2));

        // Una reserva cancelada no ocupa: Alfa debe seguir disponible.
        Reserva cancelada = reservas.guardar(new Reserva(alfa, dic(10), dic(12), 2));
        cancelada.setEstado(EstadoReserva.CANCELADA);
        reservas.actualizar(cancelada);

        List<DisponibleDto> libres = servicio().disponibles(dic(10), dic(12), 2);

        assertEquals(List.of("Alfa Económico", "Zeta Económico", "Cabaña del Pico", "Familiar Grande"),
                libres.stream().map(DisponibleDto::nombre).toList(),
                "Casa del Río está ocupada; los demás van por precio y, a igual precio, por nombre");

        DisponibleDto primero = libres.get(0);
        assertEquals(alfa.getId(), primero.apartamentoId());
        assertEquals("Oviedo", primero.ciudad());
        assertEquals(2, primero.plazas());
        assertEquals(2, primero.noches());
        assertEquals(0, new BigDecimal("100.00").compareTo(primero.total()));
        assertEquals(0, primero.nochesConfirmadas(), "La única reserva de Alfa está cancelada");
        assertEquals(1, libres.stream().filter(d -> d.nombre().equals("Zeta Económico")).count());

        assertEquals(List.of("Cabaña del Pico", "Familiar Grande"),
                servicio().disponibles(dic(10), dic(12), 5).stream().map(DisponibleDto::nombre).toList(),
                "Con 5 huéspedes ya no caben los de 2 plazas ni el de 4");
    }
}
