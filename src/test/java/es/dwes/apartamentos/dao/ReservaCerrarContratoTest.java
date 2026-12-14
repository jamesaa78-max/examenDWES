package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import org.junit.jupiter.api.Test;

/** Cerrar un apartamento: cancelar TODAS sus reservas confirmadas en una sola operación (transacción). */
abstract class ReservaCerrarContratoTest extends ContratoBase {

    @Test
    void cancelarTodasDejaCanceladasSoloLasConfirmadasDeEseApartamento() {
        reservas.guardar(new Reserva(casaRio, dic(1), dic(3), 2));
        reservas.guardar(new Reserva(casaRio, dic(5), dic(7), 2));
        Reserva yaCancelada = new Reserva(casaRio, dic(9), dic(10), 2);
        yaCancelada.setEstado(EstadoReserva.CANCELADA);
        reservas.guardar(yaCancelada);
        Reserva deOtro = reservas.guardar(new Reserva(cabanaPico, dic(5), dic(7), 2));

        assertEquals(2, reservas.cancelarTodasDelApartamento(casaRio.getId()));

        assertTrue(reservas.delApartamento(casaRio.getId()).stream()
                .allMatch(r -> r.getEstado() == EstadoReserva.CANCELADA));
        assertEquals(EstadoReserva.CONFIRMADA, reservas.buscar(deOtro.getId()).orElseThrow().getEstado());
    }

    @Test
    void cancelarTodasSinReservasConfirmadasDevuelveCero() {
        assertEquals(0, reservas.cancelarTodasDelApartamento(casaRio.getId()));
    }
}
