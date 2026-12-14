package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import es.dwes.apartamentos.modelo.Servicio;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Listar, buscar, editar y borrar servicios (el alta es el apartado B del examen). */
class ServicioCrudServiceTest extends BaseServicioTest {

    private ServicioService servicio;
    private long limpieza;

    @BeforeEach
    void cargar() {
        servicio = new ServicioService(trabajadores, apartamentos, servicios);
        limpieza = servicios.guardar(new Servicio(trabajadores.buscar(1).orElseThrow(), apartamentos.buscar(1).orElseThrow(), "Limpieza", 90)).getId();
        servicios.guardar(new Servicio(trabajadores.buscar(2).orElseThrow(), apartamentos.buscar(2).orElseThrow(), "Llaves", 20));
    }

    @Test
    void listarYBuscarTraenLosIdsParaElFormulario() {
        assertEquals(2, servicio.listar().size());
        ServicioDto dto = servicio.buscar(limpieza);
        assertEquals(1L, dto.trabajadorId());
        assertEquals(1L, dto.apartamentoId());
        assertEquals("Marta Alonso Pérez", dto.trabajador());
        assertThrows(NoEncontradoException.class, () -> servicio.buscar(99));
    }

    @Test
    void actualizarCambiaTodoYRecalculaElCoste() {
        ServicioDto dto = servicio.actualizar(limpieza, 2L, 2L, " Lavandería ", 60);
        assertEquals("Luis Blanco Gil", dto.trabajador());
        assertEquals("Cabaña del Pico", dto.apartamento());
        assertEquals("Lavandería", dto.nombreServicio());
        assertEquals(0, new BigDecimal("15.00").compareTo(dto.coste()));   // 60 min × 15 €/h
        assertEquals(2, servicio.listar().size());
    }

    @Test
    void actualizarValidaComoElAlta() {
        assertEquals("El nombre del servicio es obligatorio.", mensaje(() -> servicio.actualizar(limpieza, 1L, 1L, " ", 10)));
        assertEquals("Los minutos deben estar entre 1 y 480.", mensaje(() -> servicio.actualizar(limpieza, 1L, 1L, "X", 0)));
        assertEquals("El trabajador no existe.", mensaje(() -> servicio.actualizar(limpieza, 99L, 1L, "X", 10)));
        assertEquals("El apartamento no existe.", mensaje(() -> servicio.actualizar(limpieza, 1L, 99L, "X", 10)));
        assertThrows(NoEncontradoException.class, () -> servicio.actualizar(99, 1L, 1L, "X", 10));
        assertEquals("Limpieza", servicio.buscar(limpieza).nombreServicio(), "Un intento fallido no cambia nada");
    }

    @Test
    void borrarQuitaElServicio() {
        servicio.borrar(limpieza);
        assertEquals(1, servicio.listar().size());
        assertThrows(NoEncontradoException.class, () -> servicio.borrar(limpieza));
    }
}
