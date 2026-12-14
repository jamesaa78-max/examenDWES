package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.util.List;
import org.junit.jupiter.api.Test;

abstract class ReservaDaoContratoTest extends ContratoBase {

    /** Una reserva que ya nace cancelada (no hace falta el método «cancelar» del DAO). */
    private static Reserva canceladaDe(es.dwes.apartamentos.modelo.Apartamento apartamento,
                                       java.time.LocalDate entrada, java.time.LocalDate salida) {
        Reserva reserva = new Reserva(apartamento, entrada, salida, 1);
        reserva.setEstado(EstadoReserva.CANCELADA);
        return reserva;
    }

    @Test
    void guardarAsignaIdYBuscarTraeElApartamento() {
        Reserva guardada = reservas.guardar(new Reserva(casaRio, dic(14), dic(17), 3));
        assertNotNull(guardada.getId());
        Reserva leida = reservas.buscar(guardada.getId()).orElseThrow();
        // El apartamento es perezoso en JPA: si no viene cargado, esto falla fuera del EntityManager.
        assertEquals("Casa del Río", leida.getApartamento().getNombre());
        assertEquals(dic(14), leida.getEntrada());
        assertEquals(dic(17), leida.getSalida());
        assertEquals(3, leida.getHuespedes());
        assertEquals(EstadoReserva.CONFIRMADA, leida.getEstado());
    }

    @Test
    void buscarUnIdQueNoExisteDaVacio() {
        assertTrue(reservas.buscar(9999).isEmpty());
    }

    @Test
    void delApartamentoVieneOrdenadoPorEntradaYSoloDeEseApartamento() {
        reservas.guardar(new Reserva(casaRio, dic(20), dic(22), 2));
        reservas.guardar(new Reserva(casaRio, dic(10), dic(12), 2));
        reservas.guardar(new Reserva(cabanaPico, dic(11), dic(13), 2));
        reservas.guardar(canceladaDe(casaRio, dic(15), dic(16)));
        List<Reserva> lista = reservas.delApartamento(casaRio.getId());
        assertEquals(List.of(dic(10), dic(15), dic(20)), lista.stream().map(Reserva::getEntrada).toList());
        assertEquals(EstadoReserva.CANCELADA, lista.get(1).getEstado());
    }

    @Test
    void confirmadasQueSolapanIgnoraCanceladasOtrosApartamentosYFechasContiguas() {
        reservas.guardar(new Reserva(casaRio, dic(10), dic(14), 2));          // la pisa
        reservas.guardar(new Reserva(casaRio, dic(14), dic(16), 2));          // entra el 14, antes de que acabe la consulta (hasta el 15): la pisa
        reservas.guardar(canceladaDe(casaRio, dic(12), dic(13)));              // cancelada: no cuenta
        reservas.guardar(new Reserva(cabanaPico, dic(12), dic(13), 2));        // otro apartamento: no cuenta
        reservas.guardar(new Reserva(casaRio, dic(5), dic(10), 2));            // sale el día 10: contigua
        List<Reserva> pisadas = reservas.confirmadasQueSolapan(casaRio.getId(), dic(12), dic(15));
        assertEquals(List.of(dic(10), dic(14)), pisadas.stream().map(Reserva::getEntrada).toList());
        assertTrue(reservas.confirmadasQueSolapan(casaRio.getId(), dic(16), dic(18)).isEmpty());
        assertTrue(reservas.confirmadasQueSolapan(casaRio.getId(), dic(1), dic(5)).isEmpty());
    }

    @Test
    void todasTraeLasDeTodosLosApartamentosOrdenadasPorEntradaYId() {
        reservas.guardar(new Reserva(casaRio, dic(20), dic(22), 2));
        reservas.guardar(canceladaDe(cabanaPico, dic(10), dic(12)));
        reservas.guardar(new Reserva(casaRio, dic(10), dic(11), 2));
        List<Reserva> lista = reservas.todas();
        assertEquals(List.of(dic(10), dic(10), dic(20)), lista.stream().map(Reserva::getEntrada).toList());
        assertEquals(List.of("Cabaña del Pico", "Casa del Río", "Casa del Río"),
                lista.stream().map(r -> r.getApartamento().getNombre()).toList());
        assertTrue(reservas.todas().stream().anyMatch(r -> r.getEstado() == EstadoReserva.CANCELADA));
    }

    @Test
    void actualizarCambiaFechasYHuespedesYPersiste() {
        Reserva r = reservas.guardar(new Reserva(casaRio, dic(10), dic(12), 2));
        r.setEntrada(dic(15));
        r.setSalida(dic(18));
        r.setHuespedes(4);
        reservas.actualizar(r);
        Reserva leida = reservas.buscar(r.getId()).orElseThrow();
        assertEquals(dic(15), leida.getEntrada());
        assertEquals(dic(18), leida.getSalida());
        assertEquals(4, leida.getHuespedes());
        assertEquals("Casa del Río", leida.getApartamento().getNombre());
        assertEquals(1, reservas.todas().size(), "Actualizar no crea otra");
    }

    @Test
    void borrarQuitaLaReservaYDiceSiExistia() {
        Reserva r = reservas.guardar(new Reserva(casaRio, dic(10), dic(12), 2));
        assertTrue(reservas.borrar(r.getId()));
        assertTrue(reservas.buscar(r.getId()).isEmpty());
        assertTrue(reservas.todas().isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(reservas.borrar(r.getId()));
    }
}
