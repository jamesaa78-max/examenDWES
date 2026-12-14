package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ReservaServiceTest extends BaseServicioTest {

    /** Deja una reserva cancelada tocando solo el DAO (así estos tests no dependen del servicio de cancelar). */
    private void cancelarEnElDao(long id) {
        var reserva = reservas.buscar(id).orElseThrow();
        reserva.setEstado(es.dwes.apartamentos.modelo.EstadoReserva.CANCELADA);
        reservas.actualizar(reserva);
    }

    private ReservaService servicio() {
        return new ReservaService(apartamentos, reservas);
    }

    @Test
    void reservarDevuelveElDtoConNochesEImporte() {
        ReservaDto dto = servicio().reservar(1, dic(10), dic(13), 3);
        assertEquals("Casa del Río", dto.apartamento());
        assertEquals(3, dto.noches());
        assertEquals(0, new BigDecimal("270.00").compareTo(dto.importe()));
        assertEquals("CONFIRMADA", dto.estado());
        assertEquals(1, servicio().delApartamento(1).size());
    }

    @Test
    void laSalidaTieneQueSerPosteriorALaEntrada() {
        assertEquals("La salida debe ser posterior a la entrada.", mensaje(() -> servicio().reservar(1, dic(10), dic(10), 2)));
        assertEquals("La salida debe ser posterior a la entrada.", mensaje(() -> servicio().reservar(1, dic(10), dic(9), 2)));
    }

    @Test
    void sonDe1A30Noches() {
        assertEquals(30, servicio().reservar(1, dic(1), dic(1).plusDays(30), 2).noches());
        assertEquals("Se reserva de 1 a 30 noches.", mensaje(() -> servicio().reservar(2, dic(1), dic(1).plusDays(31), 2)));
    }

    @Test
    void noPuedeHaberMasHuespedesQuePlazasNiMenosDeUno() {
        assertEquals("El apartamento solo tiene 4 plazas.", mensaje(() -> servicio().reservar(1, dic(10), dic(12), 5)));
        assertEquals("Tiene que haber al menos 1 huésped.", mensaje(() -> servicio().reservar(1, dic(10), dic(12), 0)));
        servicio().reservar(1, dic(10), dic(12), 4);
    }

    @Test
    void unApartamentoQueNoExisteEsUnError() {
        assertEquals("El apartamento no existe.", mensaje(() -> servicio().reservar(99, dic(10), dic(12), 2)));
    }

    @Test
    void noSePuedeReservarSobreOtraConfirmadaPeroSiPegadaOEnOtroApartamento() {
        servicio().reservar(1, dic(10), dic(13), 2);
        assertEquals("El apartamento ya está reservado en esas fechas.", mensaje(() -> servicio().reservar(1, dic(12), dic(15), 2)));
        servicio().reservar(1, dic(13), dic(15), 2);   // entra el día que la otra sale
        servicio().reservar(1, dic(8), dic(10), 2);    // sale el día que la otra entra
        servicio().reservar(2, dic(10), dic(13), 2);   // otro apartamento
    }

    @Test
    void delApartamentoDeUnoQueNoExisteEsNoEncontrado() {
        assertThrows(NoEncontradoException.class, () -> servicio().delApartamento(99));
    }

    @Test
    void todasTraeLasDeTodosLosApartamentos() {
        servicio().reservar(2, dic(20), dic(22), 2);
        servicio().reservar(1, dic(10), dic(12), 2);
        assertEquals(java.util.List.of("Casa del Río", "Cabaña del Pico"),
                servicio().todas().stream().map(ReservaDto::apartamento).toList());
    }

    @Test
    void actualizarCambiaFechasYHuespedes() {
        ReservaDto r = servicio().reservar(1, dic(10), dic(12), 2);
        ReservaDto cambiada = servicio().actualizar(r.id(), dic(11), dic(15), 4);
        assertEquals(4, cambiada.noches());
        assertEquals(4, cambiada.huespedes());
        assertEquals(0, new BigDecimal("360.00").compareTo(cambiada.importe()));
        assertEquals(dic(11), servicio().buscar(r.id()).entrada());
    }

    @Test
    void actualizarAplicaLasMismasReglasPeroNoSeSolapaConsigoMisma() {
        ReservaDto r = servicio().reservar(1, dic(10), dic(12), 2);
        servicio().reservar(1, dic(14), dic(16), 2);
        servicio().actualizar(r.id(), dic(10), dic(13), 2);          // alargarla sobre sus propios días: vale
        assertEquals("El apartamento ya está reservado en esas fechas.", mensaje(() -> servicio().actualizar(r.id(), dic(13), dic(15), 2)));
        assertEquals("El apartamento solo tiene 4 plazas.", mensaje(() -> servicio().actualizar(r.id(), dic(10), dic(12), 5)));
        assertEquals("La salida debe ser posterior a la entrada.", mensaje(() -> servicio().actualizar(r.id(), dic(12), dic(12), 2)));
        assertEquals(dic(13), servicio().buscar(r.id()).salida(), "Un intento fallido no cambia nada");
    }

    @Test
    void soloSeModificanLasConfirmadasYLasQueExisten() {
        ReservaDto r = servicio().reservar(1, dic(10), dic(12), 2);
        cancelarEnElDao(r.id());
        assertEquals("Solo se pueden modificar reservas confirmadas.", mensaje(() -> servicio().actualizar(r.id(), dic(10), dic(11), 2)));
        assertThrows(NoEncontradoException.class, () -> servicio().actualizar(99, dic(10), dic(11), 2));
        assertThrows(NoEncontradoException.class, () -> servicio().buscar(99));
    }

    @Test
    void soloSeBorraUnaReservaCancelada() {
        ReservaDto r = servicio().reservar(1, dic(10), dic(12), 2);
        assertEquals("Cancela la reserva antes de borrarla.", mensaje(() -> servicio().borrar(r.id())));
        cancelarEnElDao(r.id());
        servicio().borrar(r.id());
        assertEquals(0, servicio().delApartamento(1).size());
        assertThrows(NoEncontradoException.class, () -> servicio().borrar(r.id()));
    }
}
