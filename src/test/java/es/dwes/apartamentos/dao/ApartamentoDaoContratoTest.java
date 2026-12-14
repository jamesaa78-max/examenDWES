package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.Apartamento;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

abstract class ApartamentoDaoContratoTest extends ContratoBase {

    @Test
    void guardarAsignaIdYConservaLosDatos() {
        Apartamento nuevo = apartamentos.guardar(new Apartamento("Hórreo", "Cudillero", 2, new BigDecimal("75.50"), true));
        assertNotNull(nuevo.getId());
        Apartamento leido = apartamentos.buscar(nuevo.getId()).orElseThrow();
        assertEquals("Hórreo", leido.getNombre());
        assertEquals("Cudillero", leido.getCiudad());
        assertEquals(2, leido.getPlazas());
        assertEquals(0, new BigDecimal("75.50").compareTo(leido.getPrecioNoche()));
        assertTrue(leido.isPetFriendly());
    }

    @Test
    void buscarUnIdQueNoExisteDaVacio() {
        assertTrue(apartamentos.buscar(9999).isEmpty());
    }

    @Test
    void buscarPorNombreEsExacto() {
        assertEquals(casaRio.getId(), apartamentos.buscarPorNombre("Casa del Río").orElseThrow().getId());
        assertTrue(apartamentos.buscarPorNombre("casa del río").isEmpty());
    }

    @Test
    void todosVienenOrdenadosPorNombre() {
        List<String> nombres = apartamentos.todos().stream().map(Apartamento::getNombre).toList();
        assertEquals(List.of("Cabaña del Pico", "Casa del Río"), nombres);
    }

    @Test
    void deLaCiudadFiltraYOrdena() {
        apartamentos.guardar(new Apartamento("Alameda", "Llanes", 3, new BigDecimal("60.00"), false));
        List<String> nombres = apartamentos.deLaCiudad("Llanes").stream().map(Apartamento::getNombre).toList();
        assertEquals(List.of("Alameda", "Cabaña del Pico"), nombres);
        assertFalse(apartamentos.deLaCiudad("Llanes").isEmpty());
        assertTrue(apartamentos.deLaCiudad("Avilés").isEmpty());
    }

    @Test
    void actualizarCambiaTodosLosDatosYPersiste() {
        casaRio.setNombre("Casa del Río Sella");
        casaRio.setCiudad("Ribadesella");
        casaRio.setPlazas(5);
        casaRio.setPrecioNoche(new BigDecimal("99.90"));
        casaRio.setPetFriendly(false);
        apartamentos.actualizar(casaRio);
        Apartamento leido = apartamentos.buscar(casaRio.getId()).orElseThrow();
        assertEquals("Casa del Río Sella", leido.getNombre());
        assertEquals("Ribadesella", leido.getCiudad());
        assertEquals(5, leido.getPlazas());
        assertEquals(0, new BigDecimal("99.90").compareTo(leido.getPrecioNoche()));
        assertFalse(leido.isPetFriendly());
        assertEquals(2, apartamentos.todos().size(), "Actualizar no crea otro");
    }

    @Test
    void borrarQuitaElApartamentoYDiceSiExistia() {
        assertTrue(apartamentos.borrar(casaRio.getId()));
        assertTrue(apartamentos.buscar(casaRio.getId()).isEmpty());
        assertEquals(1, apartamentos.todos().size());
        assertFalse(apartamentos.borrar(casaRio.getId()), "Borrarlo otra vez ya no existe");
    }
}
