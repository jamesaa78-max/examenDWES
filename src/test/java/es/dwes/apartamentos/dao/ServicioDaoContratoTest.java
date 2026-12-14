package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.Servicio;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

abstract class ServicioDaoContratoTest extends ContratoBase {

    @Test
    void guardarAsignaIdYBuscarTraeTrabajadorYApartamento() {
        Servicio guardado = servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        assertNotNull(guardado.getId());
        Servicio leido = servicios.buscar(guardado.getId()).orElseThrow();
        // Los dos son perezosos en JPA: si no vienen cargados, esto falla fuera del EntityManager.
        assertEquals("Marta Alonso Pérez", leido.getTrabajador().nombreCompleto());
        assertEquals("Casa del Río", leido.getApartamento().getNombre());
        assertEquals("Limpieza", leido.getNombreServicio());
        assertEquals(90, leido.getMinutos());
    }

    @Test
    void buscarUnIdQueNoExisteDaVacio() {
        assertTrue(servicios.buscar(9999).isEmpty());
    }

    @Test
    void minutosPorApartamentoSumaAgrupaYOrdenaPorNombre() {
        servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        servicios.guardar(new Servicio(luis, casaRio, "Llaves", 30));
        servicios.guardar(new Servicio(marta, cabanaPico, "Lavandería", 45));
        Map<String, Long> total = servicios.minutosPorApartamento();
        assertEquals(List.of("Cabaña del Pico", "Casa del Río"), List.copyOf(total.keySet()));
        assertEquals(45L, total.get("Cabaña del Pico"));
        assertEquals(120L, total.get("Casa del Río"));
    }

    @Test
    void minutosPorApartamentoSinServiciosEstaVacio() {
        assertTrue(servicios.minutosPorApartamento().isEmpty());
    }

    @Test
    void todosTraeTodosConTrabajadorYApartamentoCargadosPorId() {
        servicios.guardar(new Servicio(luis, cabanaPico, "Llaves", 30));
        servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        List<Servicio> lista = servicios.todos();
        assertEquals(List.of("Llaves", "Limpieza"), lista.stream().map(Servicio::getNombreServicio).toList());
        assertEquals("Luis Blanco Gil", lista.get(0).getTrabajador().nombreCompleto());
        assertEquals("Casa del Río", lista.get(1).getApartamento().getNombre());
    }

    @Test
    void actualizarCambiaTrabajadorApartamentoNombreYMinutos() {
        Servicio s = servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        s.setTrabajador(luis);
        s.setApartamento(cabanaPico);
        s.setNombreServicio("Lavandería");
        s.setMinutos(45);
        servicios.actualizar(s);
        Servicio leido = servicios.buscar(s.getId()).orElseThrow();
        assertEquals("Luis Blanco Gil", leido.getTrabajador().nombreCompleto());
        assertEquals("Cabaña del Pico", leido.getApartamento().getNombre());
        assertEquals("Lavandería", leido.getNombreServicio());
        assertEquals(45, leido.getMinutos());
        assertEquals(1, servicios.todos().size(), "Actualizar no crea otro");
    }

    @Test
    void borrarQuitaElServicioYDiceSiExistia() {
        Servicio s = servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        assertTrue(servicios.borrar(s.getId()));
        assertTrue(servicios.buscar(s.getId()).isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(servicios.borrar(s.getId()));
    }

    @Test
    void contarSeparaPorApartamentoYPorTrabajador() {
        servicios.guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        servicios.guardar(new Servicio(marta, cabanaPico, "Lavandería", 45));
        servicios.guardar(new Servicio(luis, casaRio, "Llaves", 20));
        assertEquals(2, servicios.contarDelApartamento(casaRio.getId()));
        assertEquals(1, servicios.contarDelApartamento(cabanaPico.getId()));
        assertEquals(2, servicios.contarDelTrabajador(marta.getId()));
        assertEquals(1, servicios.contarDelTrabajador(luis.getId()));
        assertEquals(0, servicios.contarDelTrabajador(9999));
    }
}
