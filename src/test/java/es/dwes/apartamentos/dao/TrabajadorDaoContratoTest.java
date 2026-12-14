package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.Trabajador;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

abstract class TrabajadorDaoContratoTest extends ContratoBase {

    @Test
    void guardarAsignaIdYConservaLosDatos() {
        Trabajador nuevo = trabajadores.guardar(new Trabajador("Pelayo", "Zapico", "33333333C", "Plaza 3",
                "ES0000000000000000000003", new BigDecimal("10.50")));
        assertNotNull(nuevo.getId());
        Trabajador leido = trabajadores.buscar(nuevo.getId()).orElseThrow();
        assertEquals("Pelayo", leido.getNombre());
        assertEquals("Zapico", leido.getApellidos());
        assertEquals("33333333C", leido.getDni());
        assertEquals("Plaza 3", leido.getDireccion());
        assertEquals("ES0000000000000000000003", leido.getIbanCuenta());
        assertEquals(0, new BigDecimal("10.50").compareTo(leido.getPrecioHora()));
    }

    @Test
    void buscarUnIdQueNoExisteDaVacio() {
        assertTrue(trabajadores.buscar(9999).isEmpty());
    }

    @Test
    void buscarPorDniEsExacto() {
        assertEquals(luis.getId(), trabajadores.buscarPorDni("22222222B").orElseThrow().getId());
        assertTrue(trabajadores.buscarPorDni("22222222b").isEmpty());
    }

    @Test
    void todosVienenOrdenadosPorApellidosYNombre() {
        trabajadores.guardar(new Trabajador("Ana", "Blanco Gil", "44444444D", "Calle 4", "ES04", new BigDecimal("9.00")));
        List<String> nombres = trabajadores.todos().stream().map(Trabajador::nombreCompleto).toList();
        assertEquals(List.of("Marta Alonso Pérez", "Ana Blanco Gil", "Luis Blanco Gil"), nombres);
    }

    @Test
    void actualizarCambiaTodosLosDatosYPersiste() {
        marta.setNombre("Marta Isabel");
        marta.setApellidos("Alonso Gómez");
        marta.setDni("99999999Z");
        marta.setDireccion("Otra calle 9");
        marta.setIbanCuenta("ES9900000000000000000009");
        marta.setPrecioHora(new BigDecimal("13.25"));
        trabajadores.actualizar(marta);
        Trabajador leido = trabajadores.buscar(marta.getId()).orElseThrow();
        assertEquals("Marta Isabel", leido.getNombre());
        assertEquals("Alonso Gómez", leido.getApellidos());
        assertEquals("99999999Z", leido.getDni());
        assertEquals("Otra calle 9", leido.getDireccion());
        assertEquals("ES9900000000000000000009", leido.getIbanCuenta());
        assertEquals(0, new BigDecimal("13.25").compareTo(leido.getPrecioHora()));
        assertEquals(2, trabajadores.todos().size(), "Actualizar no crea otro");
    }

    @Test
    void borrarQuitaAlTrabajadorYDiceSiExistia() {
        assertTrue(trabajadores.borrar(luis.getId()));
        assertTrue(trabajadores.buscar(luis.getId()).isEmpty());
        assertEquals(1, trabajadores.todos().size());
        org.junit.jupiter.api.Assertions.assertFalse(trabajadores.borrar(luis.getId()));
    }
}
